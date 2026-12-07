package sdams.instructor;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;


public class InstructorFile {

    private String fileName;

    public InstructorFile(String fileName) {
        this.fileName = "data/" + fileName;

        
        File folder = new File("data");
        if (!folder.exists()) {
            folder.mkdir();
        }
    }


    public ArrayList<String[]> readAll() {
        ArrayList<String[]> rows = new ArrayList<String[]>();

        File file = new File(fileName);
        if (!file.exists()) {
            return rows; // no file yet, so no records
        }

        try {
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    String[] fields = line.split("\\|", -1);
                    rows.add(fields);
                }
            }
            reader.close();
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + fileName);
        }

        return rows;
    }


    public void writeAll(List<String[]> rows) {
        try {
            PrintWriter writer = new PrintWriter(new FileWriter(fileName));
            for (int r = 0; r < rows.size(); r++) {
                String[] fields = rows.get(r);
                String line = "";
                for (int i = 0; i < fields.length; i++) {
                    String value = fields[i];
                    if (value == null) {
                        value = "";
                    }

                    value = value.replace("|", "/");
                    value = value.replace("\n", " ");
                    value = value.replace("\r", " ");

                    if (i > 0) {
                        line = line + "|";
                    }
                    line = line + value;
                }
                writer.println(line);
            }
            writer.close();
        } catch (IOException e) {
            throw new IllegalStateException("Cannot save " + fileName);
        }
    }
}
