import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class TestCases {

    // Database connection details
    private static final String DB_URL = "jdbc:mysql://45.45.237.140:3306/csc678";
    private static final String DB_USER = "csc678team";
    private static final String DB_PASSWORD = "csc678";

    public static void main(String[] args) {
        System.out.println("=== Database Test Cases Execution ===\n");

        // Execute both test cases
        testDbTableManager();
        System.out.println();
        testDbJavaConnection();
    }

    /**
     * Test Case ID: DB-TABLE-MANAGER
     * Test Case: Check if the table for manager and employee relations exists in
     * the MySQL server
     * Preconditions: User has successfully logged into the server and schema via
     * MySQL Workbench and can send SQL commands.
     * Input Values: "DESCRIBE manager_list;"
     * Execution Steps: Query the command supplied in the input values.
     * Output Values: N/A
     * Post Conditions: Output shows the column names "id_manager" and
     * "id_employee".
     */
    public static void testDbTableManager() {
        System.out.println("TEST CASE: DB-TABLE-MANAGER");
        System.out.println("Description: Check if the table for manager and employee relations exists");
        System.out.println("Input: DESCRIBE manager_list;");
        System.out.println("Expected: Column names 'id_manager' and 'id_employee' should be present");
        System.out.println("---");

        try {
            // Load MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Establish connection
            Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);

            if (con != null) {
                // Execute DESCRIBE command
                String describeQuery = "DESCRIBE manager_list";
                Statement statement = con.createStatement();
                ResultSet resultSet = statement.executeQuery(describeQuery);

                System.out.println("Table Structure for manager_list:");
                System.out.println("Field\t\tType\t\tNull\tKey\tDefault\tExtra");
                System.out.println("-----\t\t----\t\t----\t---\t-------\t-----");

                boolean hasIdManager = false;
                boolean hasIdEmployee = false;

                while (resultSet.next()) {
                    String field = resultSet.getString("Field");
                    String type = resultSet.getString("Type");
                    String nullValue = resultSet.getString("Null");
                    String key = resultSet.getString("Key");
                    String defaultValue = resultSet.getString("Default");
                    String extra = resultSet.getString("Extra");

                    System.out.println(field + "\t\t" + type + "\t" + nullValue + "\t" +
                            key + "\t" + defaultValue + "\t" + extra);

                    // Check for required columns
                    if ("id_manager".equals(field)) {
                        hasIdManager = true;
                    }
                    if ("id_employee".equals(field)) {
                        hasIdEmployee = true;
                    }
                }

                // Test result evaluation
                System.out.println("\nTEST RESULT:");
                if (hasIdManager && hasIdEmployee) {
                    System.out.println("✓ PASS: Both required columns 'id_manager' and 'id_employee' are present");
                } else {
                    System.out.println("✗ FAIL: Missing required columns");
                    if (!hasIdManager)
                        System.out.println("  - Missing: id_manager");
                    if (!hasIdEmployee)
                        System.out.println("  - Missing: id_employee");
                }

                con.close();
            } else {
                System.out.println("✗ FAIL: Could not establish database connection");
            }

        } catch (Exception e) {
            System.out.println("✗ FAIL: Exception occurred - " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Test Case ID: DB-JAVA-CONNECTION
     * Test Case: Verify if the MySQL database can be contacted via Java code.
     * Preconditions: The database has a user with the username "ExampleUser" with
     * the first name "John" and password "Password".
     * Input Values: Username "ExampleUser"
     * Execution Steps: User uses the supplied username and password to log into the
     * system.
     * Output Values: N/A
     * Post Conditions: Program prints the message "Welcome, John."
     */
    public static void testDbJavaConnection() {
        System.out.println("TEST CASE: DB-JAVA-CONNECTION");
        System.out.println("Description: Verify if the MySQL database can be contacted via Java code");
        System.out.println("Input: Username 'ExampleUser'");
        System.out.println("Expected: Program prints 'Welcome, John.'");
        System.out.println("---");

        String inputUsername = "ExampleUser";
        String inputPassword = "Password";

        try {
            // Load MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Establish connection
            Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);

            if (con != null) {
                System.out.println("Database connection established successfully");

                // Query to authenticate user and get first name
                String loginQuery = "SELECT u.first_name " +
                        "FROM users u " +
                        "JOIN login l ON u.user_id = l.login_id " +
                        "WHERE l.username = '" + inputUsername + "' " +
                        "AND l.pword = '" + inputPassword + "'";

                Statement statement = con.createStatement();
                ResultSet resultSet = statement.executeQuery(loginQuery);

                if (resultSet.next()) {
                    String firstName = resultSet.getString("first_name");

                    // Expected output
                    System.out.println("Welcome, " + firstName + ".");

                    // Test result evaluation
                    System.out.println("\nTEST RESULT:");
                    if ("John".equals(firstName)) {
                        System.out.println("✓ PASS: Successfully authenticated user and displayed welcome message");
                    } else {
                        System.out.println(
                                "✗ FAIL: User authenticated but first name is '" + firstName + "', expected 'John'");
                    }
                } else {
                    System.out.println("✗ FAIL: User authentication failed - invalid username or password");
                }

                con.close();
            } else {
                System.out.println("✗ FAIL: Could not establish database connection");
            }

        } catch (Exception e) {
            System.out.println("✗ FAIL: Exception occurred - " + e.getMessage());
            e.printStackTrace();
        }
    }
}