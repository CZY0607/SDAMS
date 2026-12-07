import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.util.StringTokenizer;

public class ClassRegistrationService {

    private static final String FILE_NAME = "registrations.txt";

    private int count(int month, int year, boolean cancelledOnly) {
        int total = 0;
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return 0;
        }
        try {
            BufferedReader input = new BufferedReader(new FileReader(file));
            String line;
            while ((line = input.readLine()) != null) {
                try {
                    StringTokenizer tokens = new StringTokenizer(line, "|");
                    tokens.nextToken();
                    tokens.nextToken();
                    tokens.nextToken();
                    LocalDate date = LocalDate.parse(tokens.nextToken());
                    String status = tokens.nextToken();
                    boolean sameYear = date.getYear() == year;
                    boolean sameMonth = month == 0 || date.getMonthValue() == month;
                    boolean statusMatches = !cancelledOnly || status.equals("CANCELLED");
                    if (sameYear && sameMonth && statusMatches) {
                        total++;
                    }
                } catch (Exception e) {
                    System.out.println("Skipped a bad line in " + FILE_NAME + ": " + line);
                }
            }
            input.close();
        } catch (IOException e) {
            throw new AppException("Cannot read " + FILE_NAME);
        }
        return total;
    }

    public int countRegistrations(int month, int year) {
        return count(month, year, false);
    }

    public int countCancelled(int month, int year) {
        return count(month, year, true);
    }
}
