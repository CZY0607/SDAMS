package sdams.attendanceofficer;

import java.time.LocalDate;

/**
 * Class diagram: Attendance - one student's attendance for one training class.
 * Text file layout (attendance.txt):  attendanceID|studentID|classID|date|attendanceStatus
 */
public class Attendance {

    public static final String PRESENT = "Present";
    public static final String ABSENT = "Absent";
    public static final String LATE = "Late";
    public static final String[] STATUSES = {PRESENT, ABSENT, LATE};

    private final String attendanceID;
    private final String studentID;
    private final String classID;
    private final LocalDate date;
    private String attendanceStatus;

    public Attendance(String attendanceID, String studentID, String classID, LocalDate date, String attendanceStatus) {
        checkID(attendanceID, "Attendance ID", "AT\\d{4}", "AT0001");
        checkID(studentID, "Student ID", "S\\d{3}", "S001");
        checkID(classID, "Class ID", "C\\d{3}", "C001");
        if (date == null) {
            throw new IllegalArgumentException("Attendance date is required.");
        }
        this.attendanceID = attendanceID.trim();
        this.studentID = studentID.trim();
        this.classID = classID.trim();
        this.date = date;
        updateStatus(attendanceStatus);
    }

    public String getAttendanceID() {
        return attendanceID;
    }

    public String getStudentID() {
        return studentID;
    }

    public String getClassID() {
        return classID;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getAttendanceStatus() {
        return attendanceStatus;
    }

    /** UML: updateStatus(status) - accepts Present, Absent or Late (any letter case). */
    public void updateStatus(String status) {
        this.attendanceStatus = normaliseStatus(status);
    }

    /** True for Present or Late: the student came to the class. */
    public boolean isAttended() {
        return PRESENT.equals(attendanceStatus) || LATE.equals(attendanceStatus);
    }

    /** Turns "present", " LATE " etc. into the stored form, or throws if it is not a valid status. */
    public static String normaliseStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Attendance status is required.");
        }
        for (String allowed : STATUSES) {
            if (allowed.equalsIgnoreCase(status.trim())) {
                return allowed;
            }
        }
        throw new IllegalArgumentException("Attendance status must be Present, Absent or Late.");
    }

    private static void checkID(String value, String label, String pattern, String example) {
        if (value == null || !value.trim().matches(pattern)) {
            throw new IllegalArgumentException(label + " must follow the format " + example + ".");
        }
    }

    @Override
    public String toString() {
        return attendanceID + " " + studentID + " " + classID + " " + date + " " + attendanceStatus;
    }
}
