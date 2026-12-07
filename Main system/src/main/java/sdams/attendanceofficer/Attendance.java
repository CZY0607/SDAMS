package sdams.attendanceofficer;

import java.time.LocalDate;

public class Attendance {

    private String attendanceID;
    private String studentID;
    private String classID;
    private LocalDate date;
    private AttendanceStatus status;

    public Attendance(String attendanceID, String studentID, String classID,
                      LocalDate date, AttendanceStatus status) {
        this.attendanceID = attendanceID;
        this.studentID = studentID;
        this.classID = classID;
        this.date = date;
        setStatus(status);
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

    public AttendanceStatus getStatus() {
        return status;
    }

    public void setStatus(AttendanceStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Attendance status cannot be empty.");
        }
        this.status = status;
    }

    @Override
    public String toString() {
        return attendanceID + "|" + studentID + "|" + classID + "|" + date + "|" + status;
    }
}
