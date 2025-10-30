
/**
 * code to add to project regarding creating a new login without dealing with DB stuff.
 *
 * @Made by Zachary Lang
 * 
 * 
 * @version2.0 10/16/2025
 */
import java.util.Scanner;
import java.sql.Connection;

public class newLogin {

// Database connection details
//private static final Connection con = ConnectionUtility.getConnection();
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

    public static void main(String[] args) {

    }

    /**
     * 
     */
    public static int login(String uname, String pword) {
        System.out.print("Your username is: ");
        //String uname = scan.next();
        if(uname.length() < 5)
        {
            System.out.println("\nERROR: your username needs to be atleast 5 characters long\n");
            return -2;
        }
        else
        {
            if(uname.length() > 10){
                System.out.println("\nERROR: your username needs to be at most 10 characters long\n");
                return -3;
            }
        }
        /**
         * if(rs.getString("username").equals(username)){
                    return -6;
                }
         */
        System.out.print("\nYour password is: ");
        //String pword = scan.next();
        if(pword.length() < 8)
        {
            System.out.println("\nERROR: your password needs to be atleast 8 characters long\n");
            return -4;
        }
        else
        {
            if(pword.length() > 32){
                System.out.println("\nERROR: your password needs to be at most 32 characters long\n");
                return -5;
            }
        }
        /**
         * if(rs.getString("pword").equals(pword)){
                    return -7;
                }
         */
        if(uname.equals(pword)){
            System.out.println("\nERROR: your new username cannot be the same as your current password\n");
            return UNIQUENESS_CHECK_FAIL;
        }
        
        
        return 0;
    }
    
    public static short newUsername(String uname, String pword)
    {
        if(uname.length() < 5)
        {
            System.out.println("\nERROR: your username needs to be atleast 5 characters long\n");
            return USERNAME_MIN_CHARACTER_LIMIT_FAIL;
        }
        else
        {
            if(uname.length() > 10){
                System.out.println("\nERROR: your username needs to be at most 10 characters long\n");
                return USERNAME_MAX_CHARACTER_LIMIT_FAIL;
            }
            else
            {
                if(uname.equals(pword))
                {
                    System.out.println("\nERROR: your new username cannot be also be your current password\n");
                    return UNIQUENESS_CHECK_FAIL;
                }
                else
                {
                    /**
                     * try{
                     *     String pwords = "SELECT pword FROM login;";
                     *     PreparedStatement statement = con.prepareStatement(pwords);
                 *     ResultSet rs = statement.executeQuery();
                     *     while(rs.next())
                     *   {
                     *   //the reason why there is no difference between a username uniqueness failure and a password
                     *   //uniqueness failure is to not accidentally reveal any passwords of other accounts
                     *    //if(rs.getString("username").equals(uname))
                     *      {
                     *       System.out.println("\nERROR: your username and or password is too predicatable\n");
                     *       return UNIQUENESS_CHECK_FAIL;
                     *      }
                     *   }
                     *   String updateUsername = "UPDATE login SET username = (?) WHERE user_id = (?)";
                     *   PreparedStatement statement = con.prepareStatement(updateUsername);
                     *   statement.setString(1,uname);
                     *   statement.setInt(2,id);
                     *   statement.executeUpdate();
                     *   }catch(Exception e){
                     *      System.out.println("conectivity error" + e.getMessage());
                     *      e.printStackTrace();
                     *      return ACCESS_FAIL;
                     *   }
                     */
                }
            }
        }
        return SUCCESS;
    }
    
    public static short newPassword(String uname, String pword)
    {
        if(pword.length() < 8)
        {
            System.out.println("\nERROR: your password needs to be atleast 8 characters long\n");
            return PASSWORD_MIN_CHARACTER_LIMIT_FAIL;
        }
        else
        {
            if(pword.length() > 32){
                System.out.println("\nERROR: your password needs to be at most 32 characters long\n");
                return PASSWORD_MAX_CHARACTER_LIMIT_FAIL;
            }
            else
            {
                if(pword.equals(uname))
                {
                    System.out.println("\nERROR: your new username cannot be also be your current password\n");
                    return UNIQUENESS_CHECK_FAIL;
                }
                else
                {
                    /**
                     *  try{
                     *   String updatePassword = "UPDATE login SET pword = (?) WHERE user_id = (?)";
                     *   PreparedStatement statement = con.prepareStatement(updatePassword);
                     *   statement.setString(1,pword);
                     *   statement.setInt(2,id);
                     *   statement.executeUpdate();
                     *   }catch(Exception e){
                     *      System.out.println("conectivity error" + e.getMessage());
                     *      e.printStackTrace();
                     *      return ACCESS_FAIL;
                     *   }
                     */
                } 
            }
        }
        return SUCCESS;
    }
    
