/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import net.proteanit.sql.DbUtils;

/**
 *
 * @author USER24
 */
public class config {
    //Connection Method to SQLITE
public static Connection connectDB() {
        Connection con = null;
        try {
            Class.forName("org.sqlite.JDBC"); // Load the SQLite JDBC driver
            con = DriverManager.getConnection("jdbc:sqlite:register.db"); // Establish connection
            System.out.println("Connection Successful");
        } catch (Exception e) {
            System.out.println("Connection Failed: " + e);
        }
        return con;
    }
public void addRecord(String sql, Object... values) {
    try (Connection conn = this.connectDB(); // Use the connectDB method
         PreparedStatement pstmt = conn.prepareStatement(sql)) {

        // Loop through the values and set them in the prepared statement dynamically
        for (int i = 0; i < values.length; i++) {
            if (values[i] instanceof Integer) {
                pstmt.setInt(i + 1, (Integer) values[i]); // If the value is Integer
            } else if (values[i] instanceof Double) {
                pstmt.setDouble(i + 1, (Double) values[i]); // If the value is Double
            } else if (values[i] instanceof Float) {
                pstmt.setFloat(i + 1, (Float) values[i]); // If the value is Float
            } else if (values[i] instanceof Long) {
                pstmt.setLong(i + 1, (Long) values[i]); // If the value is Long
            } else if (values[i] instanceof Boolean) {
                pstmt.setBoolean(i + 1, (Boolean) values[i]); // If the value is Boolean
            } else if (values[i] instanceof java.util.Date) {
                pstmt.setDate(i + 1, new java.sql.Date(((java.util.Date) values[i]).getTime())); // If the value is Date
            } else if (values[i] instanceof java.sql.Date) {
                pstmt.setDate(i + 1, (java.sql.Date) values[i]); // If it's already a SQL Date
            } else if (values[i] instanceof java.sql.Timestamp) {
                pstmt.setTimestamp(i + 1, (java.sql.Timestamp) values[i]); // If the value is Timestamp
            } else {
                pstmt.setString(i + 1, values[i].toString()); // Default to String for other types
            }
        }

        pstmt.executeUpdate();
    
    } catch (SQLException e) {
        System.out.println("Error adding record: " + e.getMessage());
    }
}


    public boolean authenticate(String sql, Object... values) {
    try (Connection conn = connectDB();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {

        for (int i = 0; i < values.length; i++) {
            pstmt.setObject(i + 1, values[i]);
        }

        try (ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return true;
            }
        }
    } catch (SQLException e) {
        System.out.println("Login Error: " + e.getMessage());
    }
    return false;
    
    }
    
    public void displayData(String sql, javax.swing.JTable table) {
    try (Connection conn = connectDB();
         PreparedStatement pstmt = conn.prepareStatement(sql);
         ResultSet rs = pstmt.executeQuery()) {
        
        // This line automatically maps the Resultset to your JTable
        table.setModel(DbUtils.resultSetToTableModel(rs));
        
    } catch (SQLException e) {
        System.out.println("Error displaying data: " + e.getMessage());
    }
    }
    
    public java.util.List<java.util.Map<String, Object>> fetchRecords(String sqlQuery, Object... values) {
    java.util.List<java.util.Map<String, Object>> records = new java.util.ArrayList<>();

    try (Connection conn = this.connectDB();
         PreparedStatement pstmt = conn.prepareStatement(sqlQuery)) {

        for (int i = 0; i < values.length; i++) {
            pstmt.setObject(i + 1, values[i]);
        }

        ResultSet rs = pstmt.executeQuery();
        ResultSetMetaData metaData = rs.getMetaData();
        int columnCount = metaData.getColumnCount();

        while (rs.next()) {
            java.util.Map<String, Object> row = new java.util.HashMap<>();
            for (int i = 1; i <= columnCount; i++) {
                row.put(metaData.getColumnName(i), rs.getObject(i));
            }
            records.add(row);
        }

    } catch (SQLException e) {
        System.out.println("Error fetching records: " + e.getMessage());
    }

    return records;
}
    public int insertGuestAndGetID(String fullName, String validID) {
    int generatedId = -1;
    String sql = "INSERT INTO guests(full_name, valid_id) VALUES(?, ?)";

    try (Connection conn = this.connectDB();
         PreparedStatement pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

        pstmt.setString(1, fullName);
        pstmt.setString(2, validID);
        pstmt.executeUpdate();

        // Retrieve the generated guest_id
        try (ResultSet rs = pstmt.getGeneratedKeys()) {
            if (rs.next()) {
                generatedId = rs.getInt(1);
            }
        }

    } catch (SQLException e) {
        System.out.println("Error inserting guest: " + e.getMessage());
    }

    return generatedId;
}
   public int insertStayAndGetID(int guestId, int roomId, int durationId, double totalAmount) {
    int stayId = -1;

    String sql = "INSERT INTO stay (guest_id, room_id, duration_id, check_in_time, total_amount, status) "
               + "VALUES (?, ?, ?, datetime('now'), ?, 'Checked-in')";

    try (Connection conn = this.connectDB();
         PreparedStatement pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

        pstmt.setInt(1, guestId);
        pstmt.setInt(2, roomId);
        pstmt.setInt(3, durationId);
        pstmt.setDouble(4, totalAmount);

        pstmt.executeUpdate();

        try (ResultSet rs = pstmt.getGeneratedKeys()) {
            if (rs.next()) {
                stayId = rs.getInt(1);
            }
        }

        // 🔥 UPDATE ROOM STATUS
        String updateRoom = "UPDATE rooms SET status='OCCUPIED' WHERE room_id=?";
        try (PreparedStatement roomStmt = conn.prepareStatement(updateRoom)) {
            roomStmt.setInt(1, roomId);
            roomStmt.executeUpdate();
        }

    } catch (SQLException e) {
        System.out.println("Error inserting stay: " + e.getMessage());
    }

    return stayId;
}
   
