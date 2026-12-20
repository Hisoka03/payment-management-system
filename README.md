# Payment Management System

University project for the Java / Spring Boot course.

Web application to register, follow and analyse payment transactions. Users log in with a role
(Administrator, Payment Manager or Standard User) and only see the pages allowed for their role.

The application does not move real money and is not connected to any bank. It only stores
transactions and their status. All the data inside is fake and is created at startup.

## Technologies

- Java 17, Spring Boot 3.5
- Spring Security (login, roles, BCrypt passwords)
- Spring Data JPA + H2 database (default) or MySQL
- Thymeleaf + Bootstrap 5 for the pages
- Maven, JUnit 5, Mockito

## Run the project

Requirement: JDK 17 or newer.

```
mvnw.cmd spring-boot:run        (Windows)
./mvnw spring-boot:run          (Linux / macOS)
```

Then open http://localhost:8081 in the browser.

The project can also be opened in IntelliJ IDEA (or Eclipse / VS Code) as a Maven project and started
with the class `PaymentManagementApplication`.

By default the H2 in-memory database is used, so the fake data is created again at each start
and the changes are lost when the application stops.

## Test accounts

| Username | Password   | Role            |
|----------|------------|-----------------|
| admin    | admin123   | Administrator   |
| manager  | manager123 | Payment Manager |
| leila    | manager123 | Payment Manager |
| amira    | user123    | Standard User   |
| youssef  | user123    | Standard User   |
| karim    | user123    | Standard User (deactivated, cannot log in) |

## Main features

| Module | What it does |
|--------|--------------|
| Users and authentication | Login / logout, create, edit and deactivate users, roles, settings (currency, payment methods) |
| Transactions | Register a transaction, view details, search and filter, edit while Pending, history |
| Status and monitoring | Pending -> Successful / Failed / Cancelled, status history, lists of pending and failed transactions |
| Dashboard and reports | Totals, amounts by status and by month, filter by date and status, CSV export |

Access by role:

| Page | Administrator | Payment Manager | Standard User |
|------|---------------|-----------------|---------------|
| Dashboard, CSV export | yes | yes | no |
| Monitoring | read only | yes | no |
| Transactions list / new | no | all transactions | own transactions |
| Change status, edit | no | yes | no |
| Users, Settings | yes | no | no |

## Run with MySQL

1. Start MySQL (for example with XAMPP or WAMP).
2. Check the user and password in `src/main/resources/application-mysql.properties`.
3. Run:

```
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=mysql
```

The database `payment_db` and the tables are created automatically. The fake data is inserted
only the first time (when the users table is empty).

## Run the tests

```
mvnw.cmd test
```

- `TransactionServiceTest`: business rules (initial status, final status, edit only when pending, own data only)
- `StatisticsServiceTest`: dashboard calculations
- `SecurityAccessTest`: login and access of each role to the pages

## REST API

A small JSON API is available with the same access rules (basic authentication):

```
curl -u manager:manager123 http://localhost:8081/api/transactions?status=PENDING
curl -u manager:manager123 http://localhost:8081/api/transactions/1
curl -u manager:manager123 http://localhost:8081/api/stats
curl -u amira:user123 http://localhost:8081/api/transactions
```

## Project structure

```
src/main/java/com/example/payment
    config/        fake data loaded at startup
    controller/    web pages and REST API
    dto/           form and filter objects
    entity/        JPA entities (User, PaymentTransaction, StatusHistory, ...)
    repository/    Spring Data JPA repositories
    security/      Spring Security configuration
    service/       business logic
src/main/resources
    templates/     Thymeleaf pages
    static/css/    style sheet
    application.properties
src/test/java      unit and security tests
```
