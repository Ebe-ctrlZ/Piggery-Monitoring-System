# 🐷 Piggery Pro – Farm & Feeds Management System

A modern Java desktop application designed to help hog raisers manage pig batches, monitor feeds inventory, track farm expenses, and generate farm reports.

Built using **Java Swing**, Piggery Pro features a graphical user interface with a green-themed design, interactive dashboard, inventory tables, search and filtering tools, and animated interface components.

---

## 📌 1. Project Description

**Piggery Pro – Farm & Feeds Management System** is a desktop-based management application developed using Java and Object-Oriented Programming (OOP).

The application provides a centralized platform for organizing pig batches, recording feeds inventory, monitoring farm expenses, calculating production costs, and generating farm reports.

It also includes account registration, user authentication, activity history, batch computation, and CSV report export.

The system demonstrates the practical application of Java programming, OOP principles, exception handling, Java Collections, and graphical user interface development.

---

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

---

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
9. To demonstrate the practical implementation of Object-Oriented Programming and Exception Handling in Java.

---

## 👥 4. Target Users

The application is primarily designed for:

- **Hog Raisers** – Individuals managing pig batches and daily farm operations.
- **Farm Owners** – Individuals monitoring farm expenses, inventory, and overall operations.
- **Farm Administrators** – Users responsible for managing records and monitoring farm information.
- **Small-Scale Piggery Businesses** – Businesses that need a simple computerized system for organizing farm records.

---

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

---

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
| Java Event Handling | Handles user interactions and interface events |

---

## 🧠 7. Object-Oriented Programming (OOP) Concepts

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

---

## 💻 8. Source Code Implementation

This section presents selected source code implementations from Piggery Pro, demonstrating the practical application of Object-Oriented Programming and Exception Handling in Java.

### 8.1 Custom Exception Handling

The application implements a custom exception named `InvalidInputException` to handle invalid user inputs and application errors.

**Custom Exception Class**

```java
class InvalidInputException extends Exception {

    public InvalidInputException(String message) {
        super(message);
    }
}
```

**Explanation:**

- `extends Exception` makes this a custom checked exception.
- The constructor accepts an error message.
- `super(message)` passes the message to Java's Exception class.
- The custom exception is used by the application to communicate validation errors.

### 8.2 Try-Catch Implementation

The application uses `try-catch` blocks to handle invalid numerical and date inputs.

**Example 1: Handling Invalid Integer Input**

```java
public int parseIntStrict(String raw, String fieldLabel)
        throws InvalidInputException {

    String s = raw == null ? "" : raw.trim();

    try {
        return Integer.parseInt(s);

    } catch (NumberFormatException ex) {
        throw new InvalidInputException(
            fieldLabel + " must be a valid whole number."
        );
    }
}
```

**Explanation:**

- `Integer.parseInt()` converts a String into an integer.
- `try` attempts to perform the conversion.
- `catch` handles a `NumberFormatException` if the input is invalid.
- `throw` creates a custom exception with a readable error message.

**Example 2: Handling Invalid Decimal Input**

```java
public double parseDoubleStrict(String raw, String fieldLabel)
        throws InvalidInputException {

    String s = raw == null ? "" : raw.trim();

    try {
        double val = Double.parseDouble(s);

        if (Double.isNaN(val) || Double.isInfinite(val)) {
            throw new InvalidInputException(
                fieldLabel + " must be a valid number."
            );
        }

        return val;

    } catch (NumberFormatException ex) {
        throw new InvalidInputException(
            fieldLabel + " must be a valid number."
        );
    }
}
```

**Explanation:**

- `Double.parseDouble()` converts text into a decimal number.
- The program checks whether the value is a valid finite number.
- Invalid numerical input is handled through exception handling.

**Example 3: Handling Invalid Date Input**

```java
public LocalDate parseDateStrict(String raw)
        throws InvalidInputException {

    String s = raw == null ? "" : raw.trim();

    try {
        return LocalDate.parse(s, DATE_FMT);

    } catch (DateTimeParseException ex) {
        throw new InvalidInputException(
            "Invalid date '" + s +
            "'. Use format MM/dd/yyyy."
        );
    }
}
```

**Explanation:**

- `LocalDate.parse()` converts a String into a date.
- `DateTimeParseException` handles invalid date formats.
- The application displays the required date format to the user.

### 8.3 Exception Handling in User Authentication

The login and registration processes use custom exception handling to validate account information.

**Example: Login Error Handling**

```java
private void performLogin() {

    txtLoginUser.setInvalid(false);
    txtLoginPass.setInvalid(false);

    try {
        HogRaiser logged = service.login(
            txtLoginUser.getText(),
            new String(txtLoginPass.getPassword())
        );

        failedLoginAttempts = 0;
        activeRaiser = logged;

        enterMainApplication(
            PAGE_DASHBOARD, true, false
        );

    } catch (InvalidInputException ex) {

        failedLoginAttempts++;

        txtLoginUser.setInvalid(true);
        txtLoginPass.setInvalid(true);

        authCard.triggerShake();

        int remaining = Math.max(
            0,
            MAX_LOGIN_ATTEMPTS - failedLoginAttempts
        );

        lblLoginStatusBanner.setText(
            ex.getMessage() +
            (remaining > 0
                ? " (" + remaining + " attempt(s) left)"
                : "")
        );
    }
}
```

