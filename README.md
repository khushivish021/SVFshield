# SVFShield – Cloud Security Monitoring Dashboard

SVFShield is a Java-based security monitoring dashboard designed to manage and monitor login activities. It records security events, stores them in a MySQL database, and displays useful security information through a web dashboard.

## Features

- User Login System
- MySQL Database Connectivity
- Security Event Logging
- Successful and Failed Login Tracking
- Total Security Logs Counter
- Recent Security Activity Table
- Login Distribution Pie Chart
- Event Distribution Pie Chart
- Royal Blue and White Dashboard Interface

## Technologies Used

- **Backend:** Java
- **Database:** MySQL
- **Database Connectivity:** JDBC
- **Frontend:** HTML, CSS, JavaScript
- **Charts:** Chart.js
- **Build Tool:** Maven
- **IDE:** IntelliJ IDEA
- **Version Control:** Git and GitHub

## Project Structure

```text
SVFShield/
├── src/
│   ├── Main/
│   │   └── java/
│   │       └── com/svfshield/
│   │           ├── dao/
│   │           ├── db/
│   │           ├── model/
│   │           └── server/
│   └── webapp/
├── pom.xml
├── .gitignore
└── README.md
```

## Database Configuration

1. Create a MySQL database named `svfshield_db`.
2. Configure the database connection using environment variables:

```text
SVFSHIELD_DB_URL=jdbc:mysql://localhost:3306/svfshield_db
SVFSHIELD_DB_USER=root
SVFSHIELD_DB_PASSWORD=your_password
```

3. Add the required database tables and columns.
4. Never upload your actual database password to GitHub.

```text
http://localhost:8080/dashboard.html
```

## Project Objective

The objective of SVFShield is to provide a simple web-based interface for monitoring login activities and viewing security event records using Java and MySQL.

## Developer

Developed as a Java, Database Management and Web Development project.

**Project Name:** SVFShield – Cloud Security Monitoring Dashboard
