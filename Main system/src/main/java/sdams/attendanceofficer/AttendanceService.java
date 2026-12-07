package sdams.attendanceofficer;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;
import sdams.student.User;
import sdams.administrator.UserService;
import sdams.instructor.TrainingClass;
import sdams.instructor.TrainingClassService;
import sdams.student.ClassRegistration;
import sdams.student.ClassRegistrationService;
import sdams.student.Student;

public class AttendanceService {

    private static final String FILE_NAME = "data/attendance.txt";

    private ArrayList<Attendance> attendanceList = new ArrayList<>();
    private TrainingClassService classService = new TrainingClassService();
    private ClassRegistrationService registrationService = new ClassRegistrationService();
    private UserService userService;

    // used by StudentDashboard, which only needs hasAttended()
    public AttendanceService() {
        this.userService = null;    // hasAttended() does not need the users
        loadFromFile();
    }

    public AttendanceService(UserService userService) {
        this.userService = userService;
        loadFromFile();
    }

    // ---------------- file handling ----------------

    // each line in the file: AT001|S001|C001|2026-12-01|PRESENT
    private void loadFromFile() {
        attendanceList.clear();
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return;     // no attendance taken yet
        }
        try {
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                StringTokenizer tokens = new StringTokenizer(line, "|");
                if (tokens.countTokens() == 5) {
                    String attendanceID = tokens.nextToken();
                    String studentID = tokens.nextToken();
                    String classID = tokens.nextToken();
                    LocalDate date = LocalDate.parse(tokens.nextToken());
                    AttendanceStatus status = AttendanceStatus.valueOf(tokens.nextToken().toUpperCase());
                    attendanceList.add(new Attendance(attendanceID, studentID, classID, date, status));
                }
            }
            reader.close();
        } catch (IOException e) {
            System.out.println("Cannot read " + FILE_NAME + ": " + e.getMessage());
        }
    }

    private void saveToFile() throws IOException {
        new File("data").mkdirs();
        PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME));
        for (Attendance a : attendanceList) {
            writer.println(a.toString());
        }
        writer.close();
    }

    // ---------------- classes and students ----------------

    public List<TrainingClass> getClasses() {
        return classService.viewAllClasses();
    }

    public TrainingClass findClass(String classID) {
        TrainingClass trainingClass = classService.searchClass(classID);
        if (trainingClass == null) {
            throw new IllegalArgumentException("Class " + classID + " not found.");
        }
        return trainingClass;
    }

    // students who booked the class and did not cancel
    public ArrayList<Student> viewRegisteredStudents(String classID) throws IOException {
        ArrayList<Student> students = new ArrayList<>();
        List<ClassRegistration> registrations = registrationService.searchRegistration(classID, null);
        for (ClassRegistration r : registrations) {
            if (r.getStatus().equals("Booked")) {
                User user = userService.findById(r.getStudentID());
                if (user instanceof Student) {
                    students.add((Student) user);
                }
            }
        }
        return students;
    }

    public String getStudentName(String studentID) {
        User user = userService.findById(studentID);
        if (user == null) {
            return "-";
        }
        return user.getName();
    }

    // ---------------- record, search and update ----------------

    public void addAttendance(String studentID, String classID, AttendanceStatus status) throws IOException {
        TrainingClass trainingClass = findClass(classID);

        if (trainingClass.getStatus().equals("CANCELLED")) {
            throw new IllegalArgumentException("Class " + classID + " is cancelled.");
        }
        if (trainingClass.getSchedule().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Class " + classID + " has not started yet.");
        }

        boolean registered = false;
        for (Student s : viewRegisteredStudents(classID)) {
            if (s.getID().equals(studentID)) {
                registered = true;
            }
        }
        if (!registered) {
            throw new IllegalArgumentException(studentID + " is not registered for " + classID + ".");
        }

        if (findAttendance(studentID, classID) != null) {
            throw new IllegalArgumentException("Attendance for " + studentID + " in " + classID
                    + " is already recorded. Please update it instead.");
        }

        String newID = String.format("AT%03d", attendanceList.size() + 1);
        LocalDate classDate = trainingClass.getSchedule().toLocalDate();
        attendanceList.add(new Attendance(newID, studentID, classID, classDate, status));
        saveToFile();
    }

    public ArrayList<Attendance> viewAllAttendance() {
        return attendanceList;
    }

    public ArrayList<Attendance> searchAttendance(String classID) {
        ArrayList<Attendance> result = new ArrayList<>();
        for (Attendance a : attendanceList) {
            if (a.getClassID().equals(classID)) {
                result.add(a);
            }
        }
        return result;
    }

    // returns null if this student has no attendance for the class yet
    public Attendance findAttendance(String studentID, String classID) {
        for (Attendance a : attendanceList) {
            if (a.getStudentID().equals(studentID) && a.getClassID().equals(classID)) {
                return a;
            }
        }
        return null;
    }

    public void updateAttendance(String attendanceID, AttendanceStatus status) throws IOException {
        for (Attendance a : attendanceList) {
            if (a.getAttendanceID().equals(attendanceID)) {
                a.setStatus(status);
                saveToFile();
                return;
            }
        }
        throw new IllegalArgumentException("Attendance " + attendanceID + " not found.");
    }

    // an empty filter means "don't filter by this"
    public ArrayList<Attendance> filterAttendance(String studentID, String classID, String instructorID,
                                                 String discipline, String date) {
        ArrayList<Attendance> result = new ArrayList<>();
        for (Attendance a : attendanceList) {
            TrainingClass trainingClass = classService.searchClass(a.getClassID());

            if (!studentID.isEmpty() && !a.getStudentID().equalsIgnoreCase(studentID)) {
                continue;
            }
            if (!classID.isEmpty() && !a.getClassID().equalsIgnoreCase(classID)) {
                continue;
            }
            if (!instructorID.isEmpty() && !trainingClass.getInstructorID().equalsIgnoreCase(instructorID)) {
                continue;
            }
            if (!discipline.isEmpty() && !trainingClass.getDiscipline().equalsIgnoreCase(discipline)) {
                continue;
            }
            if (!date.isEmpty() && !a.getDate().toString().equals(date)) {
                continue;
            }
            result.add(a);
        }
        return result;
    }

    // ---------------- summary ----------------

    public int countStatus(ArrayList<Attendance> list, AttendanceStatus status) {
        int count = 0;
        for (Attendance a : list) {
            if (a.getStatus() == status) {
                count++;
            }
        }
        return count;
    }

    // give a student ID for a student summary, or a class ID for a class summary
    public String generateAttendanceReport(String studentID, String classID) {
        ArrayList<Attendance> list = filterAttendance(studentID, classID, "", "", "");

        String report = "ATTENDANCE SUMMARY\n";
        if (!studentID.isEmpty()) {
            report += "Student: " + studentID + " - " + getStudentName(studentID) + "\n";
        }
        if (!classID.isEmpty()) {
            TrainingClass trainingClass = findClass(classID);
            report += "Class: " + classID + " - " + trainingClass.getDiscipline()
                    + " (Instructor " + trainingClass.getInstructorID() + ")\n";
        }
        report += "--------------------------------------------------\n";

        for (Attendance a : list) {
            report += a.getAttendanceID() + "   " + a.getStudentID() + "   " + a.getClassID() + "   "
                    + a.getDate() + "   " + a.getStatus() + "\n";
        }
        if (list.isEmpty()) {
            report += "No attendance records found.\n";
        }

        report += "--------------------------------------------------\n";
        report += "Total attended : " + countStatus(list, AttendanceStatus.PRESENT) + "\n";
        report += "Total late     : " + countStatus(list, AttendanceStatus.LATE) + "\n";
        report += "Total absent   : " + countStatus(list, AttendanceStatus.ABSENT) + "\n";
        report += "Total records  : " + list.size() + "\n";
        return report;
    }

    // used by the Student module: a student can only rate a class they came to
    public boolean hasAttended(String studentID, String classID) {
        Attendance a = findAttendance(studentID, classID);
        return a != null && a.getStatus() != AttendanceStatus.ABSENT;
    }
}
