# Bank Management System — Servlet Assessment Module

This is a Jakarta Servlet 6 web application for the separate `bank_assessment` database. It complements (and does not replace) the original Java Swing application.

## Rubric evidence

| Review 2 criterion | Implementation | Demonstration |
|---|---|---|
| Servlet implementation (10) | `LoginServlet`, `AccountServlet`, `TransactionServlet`, `LogoutServlet`, `StatementExportServlet`; servlet `init()`/`destroy()` lifecycle logging; `doGet()`/`doPost()`; request parameters and attributes; JSP forwarding; session authentication and 15-minute inactivity timeout | Sign in, open the dashboard, deposit/withdraw, refresh the dashboard, export the statement, then sign out. Check the Tomcat log for lifecycle messages. |
| Form handling and validation | Required fields, server-side amount/type checks, two-decimal precision, transaction limit, CSRF synchronizer tokens on login/transaction/logout forms | Submit an empty/invalid amount and a stale form token; requests are rejected. |
| Session management | Session created on successful login, old session invalidated, session ID rotated, account number stored server-side, session invalidated on logout | Try opening `/account` in a signed-out browser; it redirects to login. |
| Code quality and execution (5) | Small servlet responsibilities, `PreparedStatement`, try-with-resources, parameterized SQL, DAO/schema separation, transaction rollback, output escaping, server-side logging | Run `mvn clean test`, build the WAR and run against MySQL/Tomcat using the steps below. |
| Innovation / extra effort (2) | Customer-scoped CSV statement export, recent transaction dashboard, flash success message, CSRF protection, responsive dashboard | Use **Export full statement (CSV)** and inspect the downloaded file. |

## Requirements

- JDK 17 or newer
- Maven 3.8+
- MySQL 8+
- Apache Tomcat 10.1+ (Jakarta Servlet 6)

## Database setup

1. Start MySQL and execute `src/main/resources/schema.sql` in MySQL Workbench. It creates the isolated `bank_assessment` database and its `accounts` and `transactions` tables.
2. Set environment variables before starting Tomcat. Example for Windows PowerShell:

   ```powershell
   $env:BANK_DB_USER = "root"
   $env:BANK_DB_PASSWORD = "your-local-mysql-password"
   $env:BANK_ASSESSMENT_DB_URL = "jdbc:mysql://localhost:3306/bank_assessment"
   ```

3. Create a demo password hash. From the project root, compile/run `PasswordHashTool` through IntelliJ using the `web-module` Maven dependencies, or run the class from the IDE. Supply a throwaway password as its only argument; copy the printed PBKDF2 hash.
4. Insert a demo account in MySQL, replacing the sample values and hash:

   ```sql
   USE bank_assessment;
   INSERT INTO accounts(account_number, username, password_hash, balance)
   VALUES ('DEMO10001', 'demo', 'PASTE_GENERATED_PBKDF2_HASH_HERE', 5000.00);
   ```

   The sample credentials are the username `demo` and the throwaway password you chose when generating the hash. Do not use a real password.

## Automated tests, build and deploy

From this directory, run the unit tests first:

```bash
mvn clean test
```

The Maven test suite includes password-hash verification tests. Then package the deployable WAR:

```bash
mvn package
```

Copy `target/bank-web.war` into Tomcat's `webapps` directory and start Tomcat. Open:

`http://localhost:8080/bank-web/login.jsp`

The MySQL Connector/J dependency is packaged by Maven. The Servlet API is provided by Tomcat.

## Demo checklist

- [ ] Sign in with the demo account; inspect servlet lifecycle messages in Tomcat logs.
- [ ] Confirm the dashboard displays the current account balance and last ten transactions.
- [ ] Deposit a valid amount and confirm both the balance and transaction ledger change.
- [ ] Withdraw a valid amount; then try more than the available balance and confirm it is rejected.
- [ ] Try an invalid amount (zero, negative, more than two decimal places, or above the limit).
- [ ] Export the complete CSV statement and confirm it contains only this account's entries.
- [ ] Sign out and confirm `/account` redirects to the login page.

## Notes and limitations

This is a classroom demonstration, not production banking software. It intentionally has no public self-registration, password reset, real-money integration, or account-to-account transfer. Use throwaway data only. Keep database credentials in environment variables, never in source control. The assessment web schema is separate from the legacy Swing application's `bankSystem` schema.
