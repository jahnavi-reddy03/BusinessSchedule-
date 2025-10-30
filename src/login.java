import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
//import java.util.InputMismatchException;
import java.util.Scanner;
import java.lang.Character;


public class login {

    //flags to tell what the outcome of some functions are:

    private static final short SUCCESS = 0;                            //everything worked out flag
    private static final short ACCESS_FAIL = -10;                      //database connectivity failed flag
    private static final short STOP = -11;                             //keyword user types when wishing to stop trying to make a new account and login
    private static final short USERNAME_IS_NOT_PASSWORD_FAIL = -1;     //the inputted username and password are exactly the same
    private static final short USERNAME_MIN_CHARACTER_LIMIT_FAIL = -2; //the inputted username is below the minimum character requirement for a valid username
    private static final short USERNAME_MAX_CHARACTER_LIMIT_FAIL = -3; //the inputted username is above the maximum character requirement for a valid username
    private static final short PASSWORD_MIN_CHARACTER_LIMIT_FAIL = -4; //the inputted password is below the minimum character requirement for a valid password
    private static final short PASSWORD_MAX_CHARACTER_LIMIT_FAIL = -5; //the inputted password is above the maximum character requirement for a valid password
    private static final short UNIQUENESS_CHECK_FAIL = -6;             //the inputted username or password is already in use
    
    /**
     * 
     * @param args
     */
    public static void main(String[] args){
        int state = newUser();//loggingIn();
        if(state == ACCESS_FAIL){
            System.out.print("\nPlease try later as we attempt to fix what is causing the issue\n");
        }
        else
        {
            if(state == STOP){
                System.out.print("\nHave a nice day\n");
            }
            else{
                System.out.print("\nYour new account and login are set up\n");
            }

        }

        
    }

    // ===== Choose how to store/verify passwords =====
    private enum AuthMode { HASHED, ENCRYPTED }
     private static final AuthMode AUTH_MODE = AuthMode.HASHED; // set ENCRYPTED to demo decrypt flow

 

    public static int loggingIn(){
        String[] log = {"",""};
        Connection con = ConnectionUtility.getConnection();
        while(log[0]!="STOP")
        {
            log = loginUsernamePassword(false);
            if(log[0].equals("AF")){
                return ACCESS_FAIL;
            }
            if(log[0].equals("STOP") == false && log[0].equals("ER") == false)
            {
                try{
            
                   try{
                     String fetch = "SELECT user_id, pword FROM login WHERE username=(?)";
                     PreparedStatement statement = con.prepareStatement(fetch);
                     statement.setString(1, log[0]);
                     ResultSet result = statement.executeQuery();

                     if (result.next()) {
                        int id = result.getInt("user_id");
                        String stored = result.getString("pword");

                        boolean ok;
                        if (AUTH_MODE == AuthMode.HASHED) {
                            ok = SecurityUtil.verifyHash(log[1], stored);
                        } else {
                           javax.crypto.SecretKey key = SecurityUtil.loadAesKey();
                           String plain = SecurityUtil.decryptAesGcm(key, stored);
                           ok = log[1].equals(plain);
                        }

                       if (ok) {
                           con.close();
                           System.out.println("YAY");
                           return id;
                        } else {
                            System.out.println("\nUsername and or Password is incorrect, try again");
                        }
                    } else {
                      System.out.println("\nUsername and or Password is incorrect, try again");
                    }  
                } catch(Exception e){
                    System.out.println("conectivity error" + e.getMessage());
                    e.printStackTrace();
                    return ACCESS_FAIL;
               }

                    

	            
            
                }catch(Exception e){
                    System.out.println("conectivity error" + e.getMessage());
                    e.printStackTrace();
                    return ACCESS_FAIL;
                }
            }
        }
        //con.close();
        return STOP;
    }
    /**
     * 
     * @return short flag 
     *                   the SUCCESS flag happens when everything works
     *                   the ACCESS_FAIL flag when newID() fails to connect to database
     *                   the STOP flag when user inputted termination command STOP as an inputted it as their first or last name in the getName() function
     */
    public static short newUser(){
        int new_id = newID();
        if(new_id == ACCESS_FAIL){
            return ACCESS_FAIL;
        }
        String[] name = getName();
        if(name[0] == "STOP"){
            return STOP;
        }
        try{
            
            Connection con = ConnectionUtility.getConnection();

            String insertNewUser = "INSERT INTO users(user_role,first_name,last_name,timezone) VALUES (0,?,?,0);";

            PreparedStatement statement = con.prepareStatement(insertNewUser);
            //statement.setInt(1,new_id);
            statement.setString(1,name[0]);
            statement.setString(2,name[1]);

	        statement.executeUpdate();
            con.close();
            newLogin(new_id);
        }catch(Exception e){
            System.out.println("conectivity error" + e.getMessage());
            e.printStackTrace();
            return ACCESS_FAIL;
        }
        return SUCCESS;
    }
    
