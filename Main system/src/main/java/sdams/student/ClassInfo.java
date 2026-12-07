package sdams.student;

import java.util.List;

public class ClassInfo {

    private String classID;
    private String instructorID;
    private double price;

    public ClassInfo(String classID, String instructorID, double price) {
        this.classID = classID;
        this.instructorID = instructorID;
        this.price = price;
    }

    public String getClassID() {
        return classID;
    }

    public String getInstructorID() {
        return instructorID;
    }

    public double getPrice() {
        return price;
    }

    public static ClassInfo find(List<ClassInfo> classes, String classID) {
        for (ClassInfo info : classes) {
            if (info.getClassID().equals(classID)) {
                return info;
            }
        }

        return null;
    }
}
