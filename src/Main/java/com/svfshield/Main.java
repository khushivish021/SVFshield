
package com.svfshield;

import com.svfshield.dao.UserDAO;
import com.svfshield.dao.SecurityLogDAO;
import com.svfshield.model.User;
import com.svfshield.model.SecurityLog;
import com.svfshield.server.Dashboard;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        UserDAO userDAO = new UserDAO();
        SecurityLogDAO logDAO = new SecurityLogDAO();

        System.out.println("===== SVFShield Login =====");

        System.out.print("Enter Username: ");
        String username = sc.nextLine();

        System.out.print("Enter Password: ");
        String password = sc.nextLine();

        // Check Login
        User user = userDAO.login(username, password);

        if (user != null) {

            System.out.println("\nLogin Successful!");
            System.out.println("Welcome: " + user.getUsername());
            System.out.println("Role: " + user.getRole());

            // Save Successful Login
            SecurityLog log = new SecurityLog(
                    username,
                    "LOGIN",
                    "UNKNOWN",
                    "SUCCESS"
            );

            logDAO.saveLog(log);

            // Open Dashboard
            Dashboard dashboard = new Dashboard();
            dashboard.showDashboard(sc);

        } else {

            System.out.println("\nInvalid Username or Password!");

            // Save Failed Login
            SecurityLog log = new SecurityLog(
                    username,
                    "LOGIN",
                    "UNKNOWN",
                    "FAILED"
            );

            logDAO.saveLog(log);
        }

        sc.close();
        System.out.println("SVFShield Application Closed.");
    }
}
