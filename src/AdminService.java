import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
//import java.util.InputMismatchException;
import java.util.Scanner;
import java.lang.Character;
import java.sql.*;

public class AdminService {

    // --- Role mapping (aligns with your users.user_role SMALLINT) ---
    public static final int ROLE_USER    = 0;
    public static final int ROLE_MANAGER = 1;
    public static final int ROLE_ADMIN   = 2;

    // --- Policy knobs (adjust if your sprint decided different limits) ---
    private static final int MAX_DIRECT_REPORTS = 5; // Admin3 cap we discussed

    // ========== BASIC QUERIES ==========
    public static boolean isAdmin(int userId) {
        try (Connection c = ConnectionUtility.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT 1 FROM users WHERE user_id=? AND user_role=?")) {
            ps.setInt(1, userId);
            ps.setInt(2, ROLE_ADMIN);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            System.out.println("isAdmin error: " + e.getMessage());
            return false;
        }
    }

    public static Integer getUserRole(int userId) {
        try (Connection c = ConnectionUtility.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT user_role FROM users WHERE user_id=?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
                return null;
            }
        } catch (Exception e) {
            System.out.println("getUserRole error: " + e.getMessage());
            return null;
        }
    }

    private static int countAdmins(Connection c) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
            "SELECT COUNT(*) FROM users WHERE user_role=?")) {
            ps.setInt(1, ROLE_ADMIN);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // ========== ROLE CHANGES ==========
    /**
     * Promote/Demote a user. Only admins can call.
     * Protects against removing the LAST admin.
     */
    public static boolean setUserRole(int actorAdminId, int targetUserId, int newRole) {
        // Basic checks
        if (!isAdmin(actorAdminId)) {
            System.out.println("setUserRole: actor is not admin");
            return false;
        }
        if (newRole < ROLE_USER || newRole > ROLE_ADMIN) {
            System.out.println("setUserRole: invalid role " + newRole);
            return false;
        }

        try (Connection c = ConnectionUtility.getConnection()) {
            c.setAutoCommit(false);

            Integer current = getUserRole(targetUserId);
            if (current == null) {
                System.out.println("setUserRole: target user not found");
                c.rollback();
                return false;
            }

            // if demoting an admin, ensure at least one admin remains
            if (current == ROLE_ADMIN && newRole != ROLE_ADMIN) {
                int adminCount = countAdmins(c);
                if (adminCount <= 1) {
                    System.out.println("setUserRole: cannot demote last remaining admin");
                    c.rollback();
                    return false;
                }
            }

            try (PreparedStatement ps = c.prepareStatement(
                "UPDATE users SET user_role=? WHERE user_id=?")) {
                ps.setInt(1, newRole);
                ps.setInt(2, targetUserId);
                int updated = ps.executeUpdate();
                if (updated != 1) {
                    c.rollback();
                    return false;
                }
            }

            c.commit();
            return true;
        } catch (Exception e) {
            System.out.println("setUserRole error: " + e.getMessage());
            return false;
        }
    }

    // ========== MANAGER RELATIONSHIPS ==========
    /**
     * Create/ensure manager role for managerId, enforce cap of direct reports,
     * and insert manager_list(manager, employee). Only admins can call.
     */
    public static boolean assignEmployeeToManager(int actorAdminId, int managerId, int employeeId) {
        if (!isAdmin(actorAdminId)) {
            System.out.println("assignEmployeeToManager: actor is not admin");
            return false;
        }
        if (managerId == employeeId) {
            System.out.println("assignEmployeeToManager: manager cannot be their own employee");
            return false;
        }

        try (Connection c = ConnectionUtility.getConnection()) {
            c.setAutoCommit(false);

            // ensure manager has at least MANAGER role
            Integer mRole = getUserRole(managerId);
            Integer eRole = getUserRole(employeeId);
            if (mRole == null || eRole == null) {
                System.out.println("assignEmployeeToManager: manager/employee not found");
                c.rollback();
                return false;
            }
            if (mRole < ROLE_MANAGER) {
                try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE users SET user_role=? WHERE user_id=?")) {
                    ps.setInt(1, ROLE_MANAGER);
                    ps.setInt(2, managerId);
                    ps.executeUpdate();
                }
            }

            // enforce cap
            int currentCount = 0;
            try (PreparedStatement ps = c.prepareStatement(
                "SELECT COUNT(*) FROM manager_list WHERE id_manager=?")) {
                ps.setString(1, String.valueOf(managerId));
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    currentCount = rs.getInt(1);
                }
            }
            if (currentCount >= MAX_DIRECT_REPORTS) {
                System.out.println("assignEmployeeToManager: manager has reached cap of " + MAX_DIRECT_REPORTS);
                c.rollback();
                return false;
            }

            // prevent duplicate pair
            try (PreparedStatement ps = c.prepareStatement(
                "SELECT 1 FROM manager_list WHERE id_manager=? AND id_employee=?")) {
                ps.setString(1, String.valueOf(managerId));
                ps.setString(2, String.valueOf(employeeId));
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("assignEmployeeToManager: pair already exists");
                        c.rollback();
                        return false;
                    }
                }
            }

            // insert pair
            try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO manager_list (id_manager, id_employee) VALUES (?,?)")) {
                ps.setString(1, String.valueOf(managerId));
                ps.setString(2, String.valueOf(employeeId));
                ps.executeUpdate();
            }

            c.commit();
            return true;
        } catch (Exception e) {
            System.out.println("assignEmployeeToManager error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Remove a manager->employee relationship. Only admins can call.
     */
    public static boolean unassignEmployeeFromManager(int actorAdminId, int managerId, int employeeId) {
        if (!isAdmin(actorAdminId)) {
            System.out.println("unassignEmployeeFromManager: actor is not admin");
            return false;
        }
        try (Connection c = ConnectionUtility.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "DELETE FROM manager_list WHERE id_manager=? AND id_employee=?")) {
            ps.setString(1, String.valueOf(managerId));
            ps.setString(2, String.valueOf(employeeId));
            int deleted = ps.executeUpdate();
            return deleted > 0;
        } catch (Exception e) {
            System.out.println("unassignEmployeeFromManager error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Count direct reports for a manager (helper for tests/UI).
     */
    public static int countDirectReports(int managerId) {
        try (Connection c = ConnectionUtility.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT COUNT(*) FROM manager_list WHERE id_manager=?")) {
            ps.setString(1, String.valueOf(managerId));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (Exception e) {
            System.out.println("countDirectReports error: " + e.getMessage());
            return -1;
        }
    }
}