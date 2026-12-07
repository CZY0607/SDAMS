public abstract class User {

    private String userID;
    private String name;
    private String contactNum;
    private String password;

    public User(String userID, String name, String contactNum, String password) {
        this.userID = userID;
        this.name = name;
        this.contactNum = contactNum;
        this.password = password;
    }

    public String getID() {
        return userID;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContact() {
        return contactNum;
    }

    public void setContact(String contact) {
        this.contactNum = contact;
    }

    public String getPassword() {
        return password;
    }

    public String getExtra() {
        return "";
    }

    public abstract String getRole();

    protected Boolean verifyPassword(String password) {
        return this.password.equals(password);
    }

    protected Boolean changePassword(String oldPwd, String newPwd) {
        if (!verifyPassword(oldPwd)) {
            return false;
        }
        this.password = newPwd;
        return true;
    }
}
