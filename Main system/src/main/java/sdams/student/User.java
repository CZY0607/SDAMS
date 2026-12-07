package sdams.student;

public abstract class User {

    private String userID;
    private String name;
    private String contactNum;
    private String password;

    public User(String userID, String name, String contactNumber, String password) {
        checkPass(password);
        checkUserID(userID);
        checkContact(contactNumber);
        this.userID = userID;
        this.name = validateName(name);
        this.contactNum = contactNumber;
        this.password = password;
    }


    abstract public String getRole();


    public String getID() {
        return userID;
    }


    public String getName() {
        return name;
    }

    public String getContact() {
        return contactNum;
    }

    // Needed by UserService to save the password into users.txt
    public String getPassword() {
        return password;
    }

    public void setName(String name) {
        this.name = validateName(name);
    }

    public void setContact(String contact) {
        checkContact(contact);
        this.contactNum = contact;
    }

    public boolean verifyPassword(String password) {
        if (password == null){
            throw new IllegalArgumentException("Password is required.");
        }
        return this.password.equals(password);

    }

    public boolean changePassword(String oldPassword, String newPassword) {

        if (!verifyPassword(oldPassword)) {
            return false;
        }
        checkPass(newPassword);
        this.password = newPassword;

        return true;

    }

    private void checkPass(String input){
        if (input == null) {
            throw new IllegalArgumentException("Password is required");
        }

        if (input.trim().isEmpty()) {
            throw new IllegalArgumentException("Password is required");
        }

        if  (!(input.length() >= 6 && input.length() <= 30)) {
            throw new IllegalArgumentException("Password must be 6 to 30 characters.");
        }
        if (input.contains(" ")) {
            throw new IllegalArgumentException("Password cannot contain spaces.");
        }
        if (input.contains("|") || input.contains("\n") || input.contains("\r") || input.contains("\t")) {
            throw new IllegalArgumentException("Password cannot contain |, \\n, \\r, or \\t.");
        }

    }

    protected final void checkInput(String input, String label){
        if  (input == null) {
            throw new IllegalArgumentException(label + " is null, value required.");
        }

        if (input.isBlank()) {
            throw new IllegalArgumentException(label + " is empty, value is required.");
        }
    }

    private void checkContact(String contact) {

        //Check for null and empty first before checking for digits
        checkInput(contact, "ContactNumber");
        //Loop through the input and check if each character is a digit
        for (int i = 0; i < contact.length(); i++) {
            if (!Character.isDigit(contact.charAt(i))) {
                //throw and exception if one of the characters is not a digit
                throw new IllegalArgumentException("Contact number must contain digits only");
            }

        }
        if (!(contact.length() >= 6 && contact.length() <= 12)) {
            throw new IllegalArgumentException("Contact number must be 6 to 12 digits.");
        }
    }

    private void checkUserID(String ID) {
        checkInput(ID, "UserID");

        boolean valid = ID.length() == 4 && Character.isUpperCase(ID.charAt(0));
        for (int i = 1; valid && i < 4; i++) {
            if(!Character.isDigit(ID.charAt(i))) {
                valid = false;
            }
        }

        if (!valid) {
            throw new IllegalArgumentException("UserID must be one upper case letter followed by 3 digits");
        }
    }

    private String validateName(String name) {
        checkInput(name, "Name");
        String properName = name.trim();

        if (!(properName.length() >= 2 && properName.length() <= 50)) {
            throw new IllegalArgumentException("Name must be between 2 and 50 characters");
        }
        boolean foundLetter = false;

        for (int i = 0; i < properName.length(); i++) {
            char c = properName.charAt(i);
            if (Character.isLetter(c)) {
                foundLetter = true;
            }
            if (!(Character.isLetter(c) || c == ' ' || c == '\'' || c == '-')) {
                throw new IllegalArgumentException("Name contains an invalid character.");
            }

        }
        if (!foundLetter) {
            throw new IllegalArgumentException("Name must contain at least one letter.");
        }

        return properName;


    }







}

