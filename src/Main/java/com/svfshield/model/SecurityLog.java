
package com.svfshield.model;

public class SecurityLog {

    private int id;
    private String username;
    private String eventType;
    private String ipAddress;
    private String status;

    public SecurityLog(String username,
                       String eventType,
                       String ipAddress,
                       String status) {

        this.username = username;
        this.eventType = eventType;
        this.ipAddress = ipAddress;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEventType() {
        return eventType;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public String getStatus() {
        return status;
    }

    public void setId(int id) {
        this.id = id;
    }
}
