package sdams.student;

import sdams.attendanceofficer.AttendanceService;
import sdams.instructor.TrainingClass;
import sdams.instructor.TrainingClassService;
import java.io.IOException;
import java.nio.file.Files;  // NEW
import java.nio.file.Path;   // NEW
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;

public class InstructorRatingService {

    private static final String RATINGS = "instructor_ratings.txt";

    private final BiPredicate<String, String> attendanceRecorded;

    // NEW: Check whether an Instructor teaches a class
    private final BiPredicate<String, String> instructorTeachesClass;

    // Original default constructor, kept compatible
    public InstructorRatingService() {
        // Real checks: the student must have attended the class (attendance.txt written by the
        // Attendance Officer) and the instructor must be the one who teaches that class.
        this(new BiPredicate<String, String>() {
            @Override
            public boolean test(String studentID, String classID) {
                // read attendance.txt again every time, so new attendance is seen straight away
                AttendanceService attendance = new AttendanceService();
                return attendance.hasAttended(studentID, classID);
            }
        }, new BiPredicate<String, String>() {
            @Override
            public boolean test(String instructorID, String classID) {
                TrainingClass trainingClass = new TrainingClassService().searchClass(classID);
                return trainingClass != null && trainingClass.getInstructorID().equals(instructorID);
            }
        });
    }

    // Original constructor, kept compatible
    public InstructorRatingService(
            BiPredicate<String, String> attendanceRecorded) {

        // NEW: Calls the constructor with both checks
        this(attendanceRecorded,
                (instructorID, classID) -> false);
    }

    // NEW: Constructor for attendance and Instructor verification
    public InstructorRatingService(
            BiPredicate<String, String> attendanceRecorded,
            BiPredicate<String, String> instructorTeachesClass) {

        this.attendanceRecorded =
                java.util.Objects.requireNonNull(attendanceRecorded);

        this.instructorTeachesClass =
                java.util.Objects.requireNonNull(instructorTeachesClass);
    }

    // Add a new Instructor rating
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

        // NEW: Store the cleaned feedback
        String cleanedFeedback =
                Validator.checkFreeText(feedback, "Feedback");

        Validator.checkRange(score, "Score", 1, 5);

        // Original booking verification
        ClassRegistrationService classRegistrationService =
                new ClassRegistrationService();

        List<ClassRegistration> registrations =
                classRegistrationService.searchRegistration(
                        classID, studentID);

        boolean hasBooked = false;

