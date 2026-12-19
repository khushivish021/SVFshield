
package com.svfshield.dao;

import com.svfshield.db.DBConnection;
import com.svfshield.model.SecurityLog;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class SecurityLogDAO {
    // for insert operation
    public void saveLog(SecurityLog log) {

        String sql = "INSERT INTO security_logs " +
                "(username, event_type, ip_address, status) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, log.getUsername());
            ps.setString(2, log.getEventType());
            ps.setString(3, log.getIpAddress());
            ps.setString(4, log.getStatus());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Log Inserted Successfully!");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // READ - SELECT
    public void getAllLogs() {

        String sql = "SELECT * FROM security_logs";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                System.out.println("ID: " + rs.getInt("id"));
                System.out.println("Username: " + rs.getString("username"));
                System.out.println("Event: " + rs.getString("event_type"));
                System.out.println("IP: " + rs.getString("ip_address"));
                System.out.println("Status: " + rs.getString("status"));
                System.out.println("--------------------");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // for UPDATE
    public void updateLog(int id, String newStatus) {

        String sql = "UPDATE security_logs SET status = ? WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, newStatus);
            ps.setInt(2, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Log Updated Successfully!");
            } else {
                System.out.println("Log ID Not Found!");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // for DELETE
    public void deleteLog(int id) {

        String sql = "DELETE FROM security_logs WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Log Deleted Successfully!");
            } else {
                System.out.println("Log ID Not Found!");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
