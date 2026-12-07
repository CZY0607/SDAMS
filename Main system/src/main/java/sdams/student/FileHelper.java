package sdams.student;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileHelper {

    private static File dataFile(String fileName) {
        File dir = new File("data");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return new File(dir, fileName);
    }

    public static List<FileRecord> loadAll(String filename, int expectedLength) throws IOException {
        Validator.checkInput(filename, "File Name");

        if (expectedLength <= 0) {
            throw new IllegalArgumentException("Expected field must be greater than 0");
        }
        File file = dataFile(filename);
        List<FileRecord> records = new ArrayList<>();
        if (!file.exists()) {
            return records;
        }

        int lineCount = 0;
        BufferedReader reader = null;
        try  {
            reader = new BufferedReader(new FileReader(file));
            String line;

            while ((line = reader.readLine()) != null) {
                lineCount++;
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] stringParts = line.split("\\|", -1);

                if (stringParts.length != expectedLength) {
                    throw new IOException("Invalid record on line " + lineCount + ". Expected " + expectedLength + " fields, but found " + stringParts.length + ".");
                }
               records.add(new FileRecord(lineCount, stringParts));
            }
        }
        finally {
            if (reader != null) {
                reader.close();
            }
        }
        return records;

    }

    public static void saveAll(String fileName, List<String> records) throws IOException {
        Validator.checkInput(fileName, "File Name");

        if (records == null) {
            throw new IllegalArgumentException("Records cannot be null.");
        }

        BufferedWriter writer = null;

        File file = dataFile(fileName);

        try {
            writer = new BufferedWriter(new FileWriter(file));

            for (String record : records) {
                writer.write(record);
                writer.newLine();

            }
        }

        finally {
            if (writer != null) {
                writer.close();
            }
        }
    }

}
