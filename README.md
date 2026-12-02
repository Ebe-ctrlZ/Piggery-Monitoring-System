# 🐷 Piggery Pro – Farm & Feeds Management System

A modern Java desktop application designed to help hog raisers manage pig batches, monitor feeds inventory, track farm expenses, and generate farm reports.

Built using **Java Swing**, Piggery Pro features a graphical user interface with a green-themed design, interactive dashboard, inventory tables, search and filtering tools, and animated interface components.

---

## 📌 1. Project Description

**Piggery Pro – Farm & Feeds Management System** is a desktop-based management application developed using Java and Object-Oriented Programming (OOP).

The application provides a centralized platform for organizing pig batches, recording feeds inventory, monitoring farm expenses, calculating production costs, and generating farm reports.

It also includes user registration, authentication, activity history, batch computation, and CSV report export.

The system aims to simplify common piggery management activities through an organized, user-friendly desktop application.

## ⚠️ 2. Problem Being Addressed

Managing a piggery business involves monitoring pig populations, recording feeds purchases, tracking expenses, and calculating production costs.

When these activities are handled manually, several problems may occur:

- Difficulty organizing and monitoring pig batch records.
- Inaccurate or inconsistent recording of feeds inventory.
- Difficulty tracking total farm expenses.
- Time-consuming calculation of pig and feeds costs.
- Lack of centralized records and organized reports.
- Difficulty identifying feeds inventory with low stock.

Piggery Pro addresses these problems by providing a computerized system that organizes farm information and automates basic calculations and reporting.

## 🎯 3. Project Objectives

### General Objective

To develop a Java-based Farm and Feeds Management System that helps hog raisers organize pig batches, monitor feeds inventory, track expenses, and generate farm reports efficiently.

### Specific Objectives

1. To develop a user authentication system with registration and login functionality.
2. To provide a dashboard displaying important farm statistics.
3. To manage pig batch records, including pig population, prices, and batch information.
4. To organize and monitor feeds inventory records.
5. To provide low-stock alerts for feeds inventory.
6. To automate the computation of pig costs, feeds expenses, and overall batch expenses.
7. To monitor and summarize farm expenses.
8. To generate farm and financial reports.
9. To demonstrate the practical implementation of Object-Oriented Programming concepts in Java.

## 👥 4. Target Users

The application is primarily designed for:

- **Hog Raisers** – Individuals managing pig batches and daily farm operations.
- **Farm Owners** – Individuals monitoring farm expenses, inventory, and overall operations.
- **Farm Administrators** – Users responsible for managing records and monitoring farm information.
- **Small-Scale Piggery Businesses** – Businesses that need a simple computerized system for organizing farm records.

## ✨ 5. Main Features

### 🔐 5.1 User Authentication
- User registration and login.
- Username validation to prevent duplicate accounts.
- Password validation.
- Account roles and administrator privileges.
- Account-specific inventory management.

### 📊 5.2 Dashboard
- Displays important farm statistics.
- Shows total pig batches and pig population.
- Displays feeds inventory quantities and expenses.
- Provides visual summaries of farm information.
- Includes animated dashboard cards and visual indicators.

### 🐖 5.3 Pig Batch Management
- Add new pig batches.
- Record batch name, pig count, price per pig, and financer.
- Automatically calculate total pig costs.
- Assign batch statuses, such as Active, Growing, Finishing, and Completed.
- Search and filter batch records.
- Edit existing batch information.
- Delete selected batches.

### 🌾 5.4 Feeds Inventory Management
- Add feeds to an existing pig batch.
- Record feed name, variety, price, quantity, and date.
- Choose from standard feed varieties:
  - Pre-Starter
  - Starter
  - Grower
  - Finisher
  - Breeder
  - Custom variety
- Search and filter feeds records.
- View feeds according to selected batches.
- Automatically calculate feeds subtotals.

### ⚠️ 5.5 Low-Stock Monitoring
- Monitor feeds inventory quantities.
- Identify feeds with low stock.
- Display alerts when recorded stock reaches the low-stock threshold of 5 units or below.

### 🧮 5.6 Batch Computation
- Calculate total pig expenses.
- Calculate total feeds expenses.
- Display feeds usage by variety.
- Compute total batch expenses.
- Calculate feed cost per pig.
- Calculate overall cost per pig.

### 💰 5.7 Expenses Management
- Display pig stock expenses.
- Display feeds inventory expenses.
- Calculate combined farm expenses.
- Show average cost per pig.
- Search expense records.

### 📑 5.8 Reports and Analytics
- Generate an executive farm and financial report.
- Display population and inventory summaries.
- Show financial and expense information.
- Summarize feeds consumption by variety.
- Display batch information and financers.
- Visualize selected report values using progress bars.
- Export reports as CSV files.

### 👤 5.9 Users and Activity History
- Display registered user accounts.
- Show usernames and account roles.
- Display the currently signed-in user.
- Record account-related activities.
- View activity history associated with the account.

## 🛠️ 6. Technologies Used

| Technology | Purpose |
|---|---|
| Java | Main programming language |
| Java Swing | Graphical user interface |
| AWT | Graphics, colors, fonts, and interface components |
| ArrayList | Stores accounts, batches, inventory, and history |
| LinkedHashMap | Organizes inventory summaries |
| Java Time API | Handles dates using `LocalDate` and `DateTimeFormatter` |
| File I/O | Exports reports into CSV files |
| Exception Handling | Handles invalid inputs and application errors |