  public void checkoutGuest(int stayId, int roomNumber) {

    String updateStay =
        "UPDATE stay SET check_out_time = datetime('now'), status='Checked-out' WHERE stay_id=?";
    String updateRoom =
        "UPDATE rooms SET status='AVAILABLE' WHERE room_number=?";

    try (Connection conn = this.connectDB()) {

        conn.setAutoCommit(false); // START TRANSACTION

        try (PreparedStatement pst1 = conn.prepareStatement(updateStay);
             PreparedStatement pst2 = conn.prepareStatement(updateRoom)) {

            pst1.setInt(1, stayId);
            pst1.executeUpdate();

            pst2.setInt(1, roomNumber);
            pst2.executeUpdate();

            conn.commit(); // SAVE BOTH

            System.out.println("Checkout successful!");

        } catch (SQLException e) {
            conn.rollback();
            System.out.println("Checkout error: " + e.getMessage());
        }

    } catch (SQLException e) {
        System.out.println("Connection error: " + e.getMessage());
    }
}
   
   public int getActiveStayIdByRoom(int roomId) {

    String sql = "SELECT stay_id FROM stay WHERE room_id=? AND status='Checked-in'";
    int stayId = -1;

    try (Connection conn = this.connectDB();
         PreparedStatement pst = conn.prepareStatement(sql)) {

        pst.setInt(1, roomId);

        try (ResultSet rs = pst.executeQuery()) {
            if (rs.next()) {
                stayId = rs.getInt("stay_id");
            }
        }

    } catch (SQLException e) {
        System.out.println("Error getting stay ID: " + e.getMessage());
    }

    return stayId;
}
   
  public int getAvailableRoomCount() {
    String sql = "SELECT COUNT(*) FROM rooms WHERE status = 'AVAILABLE'";
    int count = 0;

    try (Connection conn = connectDB();
         PreparedStatement pst = conn.prepareStatement(sql);
         ResultSet rs = pst.executeQuery()) {

        if (rs.next()) {
            count = rs.getInt(1);
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return count;
}
  
 public int getTotalGuestsCheckedIn() {
    String sql = "SELECT COUNT(*) FROM stay WHERE status = 'Checked-in'";
    int count = 0;

    try (Connection conn = connectDB();
         PreparedStatement pst = conn.prepareStatement(sql);
         ResultSet rs = pst.executeQuery()) {

        if (rs.next()) {
            count = rs.getInt(1);
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return count;
}
    
  public void updateRoomStatus(int roomNumber, String status) {
    String sql = "UPDATE rooms SET status = ? WHERE room_number = ?";
    try (Connection conn = connectDB();
         PreparedStatement pst = conn.prepareStatement(sql)) {

        pst.setString(1, status);
        pst.setInt(2, roomNumber);
        pst.executeUpdate();

    } catch (SQLException e) {
        e.printStackTrace();
    }
    
}
  
  public double getTotalRevenue() {
    double totalRevenue = 0;
    String sql = "SELECT SUM(total_amount) AS total FROM stay";

    try (Connection conn = connectDB();
         PreparedStatement pst = conn.prepareStatement(sql);
         java.sql.ResultSet rs = pst.executeQuery()) {

        if (rs.next()) {
            totalRevenue = rs.getDouble("total");
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return totalRevenue;
}
  public double getStayPayment(int stayId) {

    double amount = 0.0;

    String sql = "SELECT total_amount FROM stay WHERE stay_id = ?";

    try (Connection conn = connectDB();
         PreparedStatement pst = conn.prepareStatement(sql)) {

        pst.setInt(1, stayId);
        ResultSet rs = pst.executeQuery();

        if (rs.next()) {
            amount = rs.getDouble("total_amount");
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return amount;
}
  
  public int getShiftGuestCount(int shiftId) {

    int total = 0;

    String sql = "SELECT COUNT(*) AS total FROM stay " +
                 "WHERE shift_id = ? AND status = 'Checked-out'";

    try(Connection conn = connectDB();
        PreparedStatement pst = conn.prepareStatement(sql)) {

        pst.setInt(1, shiftId);
        ResultSet rs = pst.executeQuery();

        if(rs.next()) {
            total = rs.getInt("total");
        }

    } catch(Exception e) {
        e.printStackTrace();
    }

    return total;
}
  
  public double getShiftRevenue(int shiftId) {

    double total = 0;

    String sql = "SELECT SUM(total_amount) AS total FROM stay " +
                 "WHERE shift_id = ? AND status = 'Checked-out'";

    try(Connection conn = connectDB();
        PreparedStatement pst = conn.prepareStatement(sql)) {

        pst.setInt(1, shiftId);
        ResultSet rs = pst.executeQuery();

        if(rs.next()) {
            total = rs.getDouble("total");
        }

    } catch(Exception e) {
        e.printStackTrace();
    }

    return total;
}
  

}
    
    
    

    


    

