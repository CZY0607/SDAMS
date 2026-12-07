package sdams.student;


import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ClassRegistrationService {
    private static final String REGISTRATIONS_FILE = "registrations.txt";

    public ClassRegistrationService() {

    }

    public void bookClass(String studentID, String classID) throws IOException, RegistrationException {
        Validator.checkID(studentID, "Student ID", "S");
        Validator.checkID(classID, "Class ID", "C");
        List<ClassRegistration> loadedRegistrations = loadAllRegistrations();

        for (ClassRegistration registration : loadedRegistrations) {
            if (registration.getStudentID().equals(studentID) && registration.getClassID().equals(classID) && registration.getStatus().equals("Booked")) {
                throw new RegistrationException("Student " + studentID + " is already booked for " + classID + ".");
            }

        }

        List<String> currentIDs = new ArrayList<>();

        for (ClassRegistration registration : loadedRegistrations) {
            currentIDs.add(registration.getRegistrationID());
        }

        String newRegistrationID = Validator.generateID(currentIDs, "R");

        LocalDate today = LocalDate.now();
        ClassRegistration newClass = new ClassRegistration(newRegistrationID, classID, today, "Booked", studentID);

        loadedRegistrations.add(newClass);

        saveAllRegistrations(loadedRegistrations);


    }

    public void cancelBooking(String registrationID, String studentID) throws IOException, RegistrationException {

        Validator.checkID(registrationID, "Registration ID", "R");
        Validator.checkID(studentID, "Student ID", "S");

        List<ClassRegistration> loadedRegistrations = loadAllRegistrations();

        for (ClassRegistration registration : loadedRegistrations) {
            if (registration.getRegistrationID().equals(registrationID) && registration.getStudentID().equals(studentID)) {

                if (registration.getStatus().equals("Cancelled")) {
                    throw new RegistrationException("Registration " + registrationID + " is already cancelled.");
                }

                if (!registration.getStatus().equals("Booked")) {
                    throw new RegistrationException("Registration " + registrationID + " cannot be cancelled.");
                }

                PaymentService paymentService = new PaymentService();

                if (paymentService.hasMadePayment(registrationID)) {
                    throw new RegistrationException("Registration " + registrationID + " has been paid already. " +
                            "Cannot cancel booking.");
                }


                registration.updateStatus("Cancelled");

                saveAllRegistrations(loadedRegistrations);
                return;
            }

        }

        throw new RegistrationException("Registration " + registrationID + " not found.");

    }

    public List<ClassRegistration> searchRegistration(String classID, String studentID) throws IOException {
        String cleanedClassID = "";
        if (classID != null) {
            cleanedClassID = classID.trim();
        }

        String cleanedStudentID = "";
        if (studentID != null) {
            cleanedStudentID = studentID.trim();
        }

        if (!cleanedClassID.isEmpty()) {
            Validator.checkID(cleanedClassID, "Class ID", "C");
        }


        if (!(cleanedStudentID.isEmpty())) {
            Validator.checkID(cleanedStudentID, "Student ID", "S");
        }


        List<ClassRegistration> loadedRegistrations = loadAllRegistrations();
        List<ClassRegistration> filteredRegistrations = new ArrayList<>();


        for (ClassRegistration registration : loadedRegistrations) {
            boolean classIDMatch = cleanedClassID.isEmpty() || registration.getClassID().equals(cleanedClassID);
            boolean studentIDMatch = cleanedStudentID.isEmpty() || registration.getStudentID().equals(cleanedStudentID);

            if (classIDMatch && studentIDMatch) {
                filteredRegistrations.add(registration);
            }
        }
        return filteredRegistrations;

    }

    public List<ClassRegistration> viewByStudent(String studentID) throws IOException {
        //Validate the studentID first before viewing it by student
        Validator.checkID(studentID, "Student ID", "S");

        //Load all the registrations into a new loadedRegistrations
        List<ClassRegistration> loadedRegistrations = loadAllRegistrations();

        //Created an empty list to filter and add the registrations for viewing by student
        List<ClassRegistration> filteredRegistrations = new ArrayList<>();
        for (ClassRegistration registration : loadedRegistrations) {
            if (registration.getStudentID().equals(studentID)) {
                filteredRegistrations.add(registration);
            }
        }
        return filteredRegistrations;
    }

    public void rescheduleClass(String registrationID, String studentID, String newClassID) throws IOException, RegistrationException {
        Validator.checkID(registrationID, "Registration ID", "R");
        Validator.checkID(studentID, "Student ID", "S");
        Validator.checkID(newClassID, "Class ID", "C");

        List<ClassRegistration> registrations = loadAllRegistrations();

        ClassRegistration selectedRegistration = null;

        for (ClassRegistration registration : registrations) {
            if (registration.getRegistrationID().equals(registrationID) && registration.getStudentID().equals(studentID)) {
                selectedRegistration = registration;
                break;
            }
        }

        if (selectedRegistration == null) {
            throw new RegistrationException("Registration " + registrationID + " not found for student " + studentID + ".");
        }

        if (!selectedRegistration.getStatus().equals("Booked")) {
            throw new RegistrationException("Registration " + registrationID + " cannot be rescheduled because it is not booked.");
        }

        for (ClassRegistration registration : registrations) {
            if (registration.getStudentID().equals(studentID) && registration.getClassID().equals(newClassID) &&
                    registration.getStatus().equals("Booked")) {
                throw new RegistrationException("Student " + studentID + " is already booked for " + newClassID + ".");
            }
        }

        PaymentService paymentService = new PaymentService();

        if (paymentService.hasMadePayment(registrationID)) {
            throw new RegistrationException("Registration " + registrationID + " has been paid already and cannot be rescheduled.");
        }

        selectedRegistration.rescheduleClass(newClassID);
        saveAllRegistrations(registrations);


    }

    private List<ClassRegistration> loadAllRegistrations() throws IOException {

        List<FileRecord> records = FileHelper.loadAll(REGISTRATIONS_FILE, 5);

        List<ClassRegistration> registrations = new ArrayList<>();

        for (FileRecord record : records) {
            String[] stringParts = record.getFields();
            try {
                ClassRegistration registration = new ClassRegistration(
                        stringParts[0], //Registration ID
                        stringParts[2], //Class ID
                        LocalDate.parse(stringParts[3]), //Booking Date
                        stringParts[4], //Status
                        stringParts[1] //Student ID
                );
                registrations.add(registration);
            }
            catch (IllegalArgumentException | java.time.DateTimeException e) {
                throw new IOException("Invalid registration data on line " + record.getLineNumber() + ": " + e.getMessage());
            }

        }

        return registrations;
    }

    private void saveAllRegistrations(List<ClassRegistration> newRegistrations) throws IOException {
        //Save all the registrations to the registrations file following the proper format.
        List<String> records = new ArrayList<>();
        for (ClassRegistration registration : newRegistrations) {
            String record =
                    registration.getRegistrationID() + "|" +
                            registration.getStudentID() + "|" +
                            registration.getClassID() + "|" +
                            registration.getBookingDate() + "|" +
                            registration.getStatus();
            records.add(record);

        }
        FileHelper.saveAll(REGISTRATIONS_FILE, records);
    }

    public ClassRegistration findRegistration(String registrationID) throws IOException, RegistrationException {
        Validator.checkID(registrationID, "Registration ID", "R");

        List<ClassRegistration> loadedRegistrations = loadAllRegistrations();

        for (ClassRegistration registration : loadedRegistrations) {
            if (registration.getRegistrationID().equals(registrationID)) {
                return registration;
            }
        }

        throw new RegistrationException("Registration " + registrationID + " not found.");

    }


}
