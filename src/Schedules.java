import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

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
        ResultSet rs = stmt.executeQuery();

        if (!rs.next() || rs.getInt(1) == 0)
            throw new Exception("Schedule not found or could not be deleted");
    }
}
