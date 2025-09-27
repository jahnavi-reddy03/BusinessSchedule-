import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;


public class login {
    private static int SUCCESS = 0;
    private static int ACCESS_FAIL = -10;
    private static int STOP = -11;
    public static void main(String[] args){
        int state = 1;
        while((state != SUCCESS) and (state != STOP)){
            state = t();
        }
    }
    public static int t(){
        
        Scanner scan = new Scanner(System.in);
            
        System.out.println("\nRemember: if you wish to stop trying to create a new login, input STOP")
        System.out.print("\nYour username is: ");
        String uname = scan.next();
        if(uname.equals("STOP")){
            scan.close();
            return STOP;
        }
        if(uname.length() < 5)
        {
            System.out.println("\nERROR: your username needs to be atleast 5 characters long\n");
            scan.close();
            return -2;
        }
        else
        {
            if(uname.length() > 10){
                System.out.println("\nERROR: your username needs to be at most 10 characters long\n");
                scan.close();
                return -3;
            }
        }
            
        System.out.print("\nYour password is: ");
        String pword = scan.next();
        if(uname.equals("STOP")){
            scan.close();
            return STOP;
        }
        if(pword.length() < 8)
        {
            System.out.println("\nERROR: your password needs to be atleast 8 characters long\n");
            scan.close();
            return -4;
        }
        else
        {
            if(pword.length() > 32){
                System.out.println("\nERROR: your password needs to be at most 32 characters long\n");
                scan.close();
                return -5;
            }
        }
            
        if(uname.equals(pword)){
            System.out.println("\nERROR: your username and password cannot be the same\n");
            scan.close();
            return -1;
        }
        scan.close();
        try{
            Connection con = ConnectionUtility.getConnection();
            String test = "SELECT * FROM login;";

            PreparedStatement statement = con.prepareStatement(test);
	        ResultSet rs = statement.executeQuery();
            while(rs.next())
            {
                if(rs.getString("username").equals(uname)){
                        System.out.println("\nERROR: your username is too predicatable\n");
                        return -6;
                    }
                if(rs.getString("pword").equals(pword)){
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
