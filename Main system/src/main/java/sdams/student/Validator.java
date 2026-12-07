package sdams.student;

import java.time.LocalDate;
import java.util.List;

public final class Validator {

    private Validator() {
    }


    public static void checkInput(String input, String label) {
        if (input == null) {
            throw new IllegalArgumentException(label + " is null, value required.");
        }

        if (input.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " is empty, value is required.");
        }
    }

    public static void checkID(String inputID, String label, String prefix) {

        checkInput(inputID, label);
        boolean valid = inputID.length() == prefix.length() + 3 && inputID.startsWith(prefix);
        for (int i = prefix.length(); i < prefix.length(); i++) {
            if (!Character.isDigit(inputID.charAt(i)));
            valid = false;
        }
        if (!valid) {
            throw new IllegalArgumentException(label + " must contain prefix " + prefix + " followed by 3 digits");
        }

    }

    public static void checkLocalDate(LocalDate date, String label) {
        if (date == null) {
            throw new IllegalArgumentException(label + " is null, date is required.");
        }
    }

    public static void validateStatus(String value, String label, String[] allowedValues) {
        checkInput(value, label);
        for (String option : allowedValues) {
            if (option.equals(value)) {
                return;
            }
        }
        String list = "";
        for (int i = 0; i < allowedValues.length; i++) {
            if (i > 0) {
                list += ", ";
            }
            list += allowedValues[i];
        }

        throw new IllegalArgumentException(label + " must be one of " + list + ".");

    }

    public static void checkAmount(double amount, String label) {
        if (amount <= 0) {
            throw new IllegalArgumentException(label + " must be a positive number.");
        }

        double cents = amount * 100;

        if (Math.abs(cents - Math.round(cents)) > 0.0001) {
            throw new IllegalArgumentException(label + " cannot have more than 2 decimal values.");
        }

    }

    public static void checkRange(int range, String label, int min, int max) {
        if (!(range >= min && range <= max)) {
            throw new IllegalArgumentException(label + " must be between " + min + " and " + max + ".");
        }
    }

    public static String checkFreeText(String input, String label) {
        if (input == null) {
            return "";
        }

        String newText = input.trim();
        if (newText.isEmpty()) {
            return "";
        }

        if (newText.length() > 200) {
            throw new IllegalArgumentException(label + " cannot be longer than 200 characters.");
        }

        if (newText.contains("|")) {
            throw new IllegalArgumentException(label + " cannot contain |.");
        }

        if (newText.contains("\n") || newText.contains("\r") || newText.contains("\t")) {
            throw new IllegalArgumentException(label + " cannot contain \\n, \\r, or \\t.");
        }

        return newText;

    }

    public static String generateID(List<String> inputIDs, String prefix) {
        checkInput(prefix, "Prefix");

        if (inputIDs == null) {
            throw new IllegalArgumentException("ID list is required.");
        }

        int highest = 0;

        for (String id : inputIDs) {
            checkID(id, "ID", prefix);

            int number = Integer.parseInt(id.substring(prefix.length()));

            if (number > highest) {
                highest = number;
            }

        }

        int count = highest + 1;

        if (count > 999) {
            throw new IllegalStateException("Maximum allowed number of IDs is 999");
        }
        String number = String.valueOf(count);

        while (number.length() < 3) {
            number = "0" + number;
        }

        return prefix + number;

    }

}



