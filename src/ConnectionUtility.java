
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionUtility {
    // Database connection details
    private static final String DB_URL = "jdbc:mysql://45.45.237.140:3306/csc678";
    private static final String DB_USER = "csc678team";
    private static final String DB_PASSWORD = "csc678";
	
	public static Connection getConnection() {
        Connection connection = null;
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
			connection = DriverManager.getConnection(DB_URL,DB_USER,DB_PASSWORD);
		}
		catch(ClassNotFoundException e) {
			e.printStackTrace();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
		return connection;
	}
}

