import java.util.Scanner;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.lang.Character;


public class AccountEdit {
    // Database connection
    private static final Connection con = ConnectionUtility.getConnection();       //connection object to access the database that holds the data some functions need

    //Scanner setup
    private static final Scanner scan = new Scanner(System.in);                    //scanner object to recieve dynamic inputs from user

    //returning flags
    private static final short SUCCESS = 0;          //everything worked out flag
    private static final short ACCESS_FAIL = -10;    //database connectivity failed flag
    private static final short STOP = -11;           //keyword user types when wishing to stop trying to make a new account and login

    //the reason why these are returned is to account for if a log of activity is ever created
    private static final short INVALID_ROLE_VALUE_LOWER = -13;                                 //administrator chose a role value below 0
    private static final short INVALID_ROLE_VALUE_UPPER = -14;                                 //administrator chose a role above the maximum value representing a role (3)
    private static final short ACCESS_DENIED_TO_YOUR_ROLE = -15;                               //user using the tool is not allowed to
    private static final short ATTEMPTED_SELF_PRIVILEGE_ELEVATION = -16;                       //administrator tried to alter their own account role
    private static final short ROLE_CHANGE_ATTEMPT_ON_ANOTHER_ADMINISTRATOR_ACCOUNT = -17;     //administrator tried to alter an account role of an account that is an administrator
    private static final short ATTEMPT_TO_MAKE_ANOTHER_ACCOUNT_ADMINISTRATOR = -18;            //administrator tried to promote an account to the role of administrator
    private static final short ACCOUNT_DOSE_NOT_EXIST_CURRENTLY = -19;                         //the account being looked for was not found in the database

    /*
     * paths (non-returning flags):
     * USERNAME_IS_NOT_PASSWORD_FAIL              the inputted username and password are exactly the same
     * 
     * USERNAME_MIN_CHARACTER_LIMIT_FAIL          the inputted username is below the minimum character requirement for a valid username
     * 
     * USERNAME_MAX_CHARACTER_LIMIT_FAIL          the inputted username is above the maximum character requirement for a valid username
     * 
     * UNIQUENESS_CHECK_FAIL                      the inputted username is the same as a currently used username
     * 
     * PASSWORD_MIN_CHARACTER_LIMIT_FAIL          the inputted password is below the minimum character requirement for a valid password
     * 
     * PASSWORD_MAX_CHARACTER_LIMIT_FAIL          the inputted password is above the maximum character requirement for a valid password
     * 
     * FIRST_NAME_MIN_CHARACTER_LIMIT_FAIL        the inputted first name is below the minimum character requirement for a valid first name
     * 
     * FIRST_NAME_MAX_CHARACTER_LIMIT_FAIL        the inputted first name is above the maximum character requirement for a valid first name
     * 
     * LAST_NAME_MIN_CHARACTER_LIMIT_FAIL         the inputted last name is below the minimum character requirement for a valid last name
     * 
     * LAST_NAME_MAX_CHARACTER_LIMIT_FAIL         the inputted last name is above the maximum character requirement for a valid last name
     * 
     * ONLY_LETTER_CHARACTERS_FAIL                the inputted first name or last name is made up of at least one character that is not a letter
     * 
     * NEW_TIME_ZONE_VALUE_OUT_OF_LOWER_BOUNDS    the inputted time zone is below the minimum value of -12 that is required for a valid time zone
     * 
     * NEW_TIME_ZONE_VALUE_OUT_OF_UPPER_BOUNDS    the inputted time zone is above the maximum value of 14 that is required for a valid time zone
     */


