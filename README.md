# WattWise

A Java Swing desktop application, backed by MySQL, for tracking household appliance energy use, estimating electricity bills and suggesting how to cut costs.

## Overview

WattWise helps households understand where their electricity goes. Users register, record the appliances they use and how long they run, enter their meter reading to get a bill estimate, and set a target bill. The cost optimizer then points out the appliance that uses the most power and how many units need to be saved to reach the target.

## Features

- **Sign up and login**: email format and password checks, passwords stored as salted PBKDF2 hashes, and older plain-text passwords upgraded on the next login.
- **Sessions**: after login every screen works on your own account, and log out ends the session.
- **Bill calculator**: enter the units from your meter (decimals allowed) to get your bill at 6.50 per unit. Your latest reading is saved and shown next time.
- **Appliance management**: add appliances with the hours a day they run (0 to 24), and remove them with a confirmation step.
- **Cost optimizer**: loads your latest bill, takes the bill you would like to pay, tells you how many units to cut and which appliance runs the longest.
- **Clear errors**: wrong input and database problems show a plain message instead of crashing or failing silently.
- **About** and **Contact** pages.

## Design

The app uses the **Midnight and Volt** theme: a deep midnight navy (`#11182B`) for the navigation bar and headings, an electric lime (`#C5F04A`) for the main actions and the logo, and a soft off-white canvas (`#F2F4EC`) with white cards. Buttons are rounded pills, fields get a lime outline when focused, and deleting uses a red button. The theme lives in `src/Theme.java` and is applied to every screen when it opens, so the NetBeans forms keep their layout.

| Login | Bill calculator |
|---|---|
| ![Login](docs/screenshots/2_login.png) | ![Bill calculator](docs/screenshots/3_bill_calculator.png) |
| **Cost optimizer** | **About** |
| ![Cost optimizer](docs/screenshots/6_cost_optimizer.png) | ![About](docs/screenshots/7_about.png) |

## Tech stack

- Java 20 or newer, Swing (NetBeans GUI Builder forms)
- MySQL with JDBC (MySQL Connector/J 8.0.33), prepared statements throughout
- JUnit 4 and an in-memory H2 database for tests
- NetBeans / Apache Ant project

## Project structure

```
src/
├── WattWise.java         # Main class, opens the login screen
├── Signup.java, Login.java, CheckPower.java, AddAppliance.java,
│   DeleteAppliance.java, CostOptimizer.java, About.java, Contact.java  # Screens
├── UserDao.java, ApplianceDao.java, BillDao.java  # Database access
├── Database.java         # Reads connection settings
├── Validation.java, BillCalculator.java, PasswordHasher.java
├── Session.java, Navigation.java, Dialogs.java, Theme.java
└── illustrations/        # Logo and images
test/                     # Unit and data access tests
database/schema.sql       # Creates the database and tables
scripts/                  # fetch-libs.sh and run-tests.sh
```

## Getting started

### Prerequisites

- JDK 20 or newer
- Apache NetBeans (optional, the tests also run from a terminal)
- MySQL Server

### Setup

1. Clone the repository and download the libraries into `lib/`:
   ```bash
   git clone https://github.com/riyanachwani/WattWise.git
   cd WattWise
   sh scripts/fetch-libs.sh
   ```
2. Create the database: `mysql -u root -p < database/schema.sql`
3. Copy `db.properties.example` to `db.properties` and enter your MySQL user and password. You can also set `WATTWISE_DB_URL`, `WATTWISE_DB_USER` and `WATTWISE_DB_PASSWORD` instead.
4. Open the folder in NetBeans and run the project (main class `WattWise`).

If you already have a database from an older version, it keeps working: the code uses the same tables and columns.

### Tests

```bash
sh scripts/run-tests.sh
```

This compiles the app and runs 41 tests covering validation, password hashing, bill maths, settings and the data access classes.

## Authors

- **Riya Nachwani** - [github.com/riyanachwani](https://github.com/riyanachwani)
- Premveer Yadav
