package sdams.attendanceofficer;

import sdams.general.FileStore;
import sdams.general.User;
import sdams.general.UserService;
import sdams.instructor.TrainingClass;
import sdams.instructor.TrainingClassService;
import sdams.student.ClassRegistration;
import sdams.student.ClassRegistrationService;
import sdams.student.Student;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Class diagram: AttendanceService - records, searches, updates and reports on attendance.
 *
 * Integration with the other modules:
 *   - classes come from Member 4's TrainingClassService (training_classes.txt)
 *   - registered students come from Member 3's ClassRegistrationService (registrations.txt)
 *   - student names come from the shared UserService (users.txt)
 *   - hasAttended(studentID, classID) is passed to Member 3's InstructorRatingService so a
 *     student can only rate a class after attendance has been recorded for them.
 *
 * Business rules:
 *   - attendance can only be recorded for a class that has started and is not CANCELLED
 *   - the student must have an active ("Booked") registration for that class
 *   - one attendance record per student per class (later changes go through updateAttendance)
 */
public class AttendanceService {

    private static final String ATTENDANCE_FILE = "attendance.txt";
    private static final int FIELDS = 5;

    private final FileStore attendanceFile;
    private final TrainingClassService classService;
    private final ClassRegistrationService registrationService;
    private UserService userService;

    /** Used where no UserService is at hand (e.g. the rating check in the Student module). */
    public AttendanceService() {
        this(null);
    }

    public AttendanceService(UserService userService) {
        this.attendanceFile = new FileStore(ATTENDANCE_FILE);
        this.classService = new TrainingClassService();
        this.registrationService = new ClassRegistrationService();
        this.userService = userService;
    }

    // =========================================================================================
    // Classes and registered students
    // =========================================================================================

    /** Every class that is not cancelled, earliest first. */
    public List<TrainingClass> viewScheduledClasses() {
        List<TrainingClass> classes = new ArrayList<>();
        for (TrainingClass c : classService.viewAllClasses()) {
            if (!"CANCELLED".equals(c.getStatus())) {
                classes.add(c);
            }
        }
        classes.sort(Comparator.comparing(TrainingClass::getSchedule));
        return classes;
    }

    /** classID -> TrainingClass for every class, including cancelled ones (used for filters). */
    public Map<String, TrainingClass> classMap() {
        Map<String, TrainingClass> map = new LinkedHashMap<>();
        for (TrainingClass c : classService.viewAllClasses()) {
            map.put(c.getClassID(), c);
        }
        return map;
    }

    /** UML: viewRegisteredStudents(classID) - students with an active booking for the class. */
    public List<Student> viewRegisteredStudents(String classID) {
        TrainingClass trainingClass = requireClass(classID);
        List<Student> students = new ArrayList<>();
        for (String studentID : registeredStudentIDs(trainingClass.getClassID())) {
            User user = users().findById(studentID);
            if (user instanceof Student) {
                students.add((Student) user);
            }
        }
        students.sort(Comparator.comparing(User::getID));
        return students;
    }

    /** Name of a student, or "(unknown)" if the account no longer exists. */
    public String studentName(String studentID) {
        User user = users().findById(studentID);
        return user == null ? "(unknown)" : user.getName();
    }

    // =========================================================================================
    // Record / search / update
    // =========================================================================================

    /** UML: addAttendance(studentID, classID, status) - creates a new attendance record. */
    public Attendance addAttendance(String studentID, String classID, String status) {
        String cleanStatus = Attendance.normaliseStatus(status);
        TrainingClass trainingClass = requireRecordableClass(classID);
        String sid = requireStudentID(studentID);

        if (!registeredStudentIDs(trainingClass.getClassID()).contains(sid)) {
            throw new IllegalArgumentException("Student " + sid + " is not registered for class "
                    + trainingClass.getClassID() + ".");
        }

        List<Attendance> all = viewAllAttendance();
        for (Attendance a : all) {
            if (a.getStudentID().equals(sid) && a.getClassID().equals(trainingClass.getClassID())) {
                throw new IllegalArgumentException("Attendance for " + sid + " in " + trainingClass.getClassID()
                        + " is already recorded (" + a.getAttendanceID() + "). Update it instead.");
            }
        }

        Attendance record = new Attendance(nextID(all), sid, trainingClass.getClassID(),
                trainingClass.getSchedule().toLocalDate(), cleanStatus);
        all.add(record);
        saveAll(all);
        return record;
    }

