# Bank Management System (Java Swing + Servlet Web App)

A classroom Bank Management System with two parts: (1) the original Java Swing desktop client and (2) a separate Jakarta Servlet 6 web module. Both use MySQL, JDBC, and parameterized SQL. The assessment extensions are documented separately so they can be demonstrated without mixing the legacy Swing schema with the web assessment schema.

> **Assessment note:** The supplied rubric labels its first category “Java GUI Based Projects” but lists “Servlet Implementation” as its 10-mark criterion. This repository therefore retains the Swing GUI and also includes the Servlet module, so the evaluator can inspect both. Confirm with your instructor whether “Servlet Implementation” is intentional for the GUI category.

## Project structure

```text
Bank-Management-System/
├── src/                         # Java Swing desktop application + assessment classes
├── lib/                         # JDBC and JCalendar libraries for the legacy desktop app
├── legacy-bankSystem-schema.sql # Legacy Swing database schema
├── web-module/                  # Jakarta Servlet 6 web application (Maven WAR)
│   ├── pom.xml
│   └── src/main/...
├── README_ASSESSMENT.md         # Detailed code evidence and desktop demo instructions
├── CONTRIBUTING.md              # Collaboration workflow
└── docs/TEAM_COLLABORATION.md  # Fill in real team contribution evidence
```

## Requirements

- JDK 17 or newer
- IntelliJ IDEA (Community or Ultimate)
- MySQL 8+
- For the web module: Maven 3.8+ and Apache Tomcat 10.1+

## Run the desktop Swing application

1. Open this project folder in IntelliJ IDEA.
2. Mark `src` as **Sources Root**.
3. Add the JARs in `lib/` as project libraries.
4. Run `legacy-bankSystem-schema.sql` in MySQL Workbench.
5. Set `BANK_DB_USER`, `BANK_DB_PASSWORD`, and optionally `BANK_LEGACY_DB_URL` in the Run Configuration. The default legacy URL is `jdbc:mysql://localhost:3306/bankSystem`.
6. Run `bank.management.system.Login` (or `bank.management.system.main_Class` if your demonstration starts from the main menu).

## Run the Servlet web application

See [`web-module/README.md`](web-module/README.md) for the full MySQL, demo-account, Maven build, and Tomcat deployment steps. The web module uses its own `bank_assessment` schema and `BANK_ASSESSMENT_DB_URL` (default `jdbc:mysql://localhost:3306/bank_assessment`). Do not put local database passwords in source files or GitHub.

From `web-module/`, build and run unit tests with:

```bash
mvn clean test
mvn package
```

Deploy `web-module/target/bank-web.war` to Tomcat 10.1+ and visit `http://localhost:8080/bank-web/login.jsp`.

## Assessment rubric coverage

| Rubric item | Project evidence | Suggested demonstration |
|---|---|---|
| GUI category: Servlet implementation (10) | `web-module/src/main/java/edu/bank/web/` — servlet lifecycle methods, `doGet`/`doPost`, request/form handling, sessions | Sign in, perform a transaction, inspect Tomcat lifecycle logs, sign out, and attempt a protected URL |
| GUI category: Code quality & execution (5) | Swing screens and service/DAO/model separation; `PreparedStatement`; try-with-resources; desktop smoke test | Run the desktop app and `AssessmentSelfTest`; explain model/service/DAO responsibilities |
| GUI category: Innovation / extra effort (2) | Responsive web dashboard, recent activity, CSRF tokens, customer-scoped CSV statement export | Export a statement and show the downloaded CSV |
| Web category: Code quality & testing (10) | Servlet separation, validation, parameterized SQL, transaction rollback, password hashing; JUnit tests in `web-module/src/test` | Run `mvn clean test`; demonstrate valid/invalid deposits and withdrawals, insufficient-balance rejection, and account-scoped export |
| Web category: Teamwork & collaboration (5) | GitHub contribution workflow in `CONTRIBUTING.md`; fillable evidence record in `docs/TEAM_COLLABORATION.md` | Show actual member commits, pull requests, issues, reviews, and task ownership. Do not invent contributions. |
| Web category: Innovation / extra effort (2) | CSV statement export, recent transactions, flash notices, CSRF protection | Demonstrate the features on the running web app |

## Database separation

- `legacy-bankSystem-schema.sql` is for the original Swing application.
- `web-module/src/main/resources/schema.sql` creates the separate `bank_assessment` database for the assessment DAO and Servlet module.
- These schemas are not automatically synchronized. Use throwaway demonstration data only.

## Security and limitations

This is an educational project, not production banking software. It is not suitable for real customer information or real money. Configure credentials using environment variables. Never commit passwords, production data, or private keys. The web module requires MySQL and Tomcat to be configured locally; a source-code build alone does not prove deployment against your own database.

## Useful assessment documents

- [`README_ASSESSMENT.md`](README_ASSESSMENT.md) — detailed desktop/OOP/JDBC evidence and viva checklist
- [`web-module/README.md`](web-module/README.md) — Servlet setup and web demo checklist
- [`docs/TEAM_COLLABORATION.md`](docs/TEAM_COLLABORATION.md) — genuine teamwork evidence record
