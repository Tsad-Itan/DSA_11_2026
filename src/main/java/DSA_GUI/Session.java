package DSA_GUI;

/** Keeps the logged-in user for the running session (nothing is persisted). */
public final class Session {
    private static String username;
    private static String role;

    private Session() { }

    public static void start(String user, String userRole) { username = user; role = userRole; }
    public static void clear() { username = null; role = null; }
    public static boolean isAdmin() { return "admin".equals(role); }
    public static String displayName(String fallback) {
        return (username == null || username.isEmpty()) ? fallback : username;
    }
}
