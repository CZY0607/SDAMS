package sdams.student;

public class FileRecord {

    private final int lineNumber;
    private final String[] fields;

    public FileRecord(int lineNumber, String[] fields) {
        this.lineNumber = lineNumber;
        this.fields = fields;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public String[] getFields() {
        return fields;
    }
}