     /**
      * 
      * @return int that represents an id value that is not being used by any other account
      *          or ACCESS_FAIL to communicate a failure to access the database
      */
    private static int newID(){
        
            try{
                Connection con = ConnectionUtility.getConnection();

                String NewUserID = "SELECT user_id from users ORDER BY user_id DESC LIMIT 1;";

                PreparedStatement statement = con.prepareStatement(NewUserID);
            

	            ResultSet rs = statement.executeQuery();
                int id = 0;
                if (rs.next()) {
                    id = rs.getInt(1);
                }
                con.close();
                return id + 1;
            }catch(Exception e){
                System.out.println("conectivity error" + e.getMessage());
                e.printStackTrace();
                return ACCESS_FAIL;
            }
    }
    /**
     * 
     * @return String array called result that has its first element as what the user inputted for a first name
     *                and the second element being its last element and it being what the user inputted for a last name
     *         If the first element is STOP then the array acts as if the STOP flag is sent
     *         if the first element is null then the array acts like an ACCESS_FAIL flag is sent
     */
    private static String[] getName(){
        Scanner scan = new Scanner(System.in);
        short First_Name_check = 1;
        short Last_Name_check = 1;
        String First_Name = "";
        String Last_Name = "";
        String[] result = {"",""};

        //loop until a valid first name is inputted or STOP command is activated
        while(First_Name_check != SUCCESS){
            System.out.println("\nRemember: if you wish to stop trying to create a new account, input STOP\n");
            System.out.print("\nYour first name is: ");
            First_Name = scan.next();
            if(First_Name.equals("STOP"))
            {
                result[0] = "STOP";
                scan.close();
                return result;
            }
            if(First_Name.length() < 10)
            {
                if(First_Name.length() > 1)
                {

                    if(isalpha(First_Name))
                    {
                        First_Name_check = SUCCESS;
                    }
                    else
                    {
                        System.out.println("\nERROR: First Name must be only letter characters\n");
                    }
                }
                else
                {
                     System.out.println("\nERROR: First Name must be at minimum 2 letters long\n");
                }
            }
            else
            {
                System.out.println("\nERROR: First Name must be at most 10 characters\n");
            }
        }
        //loop until a valid last name is inputted or STOP command is activated
        while(Last_Name_check != SUCCESS){
            System.out.println("\nRemember: if you wish to stop trying to create a new login, input STOP\n");
            System.out.print("\nYour last name is: ");
            Last_Name = scan.next();
            if(Last_Name.equals("STOP"))
            {
                result[0] = "STOP";
                scan.close();
                return result;
            }
            if(Last_Name.length() < 10)
            {
                if(Last_Name.length() > 1)
                {
                    if(isalpha(Last_Name))
                    {
                        Last_Name_check = SUCCESS;
                    }
                    else
                    {
                        System.out.println("\nERROR: Last Name must be only letter characters\n");
                    }
                }
                else
                {
                    System.out.println("\nERROR: Last Name must be at minimum 2 letters long\n");
                }
                
            }
            else
            {
                System.out.println("\nERROR: Last Name must be at most 10 characters\n");
            }
        }
        result[0] = First_Name;
        result[1] = Last_Name;
        return result;
    }

