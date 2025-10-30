
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
//import java.util.InputMismatchException;
import java.util.Scanner;
import java.lang.Character;
import java.sql.*;
import java.util.UUID;
import java.util.*;

// package <your.package>;

// package <your.package>;
import java.sql.*;
import javax.crypto.SecretKey;

public class SecuritySmokeTest {

    public static void main(String[] args) {
        boolean all = true;

        // Inputs that satisfy your policy (username 5-10 chars; password 8-32)
        String username = "User" + (System.currentTimeMillis()%100000);
        if (username.length() > 10) username = username.substring(0, 10);
        String password = "V7!qz#Lm9@Tx"; // 12-char complex

        all &= createAccount(username, password) && printPass("[SEC2] create");
        all &= verifyAccount(username, password) && printPass("[SEC2] verify");

        // Security-3 (optional)
        boolean t1 = SessionTimeout.isExpired(0L, SessionTimeout.DEFAULT_TIMEOUT_MS, SessionTimeout.DEFAULT_TIMEOUT_MS);
        boolean t2a = !SessionTimeout.isExpired(30*60*1000L, 59*60*1000L, SessionTimeout.DEFAULT_TIMEOUT_MS);
        boolean t2b =  SessionTimeout.isExpired(30*60*1000L, 90*60*1000L, SessionTimeout.DEFAULT_TIMEOUT_MS);
        System.out.println(t1 ? "[SEC3] 1h auto-logout: PASS" : "[SEC3] 1h auto-logout: FAIL");
        System.out.println((t2a && t2b) ? "[SEC3] timer reset: PASS" : "[SEC3] timer reset: FAIL");
        all &= t1 && t2a && t2b;

        System.out.println("\n==============================");
        System.out.println(all ? "ALL SECURITY TESTS: PASS ✅" : "SOME TESTS FAILED ❌");
        System.out.println("==============================");
    }

    private static boolean createAccount(String username, String pwd) {
        try (Connection conn = ConnectionUtility.getConnection()) {
            conn.setAutoCommit(false);

            int newId = 1;
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COALESCE(MAX(user_id)+1,1) FROM users")) {
                if (rs.next()) newId = rs.getInt(1);
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO users (user_id, user_role, first_name, last_name) VALUES (?,?,?,?)")) {
                ps.setInt(1, newId);
                ps.setInt(2, 0);
                ps.setString(3, "Auto");
                ps.setString(4, "User");
                ps.executeUpdate();
            }

            // Store according to login.AUTH_MODE (mirror it here: set true=HASHED / false=ENCRYPTED)
            boolean hashedMode = true; // set this to false to test ENCRYPTED mode
            String toStore;
            if (hashedMode) {
                toStore = SecurityUtil.hashPassword(pwd);
            } else {
                SecretKey key = SecurityUtil.loadAesKey();
                toStore = SecurityUtil.encryptAesGcm(key, pwd);
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO login (user_id, username, pword) VALUES (?,?,?)")) {
                ps.setInt(1, newId);
                ps.setString(2, username);
                ps.setString(3, toStore);
                ps.executeUpdate();
            }
            conn.commit();
            return true;
        } catch (Exception e) {
            System.out.println("createAccount error: " + e.getMessage());
            return false;
        }
    }

    private static boolean verifyAccount(String username, String pwd) {
        try (Connection conn = ConnectionUtility.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT pword FROM login WHERE username=?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return false;
                String stored = rs.getString(1);
                boolean hashedMode = true; // match the flag above (and login.java)
                if (hashedMode) {
                    return SecurityUtil.verifyHash(pwd, stored);
                } else {
                    javax.crypto.SecretKey key = SecurityUtil.loadAesKey();
                    String plain = SecurityUtil.decryptAesGcm(key, stored);
                    return pwd.equals(plain);
                }
            }
        } catch (Exception e) {
            System.out.println("verifyAccount error: " + e.getMessage());
            return false;
        }
    }

    private static boolean printPass(String msg) { System.out.println(msg + ": PASS"); return true; }
}
