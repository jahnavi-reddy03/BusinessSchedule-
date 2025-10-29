import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;
@SuppressWarnings("resource")

/**
 * Handles events relating to calendar/schedule creation, editing, viewing, and deletion.
 */
public class Schedules {

    public static void main(String[] args) {
        boolean completed = false;

        //We will loop until one of the respective commands are used
        while (!completed) {
            String username = args[0];
            String password = args[1];

            System.out.println("Would you like to [add], [remove], [publish], [hide], or [list] schedules?");
            System.out.println("Press enter with no input to go back.");
            Scanner scan = new Scanner(System.in);
            String response = scan.nextLine();

            //Regex to convert text to only alpha-numeric including spaces
            switch (response.toLowerCase().replaceAll("[^a-zA-Z0-9 ]", "")) {
                case "add":
                    promptAddSchedule(username, password);
                    completed = true;
                    break;
                case "remove":
                    promptRemoveSchedule(username, password);
                    completed = true;
                    break;
                case "publish":
                    promptSetScheduleVisible(username, password, true);
                    completed = true;
                    break;
                case "hide":
                    promptSetScheduleVisible(username, password, false);
                    completed = true;
                    break;
                case "list":
                    try {
                        listSchedules(username, password);
                    }
                    catch (Exception e) {
                        System.out.println("Error in list print: " + e.getMessage());
                    }
                    
                    completed = true;
                    break;
                case "":
                    completed = true;
                    break;
                default:
                    System.out.println("Invalid response. Please enter 'add', 'remove', or nothing.");
            }
        }
    }
    /**
     * Prompts the user to input a schedule name and attempts to add it for the specified user.
     * 
     * @param username The username of the user.
     * @param password The password of the user.
     */
    public static void promptAddSchedule(String username, String password) {

        boolean completed = false;

        // Loop until a schedule is successfully added or the user decides to exit.
        while (!completed) {
            try {
            Scanner scan = new Scanner(System.in);
            System.out.println("Input the name of the new schedule.");
            System.out.println("Your schedules must have a unique alpha-numeric name less than 45 characters.");
            System.out.println("Input nothing to return to previous menu.");
            String scheduleName = scan.nextLine();

            if (scheduleName.isBlank())
                break;

            if (scheduleName.isBlank()) break;

            if (!validScheduleName(scheduleName)) continue;

            addSchedule(username, password, scheduleName);

            } catch (Exception e) {
                if (e.getClass().getSimpleName().equals("SQLIntegrityConstraintViolationException")) {
                    System.out.println("Error: A schedule with that name already exists.");
                    continue;
                } 
                else {
                    System.out.println("Error: " + e.getMessage());
                    continue;
                }
            }
            
            completed = true;
            System.out.println("Sucessfully added schedule.");
        }
    }

    /**
     * Prompts the user to input a schedule name and attempts to remove it for the specified user.
     * 
     * @param username The username of the user.
     * @param password The password of the user.
     */
    public static void promptRemoveSchedule(String username, String password) {

        boolean completed = false;

        // Loop until a schedule is successfully added or the user decides to exit.
        while (!completed) {
            try {
            Scanner scan = new Scanner(System.in);
            System.out.println("Input the name of the schedule to remove. ");
            System.out.println("This will also delete all associated events. ");
            String scheduleName = scan.nextLine();

            if (scheduleName.isBlank()) break;

            if (!validScheduleName(scheduleName)) continue;

            removeSchedule(username, password, scheduleName);

            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                continue;
            }

            completed = true;
            System.out.println("Sucessfully deleted schedule. ");

        }
    }

    /**
     * Checks to see if the inputted string is valid to be used as a schedule name.
     * 
     * @param scheduleName The schedule name to verify
     * @return If the string is a valid schedule name or not
     */
    public static boolean validScheduleName(String scheduleName) {
        if (scheduleName.length() > 45) {
            System.out.println("Error: Schedule name must be 45 characters or less.");
            return false;
        }

        //Regex to check text is only alpha-numeric
        if (!scheduleName.matches("^[a-zA-Z0-9]*$")) {
            System.out.println("Error: Can only use alpha-numeric characters.");
            return false;
        }

        return true;
    }

    /**
     * Prompts the user to input a schedule name and make it public or private depending on initial decision.
     * 
     * @param username The username of the user.
     * @param password The password of the user.
     * @param visible  If we want to make the schedule public or not.
     */
    public static void promptSetScheduleVisible(String username, String password, boolean visible) {

        boolean completed = false;

        // Loop until a schedule is successfully added or the user decides to exit.
        while (!completed) {
            try {
            Scanner scan = new Scanner(System.in);
            System.out.println("Input the name of the schedule to make " + (visible ? "public" : "private") + ".");
            System.out.println("Input nothing to return to previous menu.");
            String scheduleName = scan.nextLine();

            if (scheduleName.isBlank())
                break;

            if (scheduleName.isBlank()) break;

            if (!validScheduleName(scheduleName)) continue;

            scheduleSetVisible(username, password, scheduleName, visible);

            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                continue;
            }
            
            completed = true;
            System.out.println("Sucessfully modified schedule.");
        }
    }

