/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sdams.student;

/**
 *
 * @author Cheong Wen Kang
 */
import sdams.instructor.TrainingClass;
import sdams.instructor.TrainingClassService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiPredicate;

public class InstructorRatingService {

    private static final String RATINGS = "instructor_ratings.txt";

    // Optional attendance verification
    private final BiPredicate<String, String> attendanceRecorded;

    // Optional additional instructor verification
    private final BiPredicate<String, String> instructorTeachesClass;

    // Default constructor used by StudentDashboard
    public InstructorRatingService() {
        this(null, null);
    }

    // Constructor with attendance verification
    public InstructorRatingService(
            BiPredicate<String, String> attendanceRecorded) {

        this(attendanceRecorded, null);
    }

    // Constructor with both verification functions
    public InstructorRatingService(
            BiPredicate<String, String> attendanceRecorded,
            BiPredicate<String, String> instructorTeachesClass) {

        this.attendanceRecorded = attendanceRecorded;
        this.instructorTeachesClass = instructorTeachesClass;
    }

    // Add a new instructor rating
    public void addRating(
            String studentID,
            String classID,
            String instructorID,
            int score,
            String feedback)
            throws IOException, RegistrationException {

        // Validate IDs
        Validator.checkID(studentID, "Student ID", "S");
        Validator.checkID(classID, "Class ID", "C");
        Validator.checkID(instructorID, "Instructor ID", "I");

        // Validate rating score and feedback
        Validator.checkRange(score, "Score", 1, 5);

        String cleanedFeedback =
                Validator.checkFreeText(feedback, "Feedback");

        // Step 1: Verify that the training class exists
        TrainingClassService trainingClassService =
                new TrainingClassService();

        TrainingClass trainingClass =
                trainingClassService.searchClass(classID);

        if (trainingClass == null) {
            throw new RegistrationException(
                    "Training class " + classID + " does not exist.");
        }

        // Step 2: Verify the correct instructor
        if (!trainingClass.getInstructorID().equals(instructorID)) {
            throw new RegistrationException(
                    "Instructor " + instructorID
                    + " does not teach class " + classID + ".");
        }

        // Cannot rate a cancelled class
        if ("CANCELLED".equals(trainingClass.getStatus())) {
            throw new RegistrationException(
                    "Cannot rate a cancelled training class.");
        }

        // Optional additional instructor verification
        if (instructorTeachesClass != null
                && !instructorTeachesClass.test(
                        instructorID, classID)) {

            throw new RegistrationException(
                    "Instructor verification failed for class "
                    + classID + ".");
        }

        // Step 3: Verify the student's active booking
        ClassRegistrationService registrationService =
                new ClassRegistrationService();

        List<ClassRegistration> registrations =
                registrationService.searchRegistration(
                        classID, studentID);

        boolean hasBooked = false;

        for (ClassRegistration registration : registrations) {

            if (registration.getStudentID().equals(studentID)
                    && registration.getClassID().equals(classID)
                    && "Booked".equals(registration.getStatus())) {

                hasBooked = true;
                break;
            }
        }

        if (!hasBooked) {
            throw new RegistrationException(
                    "Student " + studentID
                    + " does not have an active booking for class "
                    + classID + ".");
        }

        // Step 4: Load existing instructor ratings
        List<InstructorRating> ratings = loadAllRatings();

        // Step 5: Prevent duplicate ratings
        for (InstructorRating rating : ratings) {

            if (rating.getStudentID().equals(studentID)
                    && rating.getClassID().equals(classID)) {

                throw new RegistrationException(
                        "Student " + studentID
                        + " has already rated class "
                        + classID + ".");
            }
        }

        // Step 6: Check attendance when a verifier is provided
        if (attendanceRecorded != null
                && !attendanceRecorded.test(
                        studentID, classID)) {

            throw new RegistrationException(
                    "Attendance must be recorded before "
                    + "rating this class.");
        }

        // Step 7: Collect existing rating IDs
        List<String> ratingIDs = new ArrayList<>();

        for (InstructorRating rating : ratings) {
            ratingIDs.add(rating.getRatingID());
        }

        // Step 8: Generate a new Rating ID
        String newRatingID =
                Validator.generateID(ratingIDs, "T");

        // Step 9: Create the rating
        InstructorRating newRating =
                new InstructorRating(
                        newRatingID,
                        instructorID,
                        studentID,
                        classID,
                        score,
                        cleanedFeedback,
                        LocalDate.now()
                );

        // Step 10: Save the rating
        ratings.add(newRating);

        saveAllRatings(ratings);
    }