    /*
    * newUsername change username of the account with the id value based on id param
    * @Param id, integer that represents the account whose username is to be updated
    * @Return short that represents an outcome:
    *         SUCCESS (0): new username was accepted and update has occurred
    *         STOP (-10): user has decided to cancel the updating of their username
    *         ACCESS_FAIL (-11): failure to connect to database or failure to find password for account with id given
    */
    public static short newUsername(int id)
    {
        String uname = "";

        //will keep looping until: 
        //    valid username is chosen 
        //    or failure to connect to database
        //    or failure to find password of account with id equal to id parameter
        //    or STOP command inputted
        do{
            System.out.print("\nPlease put your new username here: ");
            uname = scan.next();
            if(uname.equals("STOP") == false)
            {
                if(uname.length() < 5)
                {
                    //USERNAME_MIN_CHARACTER_LIMIT_FAIL
                    System.out.println("\nERROR: your username needs to be atleast 5 characters long\n");
                    System.out.println("\nIf you want to stop attempting to change your username, type STOP\n");
                }
                else
                {
                    if(uname.length() > 10)
                    {
                        //USERNAME_MAX_CHARACTER_LIMIT_FAIL
                        System.out.println("\nERROR: your username needs to be at most 10 characters long\n");
                        System.out.println("\nIf you want to stop attempting to change your username, type STOP\n");
                    }
                    else
                    {
                        try
                        {
                            String yourPword = "SELECT pword FROM login WHERE user_id = (?);";
                            PreparedStatement statement = con.prepareStatement(yourPword);
                            statement.setInt(1,id);
                            ResultSet rs = statement.executeQuery();
                            rs.next();
                            if(uname.equals(rs.getString(1)))
                            {
                            //USERNAME_IS_PASSWORD_FAIL
                                System.out.println("\nERROR: your new username cannot be also be your current password\n");
                                System.out.println("\nIf you want to stop attempting to change your username, type STOP\n");

                            }
                            else
                            {
                    
                                try
                                {
                                    boolean ucf = false;
                                    String usernames = "SELECT uname FROM login;";
                                    statement = con.prepareStatement(usernames);
                                    rs = statement.executeQuery();
                                    while(rs.next())
                                    {
                                        //the reason why there is no difference between a username uniqueness failure and a password
                                        //uniqueness failure is to not accidentally reveal any passwords of other accounts
                                        if(rs.getString("username").equals(uname))
                                        {   //UNIQUENESS_CHECK_FAIL
                                            System.out.println("\nERROR: your username is too predicatable\n");
                                            ucf = true;
                                            break;
                                        }
                                    }
                                    if(ucf == false)
                                    {
                                        String updateUsername = "UPDATE login SET username = (?) WHERE user_id = (?);";
                                        statement = con.prepareStatement(updateUsername);
                                        statement.setString(1,uname);
                                        statement.setInt(2,id);
                                        statement.executeUpdate();
                                        return SUCCESS;
                                    }
                                }catch(Exception e){
                                    System.out.println("conectivity error" + e.getMessage());
                                    e.printStackTrace();
                                    return ACCESS_FAIL;
                                }
                            }
                        }catch(Exception e){
                            //found out how to differentiate errors at: https://stackoverflow.com/questions/27280928/how-to-check-which-exception-type-was-thrown-in-java
                            if(e instanceof NullPointerException)
                            {
                                System.out.println("unable to find password" + e.getMessage());
                            }
                            else
                            {
                                System.out.println("conectivity error" + e.getMessage());
                            }
                            e.printStackTrace();
                            return ACCESS_FAIL;
                        }
                    }
                }
            }
        }while(uname.equals("STOP") == false);
        return STOP;
    }


