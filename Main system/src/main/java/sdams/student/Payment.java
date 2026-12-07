package sdams.student;


import java.time.LocalDate;

public class Payment {

    private String paymentID;
    private String registrationID;
    private String StudentID;
    private double amount;
    private LocalDate paymentDate;
    private String paymentMethod;
    private String status;

    public Payment(String paymentID, String registrationID, String StudentID,
                   double amount, LocalDate paymentDate, String paymentMethod,
                   String status) {
        //Validates everything before all the values are properly assigned.
        Validator.checkID(paymentID, "Payment ID", "P");
        Validator.checkID(registrationID, "Registration ID", "R");
        Validator.checkID(StudentID, "Student ID", "S");
        Validator.checkLocalDate(paymentDate, "Payment Date");
        Validator.validateStatus(paymentMethod, "Payment Method", new String[] {"Card", "Cash", "Banking", "E-Wallet"});
        Validator.validateStatus(status, "Payment Status", new String[] {"Paid", "Refunded"});
        Validator.checkAmount(amount, "Payment Amount");

        //Assign all the proper values.
        this.paymentID = paymentID;
        this.registrationID = registrationID;
        this.StudentID = StudentID;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
        this.status = status;

    }

    public String getPaymentID() {
        return paymentID;
    }

    public String getRegistrationID() {
        return registrationID;
    }

    public String getStudentID() {
        return StudentID;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public void updateStatus(String status) {
        Validator.validateStatus(status, "Payment Status", new String[] {"Paid", "Refunded"});
        if (this.status.equals("Refunded")) {
            throw new IllegalArgumentException("A refunded payment cannot be changed.");
        }

        this.status = status;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getStatus() {
        return status;
    }


}
