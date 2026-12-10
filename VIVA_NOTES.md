# Viva Notes - how to explain the project

## One-line story
"The user picks an operator and plan in the Swing app. Swing sends the request to the Spring Boot REST API,
the backend validates it, calculates GST and discount, saves it in MySQL using JDBC, and sends the bill back."

Flow: `RechargePanel` -> `ApiClient` -> `RechargeController` -> `RechargeService` -> `RechargeRepository` -> MySQL

## Where each required concept is used

| # | Concept | Where to show it |
|---|---------|------------------|
| 1 | Classes and Objects | `Plan`, `RechargeRecord`, `ApiClient`, `RechargePanel` - `new ComboPlan(...)` in `PlanRepository.mapRow` |
| 2 | Constructors and Methods | Constructors in `Plan`, `RechargeRecord`; methods like `calculateGst()` in `BillingService` |
| 3 | Encapsulation / Data hiding | `Plan` and `RechargeRecord`: private fields + public getters only |
| 4 | Inheritance | `TalktimePlan`, `DataPlan`, `ComboPlan` extend `Plan`; `RechargePanel`, `HistoryPanel` extend `BasePanel` |
| 5 | Polymorphism | `PlanRepository.mapRow()` returns `Plan`, real object differs; `plan.getBenefits()` behaves differently per plan |
| 6 | Overloading / Overriding | Overloading: `BillingService.calculateTotal(amount)` vs `(amount, coupon)`, `Validator.validate(...)` (2 versions), 2 constructors in `RechargeRecord`. Overriding: `getPlanType()`, `getBenefits()`, `ComboPlan.getSummary()` |
| 7 | Abstraction | `Plan` hides how each plan describes itself; `BasePanel.buildUI()` |
| 8 | Abstract classes / Interfaces | Abstract: `Plan`, `BasePanel`. Interface: `Billable` (implemented by `RechargeRecord`) |
| 9 | Exception handling | `InvalidInputException`, `PlanNotFoundException`, `GlobalExceptionHandler`, `ApiException`, try/catch in every SwingWorker |
| 10 | Packages / Access modifiers | `model`, `service`, `repository`, `controller`, `exception` / `api`, `ui`, `util`. private, public, protected (`BillingService.round2`) |
| 11 | Collections | `List`/`ArrayList` (plans, history, validation errors), `HashMap` (error JSON), `Map.of` (request body) |
| 12 | JDBC | `PlanRepository`, `RechargeRepository`: `DataSource`, `PreparedStatement`, `ResultSet`, try-with-resources |
| 13 | GUI | Swing: `JFrame`, `JTabbedPane`, `JTable`, `JComboBox`, `JTextField`, `JTextArea` |
| 14 | Validation + errors | `Validator` (frontend), `RechargeService.validate()` (backend), dialogs for every error |
| 15 | Frontend-backend integration | `ApiClient` uses `java.net.http.HttpClient` to call the REST API; `SwingWorker` keeps the UI responsive |

## Likely viva questions (short answers)
- **Why abstract class `Plan`?** Every plan has price/validity, but benefits are different, so each child must define its own.
- **Why validate twice?** Frontend gives quick feedback; backend is the real protection because anyone can call the API.
- **Why SwingWorker?** Network calls are slow; running them on the UI thread would freeze the window.
- **Why PreparedStatement?** Prevents SQL injection and handles types safely.
- **What is the GST rule?** 18% of plan price; coupon `SAVE10` gives 10% off the price. Total = price + GST - discount.
- **Foreign key?** `recharges.plan_id` references `plans.id`.
