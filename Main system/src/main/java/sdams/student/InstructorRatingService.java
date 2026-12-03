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

    private final BiPredicate<String, String> attendanceRecorded;

    private final BiPredicate<String, String> instructorTeachesClass;

    public InstructorRatingService() {
        this(null, null);
    }

    public InstructorRatingService(
            BiPredicate<String, String> attendanceRecorded) {

        this(attendanceRecorded, null);
    }

    public InstructorRatingService(
            BiPredicate<String, String> attendanceRecorded,
            BiPredicate<String, String> instructorTeachesClass) {

        this.attendanceRecorded = attendanceRecorded;
        this.instructorTeachesClass = instructorTeachesClass;
    }

    public void addRating(
            String studentID,
            String classID,
            String instructorID,
            int score,
            String feedback)
            throws IOException, RegistrationException {

        Validator.checkID(studentID, "Student ID", "S");
        Validator.checkID(classID, "Class ID", "C");
        Validator.checkID(instructorID, "Instructor ID", "I");

        Validator.checkRange(score, "Score", 1, 5);

        String cleanedFeedback =
                Validator.checkFreeText(feedback, "Feedback");

        TrainingClassService trainingClassService =
                new TrainingClassService();

        TrainingClass trainingClass =
                trainingClassService.searchClass(classID);

        if (trainingClass == null) {
            throw new RegistrationException(
                    "Training class " + classID + " does not exist.");
        }

        if (!trainingClass.getInstructorID().equals(instructorID)) {
            throw new RegistrationException(
                    "Instructor " + instructorID
                    + " does not teach class " + classID + ".");
        }

        if ("CANCELLED".equals(trainingClass.getStatus())) {
            throw new RegistrationException(
                    "Cannot rate a cancelled training class.");
        }

        if (instructorTeachesClass != null
                && !instructorTeachesClass.test(
                        instructorID, classID)) {

            throw new RegistrationException(
                    "Instructor verification failed for class "
                    + classID + ".");
        }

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

        List<InstructorRating> ratings = loadAllRatings();

        for (InstructorRating rating : ratings) {

            if (rating.getStudentID().equals(studentID)
                    && rating.getClassID().equals(classID)) {

                throw new RegistrationException(
                        "Student " + studentID
                        + " has already rated class "
                        + classID + ".");
            }
        }

        if (attendanceRecorded != null
                && !attendanceRecorded.test(
                        studentID, classID)) {

            throw new RegistrationException(
                    "Attendance must be recorded before "
                    + "rating this class.");
        }

        List<String> ratingIDs = new ArrayList<>();

        for (InstructorRating rating : ratings) {
            ratingIDs.add(rating.getRatingID());
        }

        String newRatingID =
                Validator.generateID(ratingIDs, "T");
        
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

        Files.createDirectories(Path.of("data"));

        FileHelper.saveAll(RATINGS, records);
    }
}



