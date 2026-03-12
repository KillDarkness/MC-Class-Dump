package dump;

public class Logger {
    
    // ANSI color codes
    private static final String RESET = "\u001B[0m";
    private static final String BLUE = "\u001B[0;34m";    // INFO - darker/lighter blue
    private static final String YELLOW = "\u001B[0;33m";  // WARN
    private static final String RED = "\u001B[0;31m";     // ERROR
    
    public static void info(String message) {
        System.out.println(BLUE + "[INFO]" + RESET + " " + message);
    }
    
    public static void warn(String message) {
        System.out.println(YELLOW + "[WARN]" + RESET + " " + message);
    }
    
    public static void error(String message) {
        System.err.println(RED + "[ERROR]" + RESET + " " + message);
    }
}
