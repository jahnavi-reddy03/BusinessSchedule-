import java.util.Scanner;
@SuppressWarnings("resource")

public class MainMenu {
    public static void main(String[] var0) throws Exception {
        boolean completed = false;
        String[] loginInfo = getLogin();
        String username = loginInfo[0];
        String password = loginInfo[1];
        

        while (!completed) {
            

            System.out.println("Would you like to add or remove a schedule?");
            Scanner scan = new Scanner(System.in);
            String response = scan.next();

            switch (response.toLowerCase()) {
                default:
                    System.out.println("Invaid response.");
            }
        }
    }

    public static String[] getLogin()
    {
        //TODO: Implement actual login function from login.java
        return new String[] {"johnsmith", "password"};
    }
}
