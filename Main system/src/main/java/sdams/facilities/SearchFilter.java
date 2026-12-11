package sdams.facilities;

public class SearchFilter {

    public static boolean matchKeyword(String id, String name, String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return true;
        }
        String lowerKeyword = keyword.trim().toLowerCase();
        return id.toLowerCase().contains(lowerKeyword)
                || name.toLowerCase().contains(lowerKeyword);
    }

    public static boolean matchFilter(String value, String selected) {
        if (selected == null || selected.equals("All")) {
            return true;
        }
        return value.trim().equalsIgnoreCase(selected);
    }
}
