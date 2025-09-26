import java.sql.Connection;
import java.sql.PreparedStatement;

public class Schedules {
    public static void addSchedule(int userID, String scheduleName) throws Exception {
        Connection con = ConnectionUtility.getConnection();

        PreparedStatement stmt = con.prepareStatement("INSERT INTO calendars (user_id, name) VALUES (?, ?)");
        stmt.setInt(1, userID);
        stmt.setString(2, scheduleName);
        stmt.executeUpdate();
    }
}