    /**
     * Prints all schedules which is accessable by the user.
     * 
     * @param username The username of the user.
     * @param password The password of the user.
     */
    public static int listSchedules(String username, String password) throws Exception {
        Connection con = ConnectionUtility.getConnection();

        //User ID of -1 indicate no user found.
        int userID = ConnectionUtility.getUserID(con, username, password);
        if (userID == -1) {
            throw new Exception("Invalid username or password");
        }

        //Runs a function to find the name of each visible schedule plus the owner's first name, last name, and user name
        //SQL function is contained in sql/funcions.sql
        String query = "SELECT login.username, users.first_name, users.last_name, calendar_info.cal_name "
                     + "FROM calendar_info INNER JOIN users ON users.user_id = calendar_info.user_id "
                     + "INNER JOIN login ON login.user_id = calendar_info.user_id "
                     + "WHERE calendar_info.public_access = 1 "
                     + "OR calendar_info.user_id = ? "
                     + "OR calendar_info.user_id IN (SELECT id_manager FROM manager_list WHERE id_employee = ?);";
        PreparedStatement stmt = con.prepareStatement(query);
        stmt.setInt(1, userID);
        stmt.setInt(2, userID);
        ResultSet rs = stmt.executeQuery();

        if (!rs.next()) {
            System.out.println("Could not find any schedules under your account or visible to you.");
            return 0;
        }

        int rowCount = 0;

        do {
            System.out.println("Username: " + rs.getString(1) + "\t\tFirst Name: " + rs.getString(2) + "\t\tLast Name: " + rs.getString(3) + "\t\tSchedule: " + rs.getString(4) + " ");
            rowCount++;
        } while (rs.next());

        return rowCount;
    }

    /**
     * Adds a new schedule for the specified user.
     * 
     * @param username     The username of the user.
     * @param password     The password of the user.
     * @param scheduleName The name of the new schedule.
     * @throws Exception If the user credentials are invalid or if a database error occurs.
     */
    public static void addSchedule(String username, String password, String scheduleName) throws Exception {
        Connection con = ConnectionUtility.getConnection();

        //User ID of -1 indicate no user found.
        int userID = ConnectionUtility.getUserID(con, username, password);
        if (userID == -1) {
            throw new Exception("Invalid username or password");
        }

        //Create a new entry in calendar_info with the user's id and the schedule's name.
        //The calender id is auto-incremented and thus excluded.
        PreparedStatement stmt = con.prepareStatement("INSERT INTO calendar_info (user_id, cal_name) VALUES (?, ?);");
        stmt.setInt(1, userID);
        stmt.setString(2, scheduleName);
        stmt.executeUpdate();
    }

    /**
     * Removes a schedule for the specified user.
     * 
     * @param username     The username of the user.
     * @param password     The password of the user.
     * @param scheduleName The name of the schedule to be removed.
     * @throws Exception If the user credentials are invalid, the schedule does not exist, or if a database error occurs.
     */
    public static void removeSchedule(String username, String password, String scheduleName) throws Exception {
        Connection con = ConnectionUtility.getConnection();

        //User ID of -1 indicate no user found.
        int userID = ConnectionUtility.getUserID(con, username, password);
        if (userID == -1) {
            throw new Exception("Invalid username or password");
        }

        //Runs a function with a series of updates to delete the schedule and all associated events.
        //SQL function is contained in sql/funcions.sql
        PreparedStatement stmt = con.prepareStatement("SELECT deleteCalendar(?, ?);");
        stmt.setInt(1, userID);
        stmt.setString(2, scheduleName);
        ResultSet rs = stmt.executeQuery();

        //If we do not get any row in return, or that row contains 0 (no output), then throw an exception.
        if (!rs.next() || rs.getInt(1) == 0)
            throw new Exception("Schedule not found");
    }

    public static void scheduleSetVisible(String username, String password, String scheduleName, boolean visible) throws Exception {
        Connection con = ConnectionUtility.getConnection();
        int visibleValue = visible ? 1 : 0;

        //User ID of -1 indicate no user found.
        int userID = ConnectionUtility.getUserID(con, username, password);
        if (userID == -1) {
            throw new Exception("Invalid username or password");
        }

        //Check if the calendar is already public
        PreparedStatement stmt = con.prepareStatement("SELECT * FROM calendar_info WHERE public_access = ? AND user_id = ? AND cal_name = ?;");
        stmt.setInt(1, visibleValue);
        stmt.setInt(2, userID);
        stmt.setString(3, scheduleName);
        ResultSet rs = stmt.executeQuery();
        if (rs.next())
        {
            if (visible)
                throw new Exception("Schedule " + scheduleName + " is already public");
            else
                throw new Exception("Schedule " + scheduleName + " is already hidden");
        }
            

        //Get the row that matches the user's id and selected schedule name, and set the public access value to 1.
        PreparedStatement stmt1 = con.prepareStatement("UPDATE calendar_info SET public_access = ? WHERE user_id = ? AND cal_name = ?;");
        stmt1.setInt(1, visibleValue);
        stmt1.setInt(2, userID);
        stmt1.setString(3, scheduleName);
        int result = stmt1.executeUpdate();

        //If we have a result set value
        if (result == 0)
            throw new Exception("Schedule " + scheduleName + " not found");
    }
}
