# Donation Track – Community Donation Ledger with Allocation Tracking

**Donation Track** is a community donation ledger and fund allocation tracking web application built with **Core Java, Java Servlets (javax.servlet), JDBC, MySQL, Maven, and Apache Tomcat 9**.

---

## 1. Technology Stack

- **Backend**: Core Java (Java 8+), Java Servlets (`javax.servlet.http.HttpServlet`), JDBC Prepared Statements.
- **Frontend**: HTML5, CSS3 (Modern Flexbox/Grid Design System), Vanilla ES6 JavaScript (Fetch API, SPA dynamic routing).
- **Database**: MySQL 8.0+ (`givetrack_db`).
- **Build Tool**: Apache Maven (`pom.xml` configured for WAR packaging).
- **Application Server**: Apache Tomcat 9.
- **Dependencies**:
  - `javax.servlet:javax.servlet-api:4.0.1` (scope: provided)
  - `com.mysql:mysql-connector-j:8.4.0`
  - `com.google.code.gson:gson:2.10.1`

---

## 2. Key Modules & Capabilities

1. **Authentication & Role-Based Access Control (RBAC)**:
   - Filter-level session and route protection (`SecurityFilter`).
   - Supports 4 roles: `ADMIN`, `DONATION_MANAGER`, `ALLOCATION_MANAGER`, and `VIEWER`.
2. **Interactive Admin Dashboard**:
   - 100% dynamic calculations from MySQL records (Total Donations, Total Allocated, Remaining Balance, Donor/Beneficiary counts).
   - Visual allocation ratio progress bar and recent activity ledger.
3. **Donor Management**:
   - Add, edit, search, and delete donors with relational safety checks (`hasDonations`).
4. **Donation Management**:
   - Record donations with payment modes (UPI, Bank Transfer, Cash, Cheque) and purposes.
   - Dynamic tracking of remaining unallocated balance per donation.
5. **Beneficiary Management**:
   - Register individuals or causes with requirements details and relational safety checks (`hasAllocations`).
6. **Allocation Management & Over-allocation Prevention**:
   - Multi-step transactional allocation (`setAutoCommit(false)`, `FOR UPDATE` pessimistic locking).
   - Strict validation preventing allocation amounts from exceeding remaining balances.
   - Status lifecycle progression: `PENDING` &rarr; `ALLOCATED` &rarr; `FULFILLED` or `CANCELLED`.
7. **Audit Trail**:
   - Immutable audit logging for financial and entity state changes in the `audit_log` table.
8. **Reports & Ledger Summaries**:
   - Payment mode distribution, status breakdowns, top donors, and printable ledger summaries.

---

## 3. Database Setup

Ensure MySQL server is running on `localhost:3306`.

1. Open MySQL CLI or MySQL Workbench.
2. Execute the schema file:
   ```sql
   SOURCE database/schema.sql;
   ```
3. Execute the sample seed data:
   ```sql
   SOURCE database/insert_queries.sql;
   ```

### Database Connection Configuration
In [`src/main/java/com/givetrack/util/DBConnection.java`](src/main/java/com/givetrack/util/DBConnection.java), update your credentials if they differ from the default:
```java
private static final String URL = "jdbc:mysql://localhost:3306/givetrack_db?useSSL=false&serverTimezone=Asia/Kolkata";
private static final String USER = "root";
private static final String PASSWORD = "root";
```

---

## 4. Build & Deployment (Tomcat 9)

### Option A: Using Maven Command Line
In the project directory, run:
```bash
mvn clean package
```
This generates the WAR file: `target/GiveTrack.war`.

### Option B: Deploying to Apache Tomcat 9
1. Copy `target/GiveTrack.war` into your Tomcat `webapps/` folder (e.g., `C:\apache-tomcat-9.0.xx\webapps\`).
2. Start Tomcat (`bin/startup.bat` or via service manager).
3. Open your browser and navigate to:
   ```
   http://localhost:8080/GiveTrack/
   ```

---

## 5. Signing In

Enter an account email and password configured for your existing database. The login page does not prefill credentials or provide quick-fill role buttons.

---

## 6. Project Directory Structure

```
DonationTrack/
├── database/
│   ├── schema.sql                           <-- Unmodified MySQL schema
│   └── insert_queries.sql                   <-- Seed records
├── pom.xml                                  <-- Maven build file
├── README.md
├── target/
│   └── GiveTrack.war                        <-- Ready-to-deploy WAR package
└── src/main/
    ├── java/com/givetrack/
    │   ├── model/                           <-- Domain entities matching MySQL tables
    │   ├── dto/                             <-- API envelopes and DTOs
    │   ├── dao/                             <-- JDBC PreparedStatement layer
    │   ├── service/                         <-- Transactional business logic
    │   ├── servlet/                         <-- javax.servlet RESTful endpoints
    │   ├── filter/                          <-- Encoding & RBAC Security filters
    │   └── util/                            <-- Connection, JSON & Security utilities
    └── webapp/
        ├── WEB-INF/web.xml                  <-- Deployment descriptor
        ├── index.html                       <-- Modern login page
        ├── dashboard.html                   <-- Modern SPA application
        ├── css/style.css                    <-- Unified responsive design system
        └── js/
            ├── auth.js                      <-- Login authentication controller
            └── app.js                       <-- SPA controller & API client
```