**Explanation:**

- The `try` block attempts to authenticate the user.
- If the credentials are invalid, `InvalidInputException` is caught.
- The login fields are marked invalid.
- The application displays an error message.
- Failed login attempts are counted.

### 8.4 Exception Handling in Registration

```java
private void performSignup() {

    txtSignupName.setInvalid(false);
    txtSignupUser.setInvalid(false);
    txtSignupPass.setInvalid(false);

    try {
        HogRaiser created = service.registerAccount(
            txtSignupName.getText(),
            txtSignupUser.getText(),
            new String(txtSignupPass.getPassword())
        );

        activeRaiser = created;

        enterMainApplication(
            PAGE_DASHBOARD, true, true
        );

    } catch (InvalidInputException ex) {

        txtSignupName.setInvalid(true);
        txtSignupUser.setInvalid(true);
        txtSignupPass.setInvalid(true);

        authCard.triggerShake();

        JOptionPane.showMessageDialog(
            this,
            ex.getMessage(),
            "Registration Error",
            JOptionPane.WARNING_MESSAGE
        );
    }
}
```

**Explanation:**

- The program validates the registration information.
- Duplicate usernames and invalid account details are handled.
- `JOptionPane` displays a warning message.
- Invalid information is prevented from completing the registration process.

### 8.5 Exception Handling in Batch Management

```java
private void saveBatch() {

    txtBatchName.setInvalid(false);
    txtPigCount.setInvalid(false);
    txtPigPrice.setInvalid(false);

    try {
        String name = txtBatchName.getText().trim();
        String count = txtPigCount.getText().trim();
        String price = txtPigPrice.getText().trim();

        String financer = txtFinancer.getText().trim();
        String status = String.valueOf(
            cmbBatchStatus.getSelectedItem()
        );

        if (editingBatch != null) {

            service.updateBatch(
                activeRaiser,
                editingBatch,
                name,
                count,
                price,
                financer,
                status
            );

        } else {

            Batch created = service.addBatch(
                activeRaiser,
                name,
                count,
                price,
                financer,
                status
            );
        }

        clearBatchForm();
        refreshAllViews();

    } catch (InvalidInputException ex) {

        txtPigCount.setInvalid(true);
        txtPigPrice.setInvalid(true);

        lblBatchFormFeedback.setText(ex.getMessage());

        showToast(ex.getMessage(), true);
    }
}
```

**Explanation:**

- The application validates batch information before saving.
- Invalid pig counts and prices are handled.
- The catch block displays an error message instead of allowing the invalid operation to complete.

### 8.6 Exception Handling in CSV File Export

```java
private void exportReportCsv() {

    JFileChooser chooser = new JFileChooser();

    chooser.setSelectedFile(
        new File("piggery-pro-report.csv")
    );

    if (chooser.showSaveDialog(this)
            == JFileChooser.APPROVE_OPTION) {

        try {
            service.exportReportCsv(
                activeRaiser,
                chooser.getSelectedFile()
            );

            showToast(
                "Exported CSV report successfully",
                false
            );

        } catch (IOException ex) {

            showToast(
                "Export failed: " + ex.getMessage(),
                true
            );
        }
    }
}
```

**Explanation:**

- `JFileChooser` allows the user to select a save location.
- The `try` block attempts to export the report.
- `IOException` handles file-related errors.
- The application displays whether the export succeeded or failed.

### 8.7 Exception Handling Concepts Summary

| Concept | Implementation |
|---|---|
| `try` | Contains code that may produce an exception |
| `catch` | Handles exceptions when they occur |
| `throw` | Creates and throws an exception |
| `throws` | Declares exceptions that a method may pass to its caller |
| Custom Exception | `InvalidInputException` |
| Built-in Exceptions | `NumberFormatException`, `DateTimeParseException`, `IOException`, `IllegalArgumentException` |

---

### 8.8 Object-Oriented Programming Implementation

The following examples demonstrate the actual OOP structure used in Piggery Pro.

#### A. Encapsulation

Encapsulation protects the data of an object by using private attributes and public methods to access information.

**Example: Batch Class**

```java
class Batch {

    private String batchName;
    private int pigCount;
    private double pigPrice;
    private double totalPigCost;
    private String financer;

    public String getBatchName() {
        return batchName;
    }

    public int getPigCount() {
        return pigCount;
    }

    public double getPigPrice() {
        return pigPrice;
    }

    public double getTotalPigCost() {
        return totalPigCost;
    }

    public String getFinancer() {
        return financer;
    }
}
```

**Explanation:**

- Attributes are declared `private`.
- Other classes cannot directly access these fields.
- Public getter methods provide controlled access to object information.
- This helps protect the data stored in each batch.

#### B. Abstraction