    /*
    * newPassword change username of the account with the id value based on id param
    * @Param id, integer that represents the account whose password is to be updated
    * @Return short that represents an outcome:
    *         SUCCESS (0): new passqord was accepted and update has occurred
    *         STOP (-10): user has decided to cancel the updating of their password
    *         ACCESS_FAIL (-11): failure to connect to database or failure to find username for account with id given
    */
    public static short newPassword(int id)
    {
        String pword = "";

        //will keep looping until: 
        //    valid password is chosen 
        //    or failure to connect to database
        //    or failure to find username of account with id equal to id parameter
        //    or STOP command inputted
        do{
            System.out.print("\nPlease put your new password here: ");
            pword = scan.next();
            if(pword.equals("STOP") == false)
            {
                if(pword.length() < 8)
                {
                    //PASSWORD_MIN_CHARACTER_LIMIT_FAIL
                    System.out.println("\nERROR: your password needs to be atleast 8 characters long\n");
                    System.out.println("\nIf you want to stop attempting to change your password, type STOP\n");
                }
                else
                {
                    if(pword.length() > 32)
                    {
                        //PASSWORD_MAX_CHARACTER_LIMIT_FAIL
                        System.out.println("\nERROR: your password needs to be at most 32 characters long\n");
                        System.out.println("\nIf you want to stop attempting to change your password, type STOP\n");
                    }
                    else
                    {
                    
                        try
                        {
                            String yourPassword = "SELECT pword FROM login WHERE user_id = (?);";
                            PreparedStatement statement = con.prepareStatement(yourPassword);
                            statement.setInt(1,id);
                            ResultSet rs = statement.executeQuery();
                            rs.next();
                            if(pword.equals(rs.getString(1)))
                            {
                                //USERNAME_IS_PASSWORD_FAIL
                                System.out.println("\nERROR: your new password cannot be also be your current username\n");
                                System.out.println("\nIf you want to stop attempting to change your password, type STOP\n");

                            }
                            else
                            {
                    
                                try
                                {
                                    String updatePassword = "UPDATE login SET pword = (?) WHERE user_id = (?);";
                                    statement = con.prepareStatement(updatePassword);
                                    statement.setString(1,pword);
                                    statement.setInt(2,id);
                                    statement.executeUpdate();
                                    return SUCCESS;

                                }catch(Exception e){
                                    System.out.println("conectivity error" + e.getMessage());
                                    e.printStackTrace();
                                    return ACCESS_FAIL;
                                }
                            }
                        }catch(Exception e){
                            //found out how to differentiate errors at: https://stackoverflow.com/questions/27280928/how-to-check-which-exception-type-was-thrown-in-java
                            if(e instanceof NullPointerException)
                            {
                                System.out.println("unable to find password" + e.getMessage());
                            }
                            else
                            {
                                System.out.println("conectivity error" + e.getMessage());
                            }
                            e.printStackTrace();
                            return ACCESS_FAIL;
                        }
                    }
                }
            }
        }while(pword.equals("STOP") == false);
        return STOP;
    }

    /*
     * newFirstName will change the first name of the account with the id value based on id param
     * @Param id, integer that represents the account whose password is to be updated
     * @Return short that represents an outcome:
     *         SUCCESS (0): new first name was accepted and update has occurred
     *         STOP (-10): user has decided to cancel the updating of their first name
     *         ACCESS_FAIL (-11): failure to connect to database
     */
    public static short newFirstName(int id)
    {
        String fn = "";
        do
        {
            System.out.print("\nPlease type new first name here: ");
            fn = scan.next();
            if(fn.length() < 10)
            {
                if(fn.length() > 1)
                {
                    if(isalpha(fn))
                    {
                        if(fn.equals("STOP") == false)
                        {
                           try
                            {
                                String updateFirstName = "UPDATE users SET first_name = (?) WHERE user_id = (?)";
                                PreparedStatement statement = con.prepareStatement(updateFirstName);
                                statement.setString(1,fn);
                                statement.setInt(2,id);
                                statement.executeUpdate();
                                return SUCCESS;
                            }catch(Exception e){
                                System.out.println("conectivity error" + e.getMessage());
                                e.printStackTrace();
                                return ACCESS_FAIL;
                            } 
                        }
                    }
                    else
                    {
                        //ONLY_LETTER_CHARACTERS_FAIL
                        System.out.println("\nERROR: First Name must be only letter characters\n");
                        System.out.println("\nIf you want to stop attempting to change your first name, type STOP\n");
                    }
                }
                else
                {
                    //FIRST_NAME_MIN_CHARACTER_LIMIT_FAIL
                     System.out.println("\nERROR: First Name must be at minimum 2 letters long\n");
                     System.out.println("\nIf you want to stop attempting to change your first name, type STOP\n");
                }
            }
            else
            {
                //FIRST_NAME_MAX_CHARACTER_LIMIT_FAIL
                System.out.println("\nERROR: First Name must be at most 10 characters\n");
                System.out.println("\nIf you want to stop attempting to change your first name, type STOP\n");
            }
        }while(fn.equals("STOP") == false);
        return STOP;
    }