## 🧠 7. Object-Oriented Programming (OOP) Concepts Demonstrated

The application demonstrates the four fundamental principles of Object-Oriented Programming.

| OOP Concept | Implementation |
|---|---|
| Encapsulation | Private attributes and public getter/setter methods |
| Abstraction | Abstract `Person` class |
| Inheritance | `HogRaiser` extends `Person` |
| Polymorphism | Method overriding through `summaryText()` |

### Main Classes

| Class | Description |
|---|---|
| `PiggeryProApp` | Application entry point |
| `Person` | Abstract class containing common person information |
| `HogRaiser` | Handles user information, roles, and authentication |
| `Batch` | Stores pig batch information and calculates pig costs |
| `FeedsInventory` | Stores feeds inventory records |
| `FarmService` | Handles farm operations, validation, computations, and reports |
| `InvalidInputException` | Custom exception for invalid input |
| `AppTheme` | Defines application colors, fonts, and styles |
| `FancyButton` | Custom button with hover animation |
| `KpiCard` | Displays animated dashboard statistics |
| `RingGaugePanel` | Displays animated progress indicators |
| `ExpenseTrendPanel` | Displays visual expense information |

## 📸 8. Sample Application Screenshots

The following screenshots show the actual graphical user interface of Piggery Pro.

### 8.1 Login Screen
![Login Screen](Image/login.png)

### 8.2 Main Dashboard
![Dashboard](Image/dashboard.png)

### 8.3 Pig Batch Management
![Pig Batch Management](OOP/Image/pig_batches.png)

### 8.4 Feeds Inventory
![Feeds Inventory](OOP/Image/feeds_inventory.png)

### 8.5 Feeds Computation
![Feeds Computation](OOP/Image/feeds_computation.png)

### 8.6 Expenses Management
![Expenses Management](OOP/Image/expenses.png)

### 8.7 Reports and Analytics
![Reports and Analytics](OOP/Image/report_chart.png)

### 8.8 User Accounts
![User Accounts](OOP/Image/user_account.png)

### 8.9 Activity History
![Activity History](OOP/Image/activity_history.png)

## ⚙️ 9. Instructions for Running the Program

### Prerequisites

Before running the application, make sure you have:

- Java Development Kit (JDK) installed.
- Visual Studio Code or another Java-compatible IDE.
- Java Extension Pack (recommended for VS Code).

### Step 1: Clone the Repository

Open your terminal and execute:

```bash
git clone https://github.com/your-username/piggery-pro.git
```

### Step 2: Open the Project Folder

Open the downloaded `OOP` folder using Visual Studio Code.

### Step 3: Compile the Application

Open the integrated terminal and execute:

```bash
javac PiggeryProApp.java
```

### Step 4: Run the Application

Execute the following command:

```bash
java PiggeryProApp
```

The Piggery Pro login window should appear after successful execution.

### Default Login Credentials

The application includes a predefined administrator account.

| Field | Credentials |
|---|---|
| Full Name | System Admin |
| Username | `admin` |
| Password | `1234` |
| Role | Farm Administrator |

Users can also register their own accounts through the registration interface.

## 📁 10. Project Structure

```text
OOP/
│
├── Image/
│   ├── activity_history.png
│   ├── dashboard.png
│   ├── expenses.png
│   ├── feeds_computation.png
│   ├── feeds_inventory.png
│   ├── login.png
│   ├── pig_batches.png
│   ├── report_chart.png
│   └── user_account.png
│
├── PiggeryProApp.java
│
└── README.md
```

**Note:** The screenshot paths use `Image/` with a capital `I`. GitHub file paths are case-sensitive, so maintain the exact folder name and image filenames.

## ⚠️ 11. Known Limitations

The current implementation has the following limitations:

- Application records are stored temporarily in memory using Java collections.
- Data is not automatically saved to a database or permanent storage.
- Exporting reports to CSV is supported, but this does not provide full application data persistence.
- Account and inventory information may be lost when the application closes.
- Passwords are stored as plain text in the current implementation.
- The application is designed primarily for desktop use.

## 🚀 12. Future Improvements

The following enhancements may be implemented in future versions:

- Integrate MySQL or another database.
- Implement permanent data storage.
- Improve account and password security through password hashing.
- Add more detailed inventory monitoring.
- Add additional financial charts and analytics.
- Implement backup and restore functionality.
- Improve report generation and printing options.
- Add more advanced farm management features.

## 👨‍💻 13. Team Members and Roles

| Team Member | Assigned Role |
|---|---|
| Malabanan, Richmond T. | Design Lead |
| Marquez, Kym Azenith B. | Documentation |
| Pagkalinawan, Kerix | Team Leader |
| Roculan, Ebenezer Joshua P. | Leaf Programmer |

*Note: Replace the role assignments with the actual responsibilities of each team member.*

## 🤝 14. Project Contributors

The following members contributed to the development of Piggery Pro.

| Member | GitHub Account |
|---|---|
| Malabanan, Richmond | `@github-username` |
| Marquez, Kym Azenith B. | `@kymm1589` |
| Pagkalinawan, Kerix | `@buankerix401-cmd` |
| Roculan, Ebenezer | `@Ebe-ctrlZ` |

---

<p align="center">
  <strong>🐷 PIGGERY PRO – FARM & FEEDS MANAGEMENT SYSTEM</strong>
  <br>
  Developed using Java Swing
  <br>
  <em>An Academic Object-Oriented Programming Project</em>
</p>