Abstraction hides implementation details and defines common characteristics and behaviors.

**Example: Person Abstract Class**

```java
abstract class Person {

    private String name;

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    abstract String summaryText();
}
```

**Explanation:**

- `Person` is declared as an abstract class.
- It contains common information shared by person-related objects.
- The abstract `summaryText()` method requires subclasses to provide their own implementation.
- An abstract class cannot be instantiated directly.

#### C. Inheritance

Inheritance allows one class to acquire the properties and methods of another class.

**Example: HogRaiser Class**

```java
class HogRaiser extends Person {

    private final String role;
    private final String username;
    private final String password;
    private final boolean adminPrivileges;

    @Override
    String summaryText() {
        return getName() + " • " + role;
    }
}
```

**Explanation:**

- `HogRaiser` inherits from the abstract `Person` class.
- It can use inherited methods such as `getName()`.
- It contains additional properties related to user accounts and administrator privileges.

#### D. Polymorphism

Polymorphism allows a subclass to provide its own implementation of a method inherited from its parent class.

**Example: Method Overriding**

```java
abstract class Person {

    abstract String summaryText();
}

class HogRaiser extends Person {

    @Override
    String summaryText() {
        return getName() + " • " + role;
    }
}
```

**Explanation:**

- The `Person` class declares the abstract method `summaryText()`.
- The `HogRaiser` class overrides that method.
- The method provides a user-specific summary containing the person's name and role.
- This demonstrates runtime polymorphism through method overriding when the method is invoked through a parent-class reference.

### 8.9 OOP Implementation Summary

| OOP Principle | Actual Class | Implementation |
|---|---|---|
| Encapsulation | `Batch` | Private attributes and public getter methods |
| Abstraction | `Person` | Abstract class and abstract method |
| Inheritance | `HogRaiser` | Extends the `Person` class |
| Polymorphism | `HogRaiser` | Overrides `summaryText()` |

### 8.10 Additional Java Programming Concepts

Aside from OOP and exception handling, Piggery Pro also demonstrates:

- **Java Collections:** Uses `ArrayList`, `LinkedHashMap`, and `List` to manage application records.
- **Date and Time API:** Uses `LocalDate` and `DateTimeFormatter` to manage dates.
- **File Handling:** Uses `FileWriter` and `PrintWriter` to export CSV reports.
- **Input Validation:** Checks user inputs before creating or updating records.
- **Java Swing Event Handling:** Uses `ActionListener` and other event listeners to respond to user interactions.
- **Method Overriding:** Uses `@Override` to customize inherited and framework methods.

---

## 📸 9. Sample Application Screenshots

The following screenshots show the actual graphical user interface of Piggery Pro.

All images are stored in the `Image` folder.

### 9.1 Login Screen

![Login Screen](OOP/Image/login.png)

### 9.2 Main Dashboard

![Dashboard](OOP/Image/dashboard.png)

### 9.3 Pig Batch Management

![Pig Batch Management](OOP/Image/pig_batches.png)

### 9.4 Feeds Inventory

![Feeds Inventory](OOP/Image/feeds_inventory.png)

### 9.5 Feeds Computation

![Feeds Computation](OOPImage/feeds_computation.png)

### 9.6 Expenses Management

![Expenses Management](OOP/Image/expenses.png)

### 9.7 Reports and Analytics

![Reports and Analytics](OOP/Image/report_chart.png)

### 9.8 User Accounts

![User Accounts](OOP/Image/user_account.png)

### 9.9 Activity History

![Activity History](OOP/Image/activity_history.png)

---

## ⚙️ 10. Instructions for Running the Program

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

---

## 📁 11. Project Structure

The project directory is organized as follows:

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

**Important:** The screenshot paths use `Image/` with a capital `I`, matching the folder name. GitHub file paths are case-sensitive, so maintain the exact capitalization and spelling.

---

## ⚠️ 12. Known Limitations

The current implementation has the following limitations:

- Application records are stored temporarily in memory using Java collections.
- Data is not automatically saved to a database or permanent storage.
- Exporting reports to CSV is supported, but this does not provide full application data persistence.
- Account and inventory information may be lost when the application closes.
- Passwords are stored as plain text in the current implementation.
- The application is designed primarily for desktop use.

---

## 🚀 13. Future Improvements

The following enhancements may be implemented in future versions:

- Integrate MySQL or another database.
- Implement permanent data storage.
- Improve account and password security through password hashing.
- Add more detailed inventory monitoring.
- Add additional financial charts and analytics.
- Implement backup and restore functionality.
- Improve report generation and printing options.
- Add more advanced farm management features.

---

## 👨‍💻 14. Team Members and Roles

| Team Member | Assigned Role |
|---|---|
| Malabanan, Richmond | To be assigned |
| Marquez, Kym Azenith B. | To be assigned |
| Pagkalinawan, Kerix | To be assigned |
| Roculan, Ebenezer | To be assigned |

*Note: Replace the role assignments with the actual responsibilities of each team member.*

---

## 🤝 15. Project Contributors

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