    /*
     * newLastName will change the last name of the account with the id value based on id param
     * @Param id, integer that represents the account whose password is to be updated
     * @Return short that represents an outcome:
     *         SUCCESS (0): new last name was accepted and update has occurred
     *         STOP (-10): user has decided to cancel the updating of their last name
     *         ACCESS_FAIL (-11): failure to connect to database
     */
    public static short newLastName(int id)
    {
        String ln = "";
        do
        {
            System.out.print("\nPlease type new last name here: ");
            ln = scan.next();
            if(ln.length() < 10)
            {
                if(ln.length() > 1)
                {
                    if(isalpha(ln))
                    {
                        if(ln.equals("STOP") == false)
                        {
                           try
                            {
                                String updateFirstName = "UPDATE users SET first_name = (?) WHERE user_id = (?)";
                                PreparedStatement statement = con.prepareStatement(updateFirstName);
                                statement.setString(1,ln);
                                statement.setInt(2,id);
                                statement.executeUpdate();
                                return SUCCESS;
                            }catch(Exception e){
                                System.out.println("conectivity error" + e.getMessage());
                                e.printStackTrace();
                                return ACCESS_FAIL;
                            } 
                        }
                    }
                    else
                    {
                        //ONLY_LETTER_CHARACTERS_FAIL
                        System.out.println("\nERROR: Last Name must be only letter characters\n");
                        System.out.println("\nIf you want to stop attempting to change your last name, type STOP\n");
                    }
                }
                else
                {
                    //LAST_NAME_MIN_CHARACTER_LIMIT_FAIL
                     System.out.println("\nERROR: Last Name must be at minimum 2 letters long\n");
                     System.out.println("\nIf you want to stop attempting to change your last name, type STOP\n");
                }
            }
            else
            {
                //LAST_NAME_MAX_CHARACTER_LIMIT_FAIL
                System.out.println("\nERROR: Last Name must be at most 10 characters\n");
                System.out.println("\nIf you want to stop attempting to change your last name, type STOP\n");
            }
        }while(ln.equals("STOP") == false);
        return STOP;
    }

    /*
     * is alpha checks a string input if it is only made up of letter characters
     * @param word is a String that will be checked for any characters that are not letters
     * @return true if all characters are letters
     *         or false if a character in word is found to not be a letter
     *         or false if the string has a character size of 0
     */
    public static boolean isalpha(String word)
    {

        //loop checks every character in word
        //if any character is not a letter the loop ends and returns false
        //if all characters are confirmed to be letters, the loop ends and returns true
        if(word.length() == 0)
        {
            return false;
        }
        for(int x = 0; x < word.length(); x++){
            if(Character.isLetter(word.charAt(x)) == false)
            {
                return false;
            }
        }
        return true;
    }

    public static short newTimeZone(int id)
    {
        int new_time_zone = 0;
        do
        {
            System.out.print("\n***NOTE that the number can be negative or positive\nPlease put in your new timezone as a whole number relative to UTC where UTC is 0***\n" +
            "Please put in your new timezone as a whole number relative to UTC where UTC is 0 here: ");
            new_time_zone = scan.nextInt();
            try
            {
                if(new_time_zone >= -12)
                {
                    if(new_time_zone <= 14)
                    {
                        
                        try{
                            String updateTimeZone = "UPDATE users SET timezone = (?) WHERE user_id = (?)";
                            PreparedStatement statement = con.prepareStatement(updateTimeZone);
                            statement.setInt(1,new_time_zone);
                            statement.setInt(2,id);
                            statement.executeUpdate();
                            return SUCCESS;
                        }catch(Exception e){
                            System.out.println("conectivity error" + e.getMessage());
                            e.printStackTrace();
                            return ACCESS_FAIL;
                        }
                    }
                    else
                    {
                        //NEW_TIME_ZONE_VALUE_OUT_OF_UPPER_BOUNDS
                        System.out.println("\nERROR: Time zones only go as high as 14\n");
                        System.out.println("\nIf you wish to stop, input nothing (as in an empty input and not the word nothing) when asked for new time zone\n");
                    }
                }
                else
                {
                    //NEW_TIME_ZONE_VALUE_OUT_OF_LOWER_BOUNDS
                    System.out.println("\nERROR: Time zones only go as low as -12\n");
                    System.out.println("\nIf you wish to stop, input nothing (as in an empty input and not the word nothing) when asked for new time zone\n");
                }
            }catch(Exception e){
                return STOP;
            }
        }while(true);
    }


