/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package config;

/**
 *
 * @author bryan
 */
public class session {
    private static int userId;
    private static String email;
    private static String role;
    private static String status;
    private static String fullname;
    private static int guest_id;
    private static String username;
    public static int totalGuests = 0;
    public static double totalRevenue = 0;

    public static void setSession(int id, String userFullname, String userEmail, String userRole, String userStatus) {
        
        
        userId = id;
        fullname = userFullname;
        email = userEmail;
        role = userRole;
        status = userStatus;
        guest_id = guest_id;
        
    }

    public static int getUserId() {
        return userId;
    }
    
    public static String getFullname() {
          return fullname != null ? fullname : "";
    }
    
    public static String getEmail() {
        return email;
    }

    public static String getRole() {
        return role;
    }

    public static String getStatus() {
        return status;
    }
    
    public static String getUsername() {
        return username;
    }

   public static void clearSession() {
        userId = 0;
        email = null;
        role = null;
        status = null;
        fullname = null;
        username = null;
    }
    
   
     public static int getGuestID(){
        return guest_id;
        
    }
     
      public void reset() {
        totalGuests = 0;
        totalRevenue = 0.0;
    }
}
     
     

     
  
  
   



