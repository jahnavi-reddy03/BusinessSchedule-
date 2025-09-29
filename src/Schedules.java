import java.sql.Connection;
import java.sql.PreparedStatement;

public class Schedules {
    public static void addSchedule(String username, String password, String scheduleName) throws Exception {
        Connection con = ConnectionUtility.getConnection();

        int userID = ConnectionUtility.getUserID(con, username, password);
        if (userID == -1) {
            throw new Exception("Invalid username or password");
        }

        PreparedStatement stmt = con.prepareStatement("INSERT INTO calendar_info (user_id, cal_name) VALUES (?, ?);");
        stmt.setInt(1, userID);
        stmt.setString(2, scheduleName);
        stmt.executeUpdate();
    }

    public static void removeSchedule(String username, String password, String scheduleName) throws Exception {
        Connection con = ConnectionUtility.getConnection();

        int userID = ConnectionUtility.getUserID(con, username, password);
        if (userID == -1) {
            throw new Exception("Invalid username or password");
        }

        PreparedStatement stmt = con.prepareStatement("SELECT deleteCalendar(?, ?);");
        stmt.setInt(1, userID);
        stmt.setString(2, scheduleName);
        stmt.executeUpdate();
    }
}
