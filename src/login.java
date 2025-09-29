import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;
import java.lang.Character;


public class login {
    private static short SUCCESS = 0;
    private static short ACCESS_FAIL = -10;
    private static int ERROR = -1;
    private static short STOP = -11;
    public static void main(String[] args){
        int state = newUser();
        if(state == ACCESS_FAIL){
            System.out.print("\n Please try later as we attempt to fix what is causing the issue\n");
        }
        else
        {
            if(state == STOP){
                System.out.print("\n Have a nice day\n");
            }
            else{
                System.out.print("\n Your new account and login are set up\n");
            }

        }

        
    }
    public static int newUser(){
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

            String insertNewUser = "INSERT INTO login ('user_id, 'user_role','username','pword') VALUES (?,0,?,?);";

            PreparedStatement statement = con.prepareStatement(insertNewUser);
            statement.setInt(1,new_id);
            statement.setString(3,name[0]);
            statement.setString(3,name[1]);

	        statement.executeQuery();
            con.close();
            newLogin(new_id);
        }catch(Exception e){
            System.out.println("error" + e.getMessage());
            e.printStackTrace();
            return ERROR;
        }
        return SUCCESS;
    }
    /*
     * @Return: int that represents an id value that is not being used by any other account
     *          or ACCESS_FAIL to communicate a failure to access the database
     */
    private static int newID(){
        
            try{
                Connection con = ConnectionUtility.getConnection();

                String NewUserID = "SELECT user_id from users ORDER BY user_id DESC LIMIT 1;";

                PreparedStatement statement = con.prepareStatement(NewUserID);
            

	            ResultSet rs = statement.executeQuery();
                int id = rs.getInt(1);
                con.close();
                return id + 1;
            }catch(Exception e){
                System.out.println("error" + e.getMessage());
                e.printStackTrace();
                return ACCESS_FAIL;
            }
    }
    private static String[] getName(){
        Scanner scan = new Scanner(System.in);
        short FNcheck = 1;
        short LNcheck = 1;
        String First_Name = "";
        String Last_Name = "";
        String[] result = {"null","null"};
        while(FNcheck != SUCCESS){
            System.out.println("\nRemember: if you wish to stop trying to create a new login, input STOP\n");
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
                if(isalpha(First_Name)){
                    LNcheck = SUCCESS;
                }
                else
                {
                    System.out.println("\nERROR: First Name must be only letter characters\n");
                }
            }
            else
            {
                System.out.println("\nERROR: First Name must be at most 10 characters\n");
            }
        }
        while(LNcheck != SUCCESS){
            System.out.println("\nRemember: if you wish to stop trying to create a new login, input STOP\n");
            System.out.print("\nYour first name is: ");
            Last_Name = scan.next();
            if(Last_Name.equals("STOP"))
            {
                result[0] = "STOP";
                scan.close();
                return result;
            }
            if(Last_Name.length() < 10)
            {
                if(isalpha(Last_Name)){
                    LNcheck = SUCCESS;
                }
                else
                {
                    System.out.println("\nERROR: Last Name must be only letter characters\n");
                }
                
            }
            else
            {
                System.out.println("\nERROR: Last Name must be at most 10 characters\n");
            }
        }
        scan.close();
        result[0] = First_Name;
        result[1] = Last_Name;
        return result;
    }

    private static boolean isalpha(String word){
        for(int x = 0; x < word.length(); x++){
            if(Character.isLetter(word.charAt(x)) == false)
            {
                return false;
            }
        }
        return true;
    }
    private static void newLogin(int id){
        String[] credential = newLoginUsernamePassword();
        try{
            
            Connection con = ConnectionUtility.getConnection();

            String insertNewUser = "INSERT INTO login ('login_id,'username','pword') VALUES (?,?,?);";

            PreparedStatement statement = con.prepareStatement(insertNewUser);
            statement.setInt(1,id);
            statement.setString(2,credential[0]);
            statement.setString(3,credential[1]);

	        statement.executeQuery();
            con.close();
            
        }catch(Exception e){
            System.out.println("error" + e.getMessage());
            e.printStackTrace();
            
        }

    }
    public static String[] newLoginUsernamePassword(){
        Scanner scan = new Scanner(System.in);
        String[] result = {"null","null","null"};
        short username_check = -1;
        short password_check = -1;
        String uname = "";
        String pword = "";
        while(username_check != SUCCESS){
            System.out.println("\nRemember: if you wish to stop trying to create a new login, input STOP\n");
            System.out.print("\nYour username is: ");
            uname = scan.next();
            if(uname.equals("STOP"))
            {
                result[0] = "STOP";
                scan.close();
                return result;
            }
            username_check = checkUsername(uname);
        }
        while(password_check != SUCCESS){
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
        scan.close();
        if(finalCheck(uname,pword) == SUCCESS)
        {
            result[0] = "success";
            result[1] = uname;
            result[2] = pword;
        }
        
        return result;
    }
    public static short checkUsername(String uname){
        
        
        if(uname.equals("STOP"))
        {
            return STOP;
        }
        if(uname.length() < 5)
        {
            System.out.println("\nERROR: your username needs to be atleast 5 characters long\n");
            return -2;
        }
        else
        {
            if(uname.length() > 10)
            {
                System.out.println("\nERROR: your username needs to be at most 10 characters long\n");
                return -3;
            }
        }
        return SUCCESS;
    }

    public static short checkPassword(String pword){
        if(pword.equals("STOP"))
        {
            return STOP;
        }

        if(pword.length() < 8)
        {
            System.out.println("\nERROR: your password needs to be atleast 8 characters long\n");
            return -4;
        }
        else
        {
            if(pword.length() > 32)
            {
                System.out.println("\nERROR: your password needs to be at most 32 characters long\n");
                return -5;
            }
        }
        return SUCCESS;
    }
    public static short finalCheck(String uname, String pword){
        
            
        if(uname.equals(pword))
        {
            System.out.println("\nERROR: your username and password cannot be the same\n");
            return -1;
        }
        try{
            Connection con = ConnectionUtility.getConnection();
            String test = "SELECT * FROM login;";

            PreparedStatement statement = con.prepareStatement(test);
	        ResultSet rs = statement.executeQuery();
            while(rs.next())
            {
                if(rs.getString("username").equals(uname))
                {
                    System.out.println("\nERROR: your username is too predicatable\n");
                    return -6;
                }
                if(rs.getString("pword").equals(pword))
                {
                    System.out.println("\nERROR: your password is too predicatable\n");
                    return -7;
                }
            }
            con.close();
            return SUCCESS;
        }catch(Exception e){
            System.out.println("error" + e.getMessage());
            e.printStackTrace();
            return ACCESS_FAIL;
        }
        

        
    }
}