        for (ClassRegistration registration : registrations) {

            if (registration.getStatus().equals("Booked")) {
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

        // Original: Load existing Instructor ratings
        List<InstructorRating> instructorRatings =
                loadAllRatings();

        // Original: Prevent duplicate ratings
        for (InstructorRating rating : instructorRatings) {

            if (rating.getStudentID().equals(studentID)
                    && rating.getClassID().equals(classID)) {

                throw new RegistrationException(
                        "Student " + studentID
                        + " has already rated class "
                        + classID + ".");
            }
        }

        // Original: Verify attendance
        if (!attendanceRecorded.test(studentID, classID)) {

            throw new RegistrationException(
                    "Attendance must be recorded before rating this class.");
        }

        // NEW: Verify the Instructor teaches the class
        if (!instructorTeachesClass.test(
                instructorID, classID)) {

            throw new RegistrationException(
                    "Instructor " + instructorID
                    + " does not teach class "
                    + classID + ".");
        }

        // Original: Collect existing Rating IDs
        List<String> ratingIDs = new ArrayList<>();

        for (InstructorRating rating : instructorRatings) {
            ratingIDs.add(rating.getRatingID());
        }

        // Original: Generate a new Rating ID
        String newRatingID =
                Validator.generateID(ratingIDs, "T");

        // Original: Create a rating object
        InstructorRating newRating = new InstructorRating(
                newRatingID,
                instructorID,
                studentID,
                classID,
                score,
                cleanedFeedback,  // NEW: Use cleaned feedback
                LocalDate.now()
        );

        instructorRatings.add(newRating);

        // Original: Save ratings
        saveAllRatings(instructorRatings);
    }

    // Original: Search Instructor ratings
    public List<InstructorRating> searchRating(
            String instructorID,
            String studentID,
            String classID) throws IOException {

        String cleanedInstructorID =
                instructorID == null ? "" : instructorID.trim();

        String cleanedClassID =
                classID == null ? "" : classID.trim();

        String cleanedStudentID =
                studentID == null ? "" : studentID.trim();

        if (!cleanedInstructorID.isEmpty()) {
            Validator.checkID(
                    cleanedInstructorID, "Instructor ID", "I");
        }

        if (!cleanedClassID.isEmpty()) {
            Validator.checkID(
                    cleanedClassID, "Class ID", "C");
        }

        if (!cleanedStudentID.isEmpty()) {
            Validator.checkID(
                    cleanedStudentID, "Student ID", "S");
        }

        List<InstructorRating> instructorRatings =
                loadAllRatings();

        List<InstructorRating> filteredRatings =
                new ArrayList<>();

        for (InstructorRating rating : instructorRatings) {

            boolean instructorMatch =
                    cleanedInstructorID.isEmpty()
                    || rating.getInstructorID()
                            .equals(cleanedInstructorID);

            boolean classMatch =
                    cleanedClassID.isEmpty()
                    || rating.getClassID()
                            .equals(cleanedClassID);

            boolean studentMatch =
                    cleanedStudentID.isEmpty()
                    || rating.getStudentID()
                            .equals(cleanedStudentID);

            if (instructorMatch && classMatch && studentMatch) {
                filteredRatings.add(rating);
            }
        }

        return filteredRatings;
    }

    // Original: Calculate average Instructor rating
    public Double getAverageScore(String instructorID)
            throws IOException {

        Validator.checkID(
                instructorID, "Instructor ID", "I");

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

    // Original: View ratings submitted by a Student
    public List<InstructorRating> viewByStudent(
            String studentID) throws IOException {

        Validator.checkID(studentID, "Student ID", "S");

        List<InstructorRating> ratings = loadAllRatings();

        List<InstructorRating> filteredRatings =
                new ArrayList<>();

        for (InstructorRating rating : ratings) {

            if (rating.getStudentID().equals(studentID)) {
                filteredRatings.add(rating);
            }
        }

        return filteredRatings;
    }

    // Original: Load all ratings
    private List<InstructorRating> loadAllRatings()
            throws IOException {

        List<FileRecord> records =
                FileHelper.loadAll(RATINGS, 7);

        List<InstructorRating> ratings = new ArrayList<>();

        for (FileRecord record : records) {

            String[] stringParts = record.getFields();

            try {
                InstructorRating rating = new InstructorRating(
                        stringParts[0],
                        stringParts[1],
                        stringParts[2],
                        stringParts[3],
                        Integer.parseInt(stringParts[4]),
                        stringParts[5],
                        LocalDate.parse(stringParts[6])
                );

                ratings.add(rating);

            } catch (IllegalArgumentException
                    | java.time.DateTimeException e) {

                throw new IOException(
                        "Invalid rating data on line "
                        + record.getLineNumber()
                        + ": " + e.getMessage(), e);
            }
        }

        return ratings;
    }

    // Original: Save all ratings
    private void saveAllRatings(
            List<InstructorRating> instructorRatings)
            throws IOException {

        List<String> records = new ArrayList<>();

        for (InstructorRating rating : instructorRatings) {

            String record =
                    rating.getRatingID() + "|" +
                    rating.getInstructorID() + "|" +
                    rating.getStudentID() + "|" +
                    rating.getClassID() + "|" +
                    rating.getScore() + "|" +
                    rating.getFeedback() + "|" +
                    rating.getRatingDate();

            records.add(record);
        }

        // NEW: Create data folder if it does not exist
        Files.createDirectories(Path.of("data"));

        // Original: Save using teammate's FileHelper
        FileHelper.saveAll(RATINGS, records);
    }
}
