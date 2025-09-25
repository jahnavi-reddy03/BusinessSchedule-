import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;


public class App {
    /*
     * main:
     * @param args Unused.
     * @throws Exception if any error occurs.
     */
    public static void main(String[] args) throws Exception {
        // establish connection with the database
        Connection con = ConnectionUtility.getConnection();
        System.out.println("Connection Established: " + (con != null));
        
        if (con != null) {
            // SQL query to retrieve data from the 'book' table
            String selectQuery = "SELECT event_id FROM event_list";
            Statement statement = con.createStatement();

            // execute the query and get the result set
            ResultSet resultSet = statement.executeQuery(selectQuery);
            System.out.println("The Available Data\n");

            // iterate through the result set and print the data
            while (resultSet.next()) {
                int id = resultSet.getInt("event_id");

                // print the retrieved data
                System.out.println("ID: " + id);
            }
        }
        else {
            System.out.println("Not Connected...");
        }
    }
}
