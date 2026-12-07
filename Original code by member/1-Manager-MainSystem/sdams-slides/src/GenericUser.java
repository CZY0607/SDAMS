public class GenericUser extends User {

    private String role;
    private String extra;

    public GenericUser(String userID, String name, String contactNum, String password, String role, String extra) {
        super(userID, name, contactNum, password);
        this.role = role;
        this.extra = extra;
    }

    @Override
    public String getRole() {
        return role;
    }

    @Override
    public String getExtra() {
        return extra;
    }
}
