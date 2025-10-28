import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;
@SuppressWarnings("resource")

public class MainMenu {
    public static void main(String[] var0) throws Exception {
        Scanner scan = new Scanner(System.in);
        String response;

        boolean pastRegistering = false;

        //Ask the user if they are registered first
        while (!pastRegistering) {
            System.out.println("Are you an existing user? Yes or no?");
            response = scan.nextLine();
            switch (response.toLowerCase()) {
                case "yes": case "y":
                login.main(null);
                pastRegistering = true;
                break;
                case "no": case "n":
                login.main(null);
                pastRegistering = true;
                break;
            }
        }
        
        //Prompt for user login
        String[] loginInfo = getLogin();

        if (loginInfo == null)
            return;

        String username = loginInfo[0];
        String password = loginInfo[1];
        int userID = Integer.parseInt(loginInfo[2]);
        
        boolean completed = false;

        //Main menu loop
        while (!completed) {
            System.out.println("What would you like to check today? Options:");
            System.out.println("schedules");
            System.out.println("events");
            System.out.println("account");
            System.out.println("quit");
            response = scan.nextLine();

            int result = checkCommand(response, username, password, userID);

            if (result == 0)
                completed = true;
        }
    }

    /**
     * Obtains the username, password, and userID from a prompt input
     * 
     * @return a String[] array, with username, password, and userID. Will be null if no user obtained.
     */
    public static String[] getLogin() {
        int userID = login.loggingIn();

        if (userID <= 0)
            return null;

        try {
            Connection con = ConnectionUtility.getConnection();
            String query = "SELECT username, pword FROM login WHERE user_id=?;";
            PreparedStatement stmt = con.prepareStatement(query);
            stmt.setInt(1,userID);
            ResultSet rs = stmt.executeQuery();

            if (!rs.next())
            {
                System.out.println("Could not find user.");
                return null;
            }
                
            //String array is formatted as: {username, password, userID}
            return new String[] {rs.getString(1), rs.getString(2), String.valueOf(userID)};
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            return null;
        }
        
    }

    /**
     * Checks if the inputted command corresponds to a usable command, then execute the command
     * 
     * @param command The user's input
     * @param username
     * @param password
     * @param userID
     * @return numerical value representing the chosen command
     */
    public static int checkCommand(String command, String username, String password, int userID) {
        String reponse = command.toLowerCase().replaceAll("[^a-zA-Z0-9 ]", "");
        switch (reponse) {
            case "schedules": case "schedule":
            Schedules.main(new String[] {username, password});
            return 1;

            case "events": case "event":
            promptEventEdit(userID);
            return 2;

            case "account":
            promptAccountEdit(userID);
            return 3;

            case "quit": case "exit":
            return 0;
        }

        return -1;
    }

    /**
     * Controls the user prompts for editting account settings
     * 
     * @param userID
     */
    public static void promptAccountEdit(int userID) {
        boolean completed = false;

        while (!completed) {
            System.out.println("Would you like to do with your account?");
            System.out.println("Change Username");
            System.out.println("Change Password");
            System.out.println("Press enter with no input to go back.");
            Scanner scan = new Scanner(System.in);

            //Regex to convert text to only alpha-numeric including spaces
            String response = scan.nextLine().toLowerCase().replaceAll("[^a-zA-Z0-9] ", "");

            switch (response) {
                case "change username":
                case "edit username":
                case "modify username":
                    AccountEdit.newUsername(userID);
                    completed = true;
                    break;
                case "change password":
                case "edit password":
                case "modify password":
                    AccountEdit.newPassword(userID);
                    completed = true;
                    break;
                case "":
                    completed = true;
                    break;
                default:
                    System.out.println("Invalid response " + response + ". Please enter 'change username', 'edit username', or nothing.");
            }
        }
    }

    /**
     * Controls the user prompts for editting events
     * 
     * @param userID
     */
    public static void promptEventEdit(int userID) {
        boolean completed = false;

        while (!completed) {
            System.out.println("Would you like to do with your events?");
            System.out.println("create");
            System.out.println("edit");
            System.out.println("delete");
            System.out.println("list");
            System.out.println("Press enter with no input to go back.");
            Scanner scan = new Scanner(System.in);
            String response = scan.nextLine().toLowerCase().replaceAll("[^a-zA-Z0-9] ", "");

            switch (response) {
                case "create":
                case "edit":
                case "delete":
                case "list":
                case "":
                    completed = true;
                    break;
                default:
                    System.out.println("Invalid response " + response + ". Please enter 'create', 'edit', 'delete', 'list', or nothing.");
            }
        }
    }
}