    /**
     * Used by the "Record attendance" screen: adds a new record, or updates the existing one
     * if the student already has attendance for that class.
     * @return true if a new record was created, false if an existing one was updated
     */
    public boolean recordAttendance(String studentID, String classID, String status) {
        Attendance existing = findAttendance(studentID, classID);
        if (existing == null) {
            addAttendance(studentID, classID, status);
            return true;
        }
        requireRecordableClass(classID);
        updateAttendance(existing.getAttendanceID(), status);
        return false;
    }

    /** Every attendance record in the file, in the order it was saved. */
    public List<Attendance> viewAllAttendance() {
        List<Attendance> list = new ArrayList<>();
        int line = 0;
        for (String[] row : attendanceFile.readAll()) {
            line++;
            if (row.length != FIELDS) {
                throw new IllegalStateException("Invalid attendance record on line " + line
                        + ": expected " + FIELDS + " fields.");
            }
            try {
                list.add(new Attendance(row[0], row[1], row[2], LocalDate.parse(row[3]), row[4]));
            } catch (RuntimeException ex) {
                throw new IllegalStateException("Invalid attendance record on line " + line + ": "
                        + ex.getMessage(), ex);
            }
        }
        return list;
    }

    /** UML: searchAttendance(classID) - every record for one class. */
    public List<Attendance> searchAttendance(String classID) {
        return filterAttendance(null, classID, null, null, null, null);
    }

    /** The record for one student in one class, or null if none has been recorded. */
    public Attendance findAttendance(String studentID, String classID) {
        for (Attendance a : viewAllAttendance()) {
            if (a.getStudentID().equalsIgnoreCase(trim(studentID)) && a.getClassID().equalsIgnoreCase(trim(classID))) {
                return a;
            }
        }
        return null;
    }

    /** UML: updateAttendance(attendanceID, status). */
    public void updateAttendance(String attendanceID, String status) {
        String cleanStatus = Attendance.normaliseStatus(status);
        String id = trim(attendanceID).toUpperCase(Locale.ROOT);
        List<Attendance> all = viewAllAttendance();
        for (Attendance a : all) {
            if (a.getAttendanceID().equals(id)) {
                a.updateStatus(cleanStatus);
                saveAll(all);
                return;
            }
        }
        throw new IllegalArgumentException("Attendance record " + id + " not found.");
    }

    /**
     * Filters records. Any argument that is null or blank is ignored.
     * Student, class and instructor IDs match exactly; discipline matches ignoring case;
     * from/to are inclusive dates.
     */
    public List<Attendance> filterAttendance(String studentID, String classID, String instructorID,
                                             String discipline, LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException("'From' date must not be after 'To' date.");
        }
        String sid = trim(studentID).toUpperCase(Locale.ROOT);
        String cid = trim(classID).toUpperCase(Locale.ROOT);
        String iid = trim(instructorID).toUpperCase(Locale.ROOT);
        String disc = trim(discipline);
        boolean needClass = !iid.isEmpty() || !disc.isEmpty();
        Map<String, TrainingClass> classes = needClass ? classMap() : null;

