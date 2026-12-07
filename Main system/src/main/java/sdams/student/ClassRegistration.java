package sdams.student;

import java.time.LocalDate;

public class ClassRegistration {
    private String registrationID;
    private String classID;
    private LocalDate bookingDate;
    private String status;
    private String StudentID;

    public ClassRegistration( String registrationID, String classID, LocalDate bookingDate, String status, String StudentID) {
        //Perform all the validations making sure that all the IDs and statuses and etc
        Validator.checkID(classID, "Class ID", "C");
        Validator.validateStatus(status, "Registration Status", new String[] {"Booked", "Cancelled"});
        Validator.checkID(registrationID, "Registration ID", "R");
        Validator.checkID(StudentID, "Student ID", "S");
        Validator.checkLocalDate(bookingDate, "Booking Date");

        //After validating everything assign the values
        this.registrationID = registrationID;
        this.classID = classID;
        this.bookingDate = bookingDate;
        this.status = status;
        this.StudentID = StudentID;

    }

    public void updateStatus(String status) {
        Validator.validateStatus(status, "Registration Status", new String[] {"Booked", "Cancelled"});
        if (this.status.equals("Cancelled")) {
            throw new IllegalArgumentException("Cancelled booking cannot be changed. Please make a new booking.");
        }
        this.status = status;
    }

    public String getRegistrationID() {
        return registrationID;
    }

    public String getClassID() {
        return classID;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public String getStatus() {
        return status;
    }

    public String getStudentID() {
        return StudentID;
    }

    public void rescheduleClass(String classID) {
        //Validate the ID first before rescheduling the class and changing the status to rescheduled.
        Validator.checkID(classID, "Class ID", "C");
        if (this.classID.equals(classID)) {
            throw new IllegalArgumentException("New class ID must be different from the current one.");
        }
        if (this.status.equals("Cancelled")) {
            throw new IllegalArgumentException("Cancelled class cannot be rescheduled.");
        }

        this.classID = classID;

    }

}
