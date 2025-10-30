// package <your.package>;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
//import java.util.InputMismatchException;
import java.util.Scanner;
import java.lang.Character;




// package <your.package>;
public class SessionTimeout {
    public static final long DEFAULT_TIMEOUT_MS = 60L * 60L * 1000L; // 1 hour
    public static boolean isExpired(long lastActivityMs, long nowMs, long timeoutMs) {
        return (nowMs - lastActivityMs) >= timeoutMs;
    }
    public static long markActivity(long nowMs) { return nowMs; }
}

