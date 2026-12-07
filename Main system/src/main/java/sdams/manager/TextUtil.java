package sdams.manager;

public class TextUtil {

    public static final String[] MONTH_NAMES = {"January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"};

    public static String pad(String text, int width) {
        String result = text;
        while (result.length() < width) {
            result = result + " ";
        }
        return result;
    }

    public static String padLeft(String text, int width) {
        String result = text;
        while (result.length() < width) {
            result = " " + result;
        }
        return result;
    }
}
