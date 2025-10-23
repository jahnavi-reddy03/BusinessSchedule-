import java.util.Scanner;
@SuppressWarnings("resource")

public class MainMenu {
    public static void main(String[] var0) throws Exception {
        boolean completed = false;
        String[] loginInfo = getLogin();
        String username = loginInfo[0];
        String password = loginInfo[1];
        

        while (!completed) {
            System.out.println("What would you like to check today? Options:");
            System.out.println("schedules");
            System.out.println("events");
            System.out.println("Quit");
            Scanner scan = new Scanner(System.in);
            String response = scan.next();

            int result = checkCommand(response, username, password);

            if (result == 0)
                completed = true;
        }
    }

    public static String[] getLogin()
    {
        //TODO: Implement actual login function from login.java
        return new String[] {"johnsmith", "password"};
    }

    public static int checkCommand(String command, String username, String password) {
        switch (command.toLowerCase()) {
            case "schedules": case "schedule":
            Schedules.main(getLogin());
            return 1;

            case "events": case "event":

            return 2;

            case "quit": case "exit":
            return 0;
        }

        return -1;
    }
}