    // Search ratings using optional filters
    public List<InstructorRating> searchRating(
            String instructorID,
            String studentID,
            String classID) throws IOException {

        String cleanedInstructorID =
                instructorID == null ? "" : instructorID.trim();

        String cleanedStudentID =
                studentID == null ? "" : studentID.trim();

        String cleanedClassID =
                classID == null ? "" : classID.trim();

        if (!cleanedInstructorID.isEmpty()) {
            Validator.checkID(
                    cleanedInstructorID,
                    "Instructor ID",
                    "I"
            );
        }

        if (!cleanedStudentID.isEmpty()) {
            Validator.checkID(
                    cleanedStudentID,
                    "Student ID",
                    "S"
            );
        }

        if (!cleanedClassID.isEmpty()) {
            Validator.checkID(
                    cleanedClassID,
                    "Class ID",
                    "C"
            );
        }

        List<InstructorRating> ratings = loadAllRatings();

        List<InstructorRating> filteredRatings =
                new ArrayList<>();

        for (InstructorRating rating : ratings) {

            boolean instructorMatch =
                    cleanedInstructorID.isEmpty()
                    || rating.getInstructorID()
                            .equals(cleanedInstructorID);

            boolean studentMatch =
                    cleanedStudentID.isEmpty()
                    || rating.getStudentID()
                            .equals(cleanedStudentID);

            boolean classMatch =
                    cleanedClassID.isEmpty()
                    || rating.getClassID()
                            .equals(cleanedClassID);

            if (instructorMatch
                    && studentMatch
                    && classMatch) {

                filteredRatings.add(rating);
            }
        }

        return filteredRatings;
    }

    // Calculate an instructor's average rating
    public Double getAverageScore(String instructorID)
            throws IOException {

        Validator.checkID(
                instructorID,
                "Instructor ID",
                "I"
        );

        List<InstructorRating> ratings = loadAllRatings();

        int totalScore = 0;
        int ratingCount = 0;

        for (InstructorRating rating : ratings) {

            if (rating.getInstructorID().equals(instructorID)) {

                totalScore += rating.getScore();
                ratingCount++;
            }
        }

        if (ratingCount == 0) {
            return 0.0;
        }

        return (double) totalScore / ratingCount;
    }

    // View ratings submitted by one student
    public List<InstructorRating> viewByStudent(
            String studentID) throws IOException {

        Validator.checkID(
                studentID,
                "Student ID",
                "S"
        );

        List<InstructorRating> ratings = loadAllRatings();

        List<InstructorRating> studentRatings =
                new ArrayList<>();

        for (InstructorRating rating : ratings) {

            if (rating.getStudentID().equals(studentID)) {
                studentRatings.add(rating);
            }
        }

        return studentRatings;
    }

    // Load ratings from instructor_ratings.txt
    private List<InstructorRating> loadAllRatings()
            throws IOException {

        List<FileRecord> records =
                FileHelper.loadAll(RATINGS, 7);

        List<InstructorRating> ratings =
                new ArrayList<>();

        for (FileRecord record : records) {

            String[] parts = record.getFields();

            try {

                InstructorRating rating =
                        new InstructorRating(
                                parts[0],
                                parts[1],
                                parts[2],
                                parts[3],
                                Integer.parseInt(parts[4]),
                                parts[5],
                                LocalDate.parse(parts[6])
                        );

                ratings.add(rating);

            } catch (IllegalArgumentException
                    | java.time.DateTimeException e) {

                throw new IOException(
                        "Invalid rating data on line "
                        + record.getLineNumber()
                        + ": " + e.getMessage(),
                        e
                );
            }
        }

        return ratings;
    }

    // Save all instructor ratings
    private void saveAllRatings(
            List<InstructorRating> ratings)
            throws IOException {

        Objects.requireNonNull(
                ratings,
                "Rating list cannot be null."
        );

        List<String> records = new ArrayList<>();

        for (InstructorRating rating : ratings) {

            String record =
                    rating.getRatingID() + "|"
                    + rating.getInstructorID() + "|"
                    + rating.getStudentID() + "|"
                    + rating.getClassID() + "|"
                    + rating.getScore() + "|"
                    + rating.getFeedback() + "|"
                    + rating.getRatingDate();

            records.add(record);
        }

        // Ensure the data folder exists
        Files.createDirectories(Path.of("data"));

        // Save using the existing Student FileHelper
        FileHelper.saveAll(RATINGS, records);
    }
}



