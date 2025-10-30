// package <your.package>;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class AdminSmokeTest {
    public static void main(String[] args) {
        // You’ll need actual user IDs present in your DB. Update these:
        int ACTOR_ADMIN = 201;   // must be an existing admin user_id
        int TARGET_USER = 121;   // an existing user to promote/demote
        int MANAGER_ID  = 121;   // existing user who will be/act as manager
        int EMPLOYEE_ID = 301;   // existing user who will be assigned to manager

        boolean all = true;

        // 0) sanity: actor must be admin
        boolean sanity = AdminService.isAdmin(ACTOR_ADMIN);
        System.out.println(sanity ? "[ADMIN] actor is admin: PASS" : "[ADMIN] actor is admin: FAIL");
        all &= sanity;

        // 1) promote target to MANAGER
        boolean p1 = AdminService.setUserRole(ACTOR_ADMIN, TARGET_USER, AdminService.ROLE_MANAGER);
        System.out.println(p1 ? "[ADMIN] promote to MANAGER: PASS" : "[ADMIN] promote to MANAGER: FAIL");
        all &= p1;

        // 2) assign employee to manager (cap enforced inside)
        boolean a1 = AdminService.assignEmployeeToManager(ACTOR_ADMIN, MANAGER_ID, EMPLOYEE_ID);
        System.out.println(a1 ? "[ADMIN] assign employee->manager: PASS" : "[ADMIN] assign employee->manager: FAIL");
        all &= a1;

        // 3) show current count
        int count = AdminService.countDirectReports(MANAGER_ID);
        System.out.println((count >= 0) ? "[ADMIN] direct reports: " + count : "[ADMIN] count failed");
        all &= (count >= 0);

        // 4) unassign
        boolean u1 = AdminService.unassignEmployeeFromManager(ACTOR_ADMIN, MANAGER_ID, EMPLOYEE_ID);
        System.out.println(u1 ? "[ADMIN] unassign employee->manager: PASS" : "[ADMIN] unassign employee->manager: FAIL");
        all &= u1;

        System.out.println("\n==============================");
        System.out.println(all ? "ADMIN TESTS: PASS ✅" : "ADMIN TESTS: SOME FAIL ❌");
        System.out.println("==============================");
    }
}