    /**
     * 
     * @param String word represents a user input
     * @return boolean value representing if the word only is made up of letters or not
     */
    private static boolean isalpha(String word){

        //loop checks every character in word
        //if any character is not a letter the loop ends and returns false
        //if all characters are confirmed to be letters, the loop ends and returns true
        for(int x = 0; x < word.length(); x++){
            if(Character.isLetter(word.charAt(x)) == false)
            {
                return false;
            }
        }
        return true;
    }
    /**
     * 
     * @param int id represents the new account's id that this new login is going to associate with
     * 
     */
    private static void newLogin(int id){
        String[] credential = loginUsernamePassword(true);

        //loop will continue to ask for new username and password so long as 
        //the inputted username and password fail the final checks due to it violating 
        //the uniqueness rules of usernames and passwords
        while(credential[0].equals("ER")){
            credential = loginUsernamePassword(true);
        }
        if(credential[0].equals("STOP") || credential[0].equals("AF")){
            try{
            
            Connection con = ConnectionUtility.getConnection();

            String deleteAccountWithoutLogin = "DELETE FROM users WHERE user_id = (?);";

            PreparedStatement statement = con.prepareStatement(deleteAccountWithoutLogin);
            statement.setInt(1,id);

	        statement.executeUpdate();

            if(credential[0].equals("STOP")){
                System.out.println("As you have decided to not create a valid login with your new account " +
                "your new account is thus deleted as all new accounts must immediatly create a login\nHave a nice day\n");
            }
            else
            {
                System.out.println("\nPlease try later as we attempt to fix what is causing the issue\n");
            }
            con.close();
            
            }catch(Exception e){
            System.out.println("conectivity error" + e.getMessage());
            e.printStackTrace();
            
            }

        }else{
            try{
            
                Connection con = ConnectionUtility.getConnection();

                String insertNewLogin = "INSERT INTO login (user_id,username,pword) VALUES (?,?,?);";

                PreparedStatement statement = con.prepareStatement(insertNewLogin);
                statement.setInt(1,id);
                statement.setString(2,credential[0]);
                // Hash the password before inserting
                // Store according to mode
                String toStore;
if (AUTH_MODE == AuthMode.HASHED) {
    toStore = SecurityUtil.hashPassword(credential[1]);
} else {
    javax.crypto.SecretKey key = SecurityUtil.loadAesKey();
    toStore = SecurityUtil.encryptAesGcm(key, credential[1]);
}
statement.setString(3, toStore);



	            statement.executeUpdate();
                con.close();
            
            }catch(Exception e){
                System.out.println("conectivity error" + e.getMessage());
                e.printStackTrace();
            
            }
        }

    }
    /**
     * 
     * @return String array reselt that holds the user inputted username and password
     */
    public static String[] loginUsernamePassword(boolean X){
        Scanner scan = new Scanner(System.in);
        String[] result = {"",""};
        short username_check = -1;
        short password_check = -1;
        String uname = "";
        String pword = "";

        //loop until valid username is inputted or STOP command activated
        while(username_check != SUCCESS){
            System.out.println("\nRemember: if you wish to stop trying to create a new login or attempt to login, input STOP\n");
            System.out.println("\nYour username is: ");
            uname = scan.next();
            if(uname.equals("STOP"))
            {
                result[0] = "STOP";
                scan.close();
                return result;
            }
            username_check = checkUsername(uname);
        }
        //loop until valid password is inputted or STOP command activated
        while(password_check != SUCCESS){
            System.out.println("\nRemember: if you wish to stop trying to create a new login or attempt to login, input STOP\n");
            System.out.print("\nYour password is: ");
            pword = scan.next();
            if(pword.equals("STOP"))
            {
                result[0] = "STOP";
                scan.close();
                return result;
            }
            password_check = checkPassword(pword);
        }
        //scan.close();
        short check_result = finalCheck(uname,pword, X);
        if(check_result == SUCCESS)
        {
            result[0] = uname;
            result[1] = pword;
        }
        else
        {
            if(check_result == ACCESS_FAIL){
                result[0] = "AF";
            }
            else
            {
                result[0] = "ER";
            }
        }
        
        return result;
    }

    /**
     * 
     * @param String uname represents the input the user made for what the username should be
     * @return short value representing either a termination command or a check the input failed to pass
     */
    public static short checkUsername(String uname){
        
        
        if(uname.equals("STOP"))
        {
            return STOP;
        }
        if(uname.length() < 5)
        {
            System.out.println("\nERROR: your username needs to be atleast 5 characters long\n");
            return USERNAME_MIN_CHARACTER_LIMIT_FAIL;
        }
        else
        {
            if(uname.length() > 10)
            {
                System.out.println("\nERROR: your username needs to be at most 10 characters long\n");
                return USERNAME_MAX_CHARACTER_LIMIT_FAIL;
            }
        }
        return SUCCESS;
    }

    /**
     * 
     * @param pword represents the input the user made for what the password should be
     * @return short value representing either a termination command or a check the input failed to pass
     */
    public static short checkPassword(String pword){
        if(pword.equals("STOP"))
        {
            return STOP;
        }

        if(pword.length() < 8)
        {
            System.out.println("\nERROR: your password needs to be atleast 8 characters long\n");
            return PASSWORD_MIN_CHARACTER_LIMIT_FAIL;
        }
        else
        {
            if(pword.length() > 32)
            {
                System.out.println("\nERROR: your password needs to be at most 32 characters long\n");
                return PASSWORD_MAX_CHARACTER_LIMIT_FAIL;
            }
        }
        return SUCCESS;
    }

    /**
     * 
     * @param uname  represents the input the user made for what the username should be
     * @param pword represents the input the user made for what the password should be
     * @return the SUCCESS flag if all checks pass and there are no errors
     *         the ACCESS_FAIL flag if connection to the database fails to work
     */
    public static short finalCheck(String uname, String pword, boolean X)
    {
        
            
        if(uname.equals(pword))
        {
            System.out.println("\nERROR: your username and password cannot be the same\n");
            return USERNAME_IS_NOT_PASSWORD_FAIL;
        }
        if(X)
        {
            try{
             Connection con = ConnectionUtility.getConnection();
                String test = "SELECT username, pword FROM login;";

                PreparedStatement statement = con.prepareStatement(test);
	            ResultSet rs = statement.executeQuery();

                //loop until either there are no more usernames and passwords to compare or the inputted username and or inputter password is found already used
                while(rs.next())
                {
                    //the reason why there is no difference between a username uniqueness failure and a password
                    //uniqueness failure is to not accidentally reveal any passwords of other accounts
                    if(rs.getString("username").equals(uname) || rs.getString("pword").equals(pword))
                    {
                        System.out.println("\nERROR: your username and or password is too predicatable\n");
                        return UNIQUENESS_CHECK_FAIL;
                    }
                
                }
                con.close();
                return SUCCESS;
            }catch(Exception e){
                System.out.println("conectivity error" + e.getMessage());
                e.printStackTrace();
             return ACCESS_FAIL;
            }
        }
        return SUCCESS;
        
    
        
    }

}