        List<Attendance> out = new ArrayList<>();
        for (Attendance a : viewAllAttendance()) {
            if (!sid.isEmpty() && !a.getStudentID().equals(sid)) continue;
            if (!cid.isEmpty() && !a.getClassID().equals(cid)) continue;
            if (from != null && a.getDate().isBefore(from)) continue;
            if (to != null && a.getDate().isAfter(to)) continue;
            if (needClass) {
                TrainingClass c = classes.get(a.getClassID());
                if (c == null) continue;
                if (!iid.isEmpty() && !c.getInstructorID().equals(iid)) continue;
                if (!disc.isEmpty() && !c.getDiscipline().equalsIgnoreCase(disc)) continue;
            }
            out.add(a);
        }
        out.sort(Comparator.comparing(Attendance::getDate).thenComparing(Attendance::getClassID)
                .thenComparing(Attendance::getStudentID));
        return out;
    }

    // =========================================================================================
    // Summaries and reports
    // =========================================================================================

    /** Counts in the order {present, late, absent}. */
    public static int[] countStatuses(List<Attendance> records) {
        int[] counts = new int[3];
        for (Attendance a : records) {
            switch (a.getAttendanceStatus()) {
                case Attendance.PRESENT: counts[0]++; break;
                case Attendance.LATE:    counts[1]++; break;
                default:                 counts[2]++; break;
            }
        }
        return counts;
    }

    /** studentID -> {present, late, absent}, sorted by student ID. */
    public static Map<String, int[]> summariseByStudent(List<Attendance> records) {
        Map<String, int[]> map = new TreeMap<>();
        for (Attendance a : records) {
            add(map.computeIfAbsent(a.getStudentID(), k -> new int[3]), a);
        }
        return map;
    }

    /** classID -> {present, late, absent}, sorted by class ID. */
    public static Map<String, int[]> summariseByClass(List<Attendance> records) {
        Map<String, int[]> map = new TreeMap<>();
        for (Attendance a : records) {
            add(map.computeIfAbsent(a.getClassID(), k -> new int[3]), a);
        }
        return map;
    }

    /** Percentage of records that are Present or Late (0 when there are none). */
    public static double attendanceRate(int[] counts) {
        int total = counts[0] + counts[1] + counts[2];
        return total == 0 ? 0 : (counts[0] + counts[1]) * 100.0 / total;
    }

    /**
     * UML: generateAttendanceReport(studentID, classID).
     * Give a student ID, a class ID, both, or neither (= every record).
     */
    public String generateAttendanceReport(String studentID, String classID) {
        String sid = trim(studentID).toUpperCase(Locale.ROOT);
        String cid = trim(classID).toUpperCase(Locale.ROOT);
        if (!sid.isEmpty()) requireStudentID(sid);
        Map<String, TrainingClass> classes = classMap();
        if (!cid.isEmpty() && !classes.containsKey(cid)) {
            throw new IllegalArgumentException("Class " + cid + " not found.");
        }

        List<Attendance> records = filterAttendance(sid, cid, null, null, null, null);
        String line = repeat('-', 86);
        StringBuilder sb = new StringBuilder();
        sb.append("ATTENDANCE REPORT").append(nl());
        if (!sid.isEmpty()) sb.append("Student : ").append(sid).append(" - ").append(studentName(sid)).append(nl());
        if (!cid.isEmpty()) {
            TrainingClass c = classes.get(cid);
            sb.append("Class   : ").append(cid).append(" - ").append(c.getDiscipline())
                    .append(" (").append(c.getSchedule().toLocalDate()).append(", instructor ")
                    .append(c.getInstructorID()).append(")").append(nl());
        }
        if (sid.isEmpty() && cid.isEmpty()) sb.append("Scope   : all records").append(nl());
        sb.append("Generated: ").append(LocalDate.now()).append(nl()).append(line).append(nl());

        sb.append(String.format("%-8s %-6s %-22s %-6s %-18s %-11s %-8s%n",
                "Record", "Stud.", "Name", "Class", "Discipline", "Date", "Status"));
        sb.append(line).append(nl());
        for (Attendance a : records) {
            TrainingClass c = classes.get(a.getClassID());
            sb.append(String.format("%-8s %-6s %-22s %-6s %-18s %-11s %-8s%n",
                    a.getAttendanceID(), a.getStudentID(), cut(studentName(a.getStudentID()), 22),
                    a.getClassID(), cut(c == null ? "-" : c.getDiscipline(), 18), a.getDate(),
                    a.getAttendanceStatus()));
        }
        if (records.isEmpty()) {
            sb.append("No attendance records found.").append(nl());
        }
        sb.append(line).append(nl());

        int[] n = countStatuses(records);
        sb.append(String.format("Total attended (Present) : %d%n", n[0]));
        sb.append(String.format("Total late               : %d%n", n[1]));
        sb.append(String.format("Total absent             : %d%n", n[2]));
        sb.append(String.format("Total records            : %d%n", records.size()));
        sb.append(String.format("Attendance rate          : %.1f%% (present + late)%n", attendanceRate(n)));
        return sb.toString();
    }

    // =========================================================================================
    // Integration with the Student module
    // =========================================================================================

    /** True if attendance is recorded as Present or Late. Used as the rating pre-check. */
    public boolean hasAttended(String studentID, String classID) {
        Attendance a = findAttendance(studentID, classID);
        return a != null && a.isAttended();
    }

    // =========================================================================================
    // Helpers
    // =========================================================================================

    private UserService users() {
        if (userService == null) {
            userService = new UserService();
        }
        return userService;
    }

    private TrainingClass requireClass(String classID) {
        String cid = trim(classID).toUpperCase(Locale.ROOT);
        if (!cid.matches("C\\d{3}")) {
            throw new IllegalArgumentException("Class ID must follow the format C001.");
        }
        TrainingClass c = classService.searchClass(cid);
        if (c == null) {
            throw new IllegalArgumentException("Class " + cid + " not found.");
        }
        return c;
    }

    private TrainingClass requireRecordableClass(String classID) {
        TrainingClass c = requireClass(classID);
        if ("CANCELLED".equals(c.getStatus())) {
            throw new IllegalArgumentException("Class " + c.getClassID() + " is cancelled.");
        }
        if (c.getSchedule().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Class " + c.getClassID() + " has not started yet (starts "
                    + c.getSchedule().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + ").");
        }
        return c;
    }

    private String requireStudentID(String studentID) {
        String sid = trim(studentID).toUpperCase(Locale.ROOT);
        if (!sid.matches("S\\d{3}")) {
            throw new IllegalArgumentException("Student ID must follow the format S001.");
        }
        return sid;
    }

    private List<String> registeredStudentIDs(String classID) {
        List<String> ids = new ArrayList<>();
        try {
            for (ClassRegistration r : registrationService.searchRegistration(classID, null)) {
                if ("Booked".equals(r.getStatus()) && !ids.contains(r.getStudentID())) {
                    ids.add(r.getStudentID());
                }
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Cannot read registrations: " + ex.getMessage(), ex);
        }
        return ids;
    }

    private static String nextID(List<Attendance> all) {
        int highest = 0;
        for (Attendance a : all) {
            highest = Math.max(highest, Integer.parseInt(a.getAttendanceID().substring(2)));
        }
        if (highest >= 9999) {
            throw new IllegalStateException("Maximum attendance ID AT9999 has been reached.");
        }
        return String.format("AT%04d", highest + 1);
    }

    private void saveAll(List<Attendance> all) {
        List<String[]> rows = new ArrayList<>();
        for (Attendance a : all) {
            rows.add(new String[]{a.getAttendanceID(), a.getStudentID(), a.getClassID(),
                    a.getDate().toString(), a.getAttendanceStatus()});
        }
        attendanceFile.writeAll(rows);
    }

    private static void add(int[] counts, Attendance a) {
        int[] one = countStatuses(java.util.Collections.singletonList(a));
        for (int i = 0; i < 3; i++) counts[i] += one[i];
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }

    private static String cut(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 1) + "~";
    }

    private static String repeat(char c, int n) {
        return String.valueOf(c).repeat(n);
    }

    private static String nl() {
        return System.lineSeparator();
    }
}
