import java.util.Scanner;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.lang.Character;
import java.io.*;

public class AccountEdit {
    // Database connection details
    private static final Connection con = ConnectionUtility.getConnection();
    private static final Scanner scan = new Scanner(System.in);
    private static final short SUCCESS = 0;                            //everything worked out flag
    private static final short ACCESS_FAIL = -10;                      //database connectivity failed flag
    private static final short STOP = -11;                             //keyword user types when wishing to stop trying to make a new account and login
    private static final short USERNAME_IS_NOT_PASSWORD_FAIL = -1;     //the inputted username and password are exactly the same
    private static final short USERNAME_MIN_CHARACTER_LIMIT_FAIL = -2; //the inputted username is below the minimum character requirement for a valid username
    private static final short USERNAME_MAX_CHARACTER_LIMIT_FAIL = -3; //the inputted username is above the maximum character requirement for a valid username
    private static final short PASSWORD_MIN_CHARACTER_LIMIT_FAIL = -4; //the inputted password is below the minimum character requirement for a valid password
    private static final short PASSWORD_MAX_CHARACTER_LIMIT_FAIL = -5; //the inputted password is above the maximum character requirement for a valid password
    private static final short UNIQUENESS_CHECK_FAIL = -6;             //the inputted username o
    private static final short NAME_MIN_CHARACTER_LIMIT_FAIL = -7;
    private static final short NAME_MAX_CHARACTER_LIMIT_FAIL = -8;
    private static final short NEW_TIME_ZONE_VALUE_OUT_OF_LOWER_BOUNDS = -9;
    private static final short NEW_TIME_ZONE_VALUE_OUT_OF_UPPER_BOUNDS = -12;
    private static final short INVALID_ROLE_VALUE_LOWER = -13;
    private static final short INVALID_ROLE_VALUE_UPPER = -14;
    private static final short ACCESS_DENIED_TO_YOUR_ROLE = -15;
    private static final short ATTEMPTED_SELF_PRIVILEGE_ELEVATION = -16;
    private static final short ROLE_CHANGE_ATTEMPT_ON_ANOTHER_ADMINISTRATOR_ACCOUNT = -17;
    private static final short ATTEMPT_TO_MAKE_ANOTHER_ACCOUNT_ADMINISTRATOR = -18;
    private static final short ACCOUNT_DOSE_NOT_EXIST_CURRENTLY = -19;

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
        System.out.print("Please put your new username here: ");
        uname = scan.next();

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
                            String usernames = "SELECT uname FROM login;";
                            statement = con.prepareStatement(usernames);
                            rs = statement.executeQuery();
                            while(rs.next())
                            {
                                //the reason why there is no difference between a username uniqueness failure and a password
                                //uniqueness failure is to not accidentally reveal any passwords of other accounts
                                if(rs.getString("username").equals(uname))
                                {
                                    System.out.println("\nERROR: your username is too predicatable\n");
                                    return UNIQUENESS_CHECK_FAIL;
                                }
                            }
                            String updateUsername = "UPDATE login SET username = (?) WHERE user_id = (?);";
                            statement = con.prepareStatement(updateUsername);
                            statement.setString(1,uname);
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
        System.out.print("Please put your new password here: ");
        pword = scan.next();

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
                    if(e instanceof NullPointerException)
                    {
                        System.out.println("unable to find username" + e.getMessage());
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
        }while(pword.equals("STOP") == false);
        return STOP;
    }
}
