

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import junit.framework.TestCase;

/**
 * The test class testing.
 *
 * @author  (your name)
 * @version (a version number or a date)
 */
public class testing
{

    @Test
    public void testPwordIsNotUname(){
        assertEquals(newLogin.login("Abcdefgh","Abcdefgh"),-6,"The function dose not recognize when the username and password are exactly the same");
        
        assertTrue(newLogin.login("happy","Abcdefgh") == 0, "The function thinks different usernames and passwords are the same");
    }
    @Test
    public void testUsernameCharacterLengthLimits(){
        assertEquals(newLogin.login("a","ABCDEFGH"),-2,"This function dose not react to a username that is less than 5 characters long");
        assertEquals(newLogin.login("ABCDEFGHIJK", "ABCDEFGH"),-3,"This function dose not react when username is over the maximum of 10 characters");
    }
    
    @Test
    public void testNewPword(){
        assertEquals(newLogin.newPassword("Abcdefgh","Abcdefgh"),-6,"The function dose not recognize when the username and password are exactly the same");
        assertTrue(newLogin.newPassword("happy","Abcdefgh") == 0, "The function thinks different usernames and passwords are the same");
        
        assertTrue(newLogin.newPassword("stub","1") == -4, "This function dose not reject passwords with less than 8 characters");
        assertTrue(newLogin.newPassword("stub","111111111111111111111111111111111") == -5, "This function dose not reject passwords with more than 32 characters");
        assertTrue(newLogin.newPassword("stub","11111111") == 0,"This function fails to accept a password that passes the max annd min character checks and is not the same as the username");
    }
    
    @Test
    public void testNewUsername(){
        assertEquals(newLogin.newUsername("Abcdefgh","Abcdefgh"),-6,"The function dose not recognize when the username and password are exactly the same");
        assertEquals(newLogin.newUsername("a","ABCDEFGH"),-2,"This function dose not react to a username that is less than 5 characters long");
        assertEquals(newLogin.newUsername("ABCDEFGHIJK", "ABCDEFGH"),-3,"This function dose not react when username is over the maximum of 10 characters");
        assertTrue(newLogin.newUsername("11111111","stub") == 0,"This function fails to accept a username that passes the max annd min character checks and is not the same as the password");
    
    }
    
    @Test
    public void testPasswordCharacterLengthLimits(){
        assertEquals(newLogin.login("Abcdefgh","A"),-4,"This function dose not react to a password that is less than 8 characters long");
        assertEquals(newLogin.login("ABCDEFGH", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaE"),-5,"This function dose not react when password is over the maximum of 32 characters");
    }
    @Test
    public void testNewFirstAndOrLastName(){
        assertEquals(newLogin.newFirstName("a"),-7,"function fails to flag a new first name that is less than 2 characters long");
        assertEquals(newLogin.newFirstName("aaaaaaaaaaa"),-8,"function fails to flag a new first name that is more than 10 characters long");
        assertEquals(newLogin.newLastName("a"),-7,"function fails to flag a new last name that is less than 2 characters long");
        assertEquals(newLogin.newLastName("aaaaaaaaaaa"),-8,"function fails to flag a new last name that is more than 10 characters long");
        }
    @Test 
    public void testLetterChecker(){
        assertFalse(newLogin.isalpha(""),"isalpha fails to identify empty string as invalid");
        assertFalse(newLogin.isalpha("1"),"isalpha thinks a number is a letter");
        assertTrue(newLogin.isalpha("ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz"),"isalpha fails to accept only letters regardless if it is upper or lowercase");
    }
    @Test
    public void testNewTimeZone(){
        assertEquals(newLogin.newTimeZone(-13),-9,"function fails to reject time zone values less than -12");
        assertEquals(newLogin.newTimeZone(15),-12,"function fails to reject time zone values more than 14");
        assertEquals(newLogin.newTimeZone(7),0,"function fails to accept a time zone value within the range of -12 and 14");
    }
    }