    public static short newFirstName(String First_Name){
        if(First_Name.length() < 10)
            {
                if(First_Name.length() > 1)
                {
                    if(isalpha(First_Name))
                    {
                        /**
                     *  try{
                     *   String updateFirstName = "UPDATE users SET first_name = (?) WHERE user_id = (?)";
                     *   PreparedStatement statement = con.prepareStatement(updatePassword);
                     *   statement.setString(1,pword);
                     *   statement.setInt(2,id);
                     *   statement.executeUpdate();
                     *   }catch(Exception e){
                     *      System.out.println("conectivity error" + e.getMessage());
                     *      e.printStackTrace();
                     *      return ACCESS_FAIL;
                     *   }
                     */
                        return SUCCESS;
                    }
                    else
                    {
                        System.out.println("\nERROR: First Name must be only letter characters\n");
                    }
                }
                else
                {
                     System.out.println("\nERROR: First Name must be at minimum 2 letters long\n");
                     return NAME_MIN_CHARACTER_LIMIT_FAIL;
                }
            }
            else
            {
                System.out.println("\nERROR: First Name must be at most 10 characters\n");
                return NAME_MAX_CHARACTER_LIMIT_FAIL;
            }
        return SUCCESS;
    }
    
    public static short newLastName(String Last_Name){
        if(Last_Name.length() < 10)
            {
                if(Last_Name.length() > 1)
                {
                    if(isalpha(Last_Name))
                    {
                     /**
                     *  try{
                     *   String updateFirstName = "UPDATE users SET last_name = (?) WHERE user_id = (?)";
                     *   PreparedStatement statement = con.prepareStatement(updatePassword);
                     *   statement.setString(1,Last_Name);
                     *   statement.setInt(2,id);
                     *   statement.executeUpdate();
                     *   }catch(Exception e){
                     *      System.out.println("conectivity error" + e.getMessage());
                     *      e.printStackTrace();
                     *      return ACCESS_FAIL;
                     *   }
                     */
                        return SUCCESS;
                    }
                    else
                    {
                        System.out.println("\nERROR: Last Name must be only letter characters\n");
                    }
                }
                else
                {
                     System.out.println("\nERROR: Last Name must be at minimum 2 letters long\n");
                     return NAME_MIN_CHARACTER_LIMIT_FAIL;
                }
            }
            else
            {
                System.out.println("\nERROR: Last Name must be at most 10 characters\n");
                return NAME_MAX_CHARACTER_LIMIT_FAIL;
            }
        return SUCCESS;
    }
    
    
    public static boolean isalpha(String word){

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
    
    public static short newTimeZone(int new_time_zone)
    {
        if(new_time_zone >= -12)
        {
            if(new_time_zone <= 14)
            {
                /**
                     *  try{
                     *   String updateTimeZone = "UPDATE users SET time_zone = (?) WHERE user_id = (?)";
                     *   PreparedStatement statement = con.prepareStatement(updatePassword);
                     *   statement.setInt(1,new_time_zone);
                     *   statement.setInt(2,id);
                     *   statement.executeUpdate();
                     *   }catch(Exception e){
                     *      System.out.println("conectivity error" + e.getMessage());
                     *      e.printStackTrace();
                     *      return ACCESS_FAIL;
                     *   }
                     */
                return SUCCESS;
            }
            else
            {
                System.out.println("\nERROR: Time zones only go as high as 14\n");
                return NEW_TIME_ZONE_VALUE_OUT_OF_UPPER_BOUNDS;
            }
        }
        else
        {
            System.out.println("\nERROR: Time zones only go as low as -12\n");
            return NEW_TIME_ZONE_VALUE_OUT_OF_LOWER_BOUNDS;
        }
    }
    
    public static short Administrator_Role_Change_Tool(int account_using_tool, int account_to_alter, int new_role)
    {
        int[] administrator_account_ids = {1,2,3};
        int[] non_administrator_accounts = {4,5,6,7};
        int[] accounts = {1,2,3,4,5,6,7};
        if(account_using_tool == account_to_alter)
        {
            return ATTEMPTED_SELF_PRIVILEGE_ELEVATION;
        }
        boolean role_check = false;
        boolean account_existance = false;
        for(int i = 0; i < accounts.length; i++)
        {
            if(account_to_alter == accounts[i])
            {
                account_existance = true;
                break;
            }
        }
        if(account_existance == false)
        {
            return ACCOUNT_DOSE_NOT_EXIST_CURRENTLY;
        }
        for(int index = 0; index < administrator_account_ids.length; index++){
            if(account_to_alter == administrator_account_ids[index]){
                return ROLE_CHANGE_ATTEMPT_ON_ANOTHER_ADMINISTRATOR_ACCOUNT;
            }
            if(account_using_tool == administrator_account_ids[index]){
                role_check = true;
            }
        }
        if(role_check == false)
        {
            return ACCESS_DENIED_TO_YOUR_ROLE;
        }
        
        if(new_role < 0)
        {
            return INVALID_ROLE_VALUE_LOWER;
        }
        else
        {
            if(new_role > 3)
            {
                return INVALID_ROLE_VALUE_UPPER;
            }
            else
            {
                if(new_role == 3)
                {
                    return ATTEMPT_TO_MAKE_ANOTHER_ACCOUNT_ADMINISTRATOR;
                }
                else
                {
                    /**
                     *  try{
                     *   String updateRole = "UPDATE users SET user_role = (?) WHERE user_id = (?)";
                     *   PreparedStatement statement = con.prepareStatement(updateRole);
                     *   statement.setInt(1,new_role);
                     *   statement.setInt(2,account_to_alter);
                     *   statement.executeUpdate();
                     *   }catch(Exception e){
                     *      System.out.println("conectivity error" + e.getMessage());
                     *      e.printStackTrace();
                     *      return ACCESS_FAIL;
                     *   }
                     */
                    return SUCCESS;
                }
            }
        }
    }
}
