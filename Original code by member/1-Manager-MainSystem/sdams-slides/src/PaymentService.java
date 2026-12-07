import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.StringTokenizer;

public class PaymentService {

    private static final String FILE_NAME = "payments.txt";

    private BigDecimal calculate(int month, int year, boolean countOnly) {
        BigDecimal total = new BigDecimal("0.00");
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return total;
        }
        try {
            BufferedReader input = new BufferedReader(new FileReader(file));
            String line;
            while ((line = input.readLine()) != null) {
                try {
                    StringTokenizer tokens = new StringTokenizer(line, "|");
                    tokens.nextToken();
                    tokens.nextToken();
                    BigDecimal amount = new BigDecimal(tokens.nextToken());
                    LocalDate date = LocalDate.parse(tokens.nextToken());
                    tokens.nextToken();
                    String status = tokens.nextToken();
                    boolean sameYear = date.getYear() == year;
                    boolean sameMonth = month == 0 || date.getMonthValue() == month;
                    if (status.equals("PAID") && sameYear && sameMonth) {
                        if (countOnly) {
                            total = total.add(BigDecimal.ONE);
                        } else {
                            total = total.add(amount);
                        }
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

    public BigDecimal getRevenue(int month, int year) {
        return calculate(month, year, false);
    }

    public int countPayments(int month, int year) {
        return calculate(month, year, true).intValue();
    }

    public String generateRevenueReport(Integer month, Integer year) {
        if (month < 1 || month > 12) {
            throw new AppException("Month must be from 1 to 12");
        }
        String report = "REVENUE REPORT - " + TextUtil.MONTH_NAMES[month - 1] + " " + year + "\n";
        report += "Payments received: " + countPayments(month, year) + "\n";
        report += "Total revenue: " + getRevenue(month, year) + "\n";
        return report;
    }
}
