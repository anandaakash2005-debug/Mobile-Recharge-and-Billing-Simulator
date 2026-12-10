# Mobile Recharge and Billing Simulator (PCC-CS593)

Roll No: 12130824033 | Name: Akash Mahapatra

| Layer    | Technology                  | Folder      |
|----------|-----------------------------|-------------|
| Frontend | Java Swing                  | `frontend/` |
| Backend  | Java Spring Boot (REST API) | `backend/`  |
| Database | MySQL (accessed with JDBC)  | `database/` |

## Requirements
- JDK 17 or newer
- Maven 3.8+
- MySQL 8 (running on port 3306)

## How to run (3 steps, in this order)

**1. Create the database**
Open MySQL Workbench (or the mysql command line) and run `database/schema.sql`.

**2. Start the backend**
Open `backend/src/main/resources/application.properties` and put your MySQL password.
```
cd backend
mvn spring-boot:run
```
Keep this window open. The API runs at http://localhost:8080/api

**3. Start the Swing app** (new terminal)
```
cd frontend
mvn clean package
java -jar target/recharge-frontend-1.0.jar
```
The runnable JAR is `frontend/target/recharge-frontend-1.0.jar`.

## REST endpoints
| Method | URL                         | Purpose                       |
|--------|-----------------------------|-------------------------------|
| GET    | /api/operators              | list of operators             |
| GET    | /api/plans?operator=Jio     | plans of one operator         |
| POST   | /api/recharge               | do a recharge, returns bill   |
| GET    | /api/history[?mobile=...]   | all / per-mobile transactions |

## Quick demo
- Name `Akash Mahapatra`, mobile `9876543210`, operator Jio, select a plan, coupon `SAVE10`, click **Recharge Now**.
- Open the **Transaction History** tab to see it saved in MySQL.
- Try mobile `1234567890` or an empty name to see validation errors.
- Stop the backend and click Recharge to see the "cannot reach server" message.
