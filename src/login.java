import java.sql.Connection;
//import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.ResultSet;


public class login {
    public static int t(){
        try{
            Connection con = ConnectionUtility.getConnection();
            String test = "use csc678; SELECT * FROM login;";

            Statement statement = con.createStatement();
	        ResultSet rs = statement.executeQuery(test);

            while(rs.next())
            {
                System.out.println(rs.getString("login_id"));
                System.out.println(rs.getString("username"));
                System.out.println(rs.getString("pword"));
            }
            con.close();
        }catch(Exception e){
            System.out.println("error" + e.getMessage());
            e.printStackTrace();
        }
        

        return 0;
    }
}
