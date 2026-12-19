package com.svfshield.dao;

import com.svfshield.db.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DashboardDAO {

    public int getTotalLogs() {
        return getCount("SELECT COUNT(*) FROM security_logs");
    }

    public int getSuccessfulLogins() {
        return getCount(
                "SELECT COUNT(*) FROM security_logs WHERE status = 'SUCCESS'"
        );
    }

    public int getFailedLogins() {
        return getCount(
                "SELECT COUNT(*) FROM security_logs WHERE status = 'FAILED'"
        );
    }

    private int getCount(String sql) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            System.out.println("Dashboard Count Error: " + e.getMessage());
        }

        return 0;
    }

    public List<Map<String, String>> getRecentLogs() {
        List<Map<String, String>> logs = new ArrayList<>();

        String sql = "SELECT username, event_type, ip_address, status, event_time "
                + "FROM security_logs ORDER BY event_time DESC LIMIT 10";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, String> log = new HashMap<>();

                log.put("username", rs.getString("username"));
                log.put("eventType", rs.getString("event_type"));
                log.put("ipAddress", rs.getString("ip_address"));
                log.put("status", rs.getString("status"));
                log.put("time", String.valueOf(rs.getTimestamp("event_time")));

                logs.add(log);
            }

        } catch (Exception e) {
            System.out.println("Recent Logs Error: " + e.getMessage());
        }

        return logs;
    }

    public List<Map<String, String>> getEventTypeCounts() {
        List<Map<String, String>> events = new ArrayList<>();

        String sql = "SELECT event_type, COUNT(*) AS total "
                + "FROM security_logs "
                + "GROUP BY event_type ORDER BY total DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, String> event = new HashMap<>();

                event.put("eventType", rs.getString("event_type"));
                event.put("count", String.valueOf(rs.getInt("total")));

                events.add(event);
            }

        } catch (Exception e) {
            System.out.println("Event Distribution Error: " + e.getMessage());
        }

        return events;
    }
}