    public short Administrator_Role_Change_Tool(int id)
    {
        int your_role = getRole(id);
        if(your_role != 3)
        {
            if(your_role == ACCOUNT_DOSE_NOT_EXIST_CURRENTLY || your_role == ACCESS_FAIL)
            {
                System.out.println("\nERROR: the database dose not recognize your account existing\n");
                return ACCOUNT_DOSE_NOT_EXIST_CURRENTLY;
            }
            if(your_role == ACCESS_FAIL)
            {
                System.out.println("\nERROR: failure to connect to database\n");
                return ACCESS_FAIL;
            }
            System.out.println("\nERROR: your account role dose not include usage of this tool\n");
            return ACCESS_DENIED_TO_YOUR_ROLE;
        }
        else
        {
            System.out.print("\nPlease input the id of the account you wish to change the role of:");
            int other_account = scan.nextInt();
            if(other_account == id || other_account == ACCOUNT_DOSE_NOT_EXIST_CURRENTLY || other_account == ACCESS_FAIL)
            {
                if(other_account == ACCOUNT_DOSE_NOT_EXIST_CURRENTLY)
                {
                    System.out.println("\nERROR: the account you wish to change the role of dose not exist\n");
                    return ACCOUNT_DOSE_NOT_EXIST_CURRENTLY;
                }
                if(other_account == ACCESS_FAIL)
                {
                    System.out.println("\nERROR: failure to connect to database\n");
                    return ACCESS_FAIL;
                }
                System.out.println("\nERROR: your attempt at self privilege elevation is noted\n");
                return ATTEMPTED_SELF_PRIVILEGE_ELEVATION;
            }
            else
            {
                int current_other_account_role = getRole(other_account);
                if(current_other_account_role == 3)
                {
                    System.out.println("\nERROR: you cannot promote or demote a fellow administrator account\n");
                    return ROLE_CHANGE_ATTEMPT_ON_ANOTHER_ADMINISTRATOR_ACCOUNT;
                }
                else
                {
                    System.out.print("\nPlease put in new role for the account you chose:");
                    int new_role = scan.nextInt();
                    if(new_role < 0)
                    {
                        System.out.println("\nERROR: your choice in new role value is below 0\n");
                        return INVALID_ROLE_VALUE_LOWER;
                    }
                    else
                    {
                        if(new_role > 3)
                        {
                            System.out.println("\nERROR: your choice in new role value is above the max value as of now (3)\n");
                            return INVALID_ROLE_VALUE_UPPER;
                        }
                        else
                        {
                            if(new_role == 3)
                            {
                                System.out.println("\nERROR: you cannot elevate anyone to administrator role\n");
                                return ATTEMPT_TO_MAKE_ANOTHER_ACCOUNT_ADMINISTRATOR;
                            }
                            else
                            {
                                try
                                {
                                    String updateRole = "UPDATE users SET user_role = (?) WHERE user_id = (?)";
                                    PreparedStatement statement = con.prepareStatement(updateRole);
                                    statement.setInt(1,new_role);
                                    statement.setInt(2,other_account);
                                    statement.executeUpdate();
                                    return SUCCESS;
                                }catch(Exception e){
                                    System.out.println("conectivity error" + e.getMessage());
                                    e.printStackTrace();
                                    return ACCESS_FAIL;
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public int getRole(int id)
    {
        try
        {
            String role_check = "SELECT user_role FROM users WHERE user_id = (?)";
            PreparedStatement statement = con.prepareStatement(role_check);
            statement.setInt(1,id);
            ResultSet rs = statement.executeQuery();
            int role = 0;
            if (rs.next()) {
                role = rs.getInt(1);
                return role;
            }
        }catch(Exception e){
            return ACCESS_FAIL;
        }
        return ACCOUNT_DOSE_NOT_EXIST_CURRENTLY;
    }
}
