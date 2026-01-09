# WattWise

A Java Swing desktop application, backed by MySQL, for tracking household appliance energy use, estimating electricity bills and suggesting how to cut costs.

## Overview

WattWise helps households understand where their electricity goes. Users register, record the appliances they use and how long they run, enter their meter reading to get a bill estimate, and set a target bill. The cost optimizer then points out the appliance that uses the most power and how many units need to be saved to reach the target.

## Features

- **Sign up and login**: accounts stored in MySQL, with password confirmation on sign-up and duplicate email checks.
- **Bill calculator**: enter the units from your meter to calculate the total cost (at a flat rate of 6.50 per unit) and save it to your account.
- **Appliance management**: add appliances with their usage in hours, or delete them.
- **Cost optimizer**: loads your saved units and bill, takes a desired bill amount, finds your highest-consumption appliance and tells you how many units to cut to reach your target.
- **About** and **Contact** pages, with navigation between screens and logout.

## Tech stack

- Java (project configured for Java 20), Swing (NetBeans GUI Builder forms, AbsoluteLayout)
- MySQL with JDBC (MySQL Connector/J 8.0.33)
- NetBeans / Apache Ant project

## Project structure

```
src/
├── Signup.java           # Registration (main class)
├── Login.java            # Login
├── CheckPower.java       # Units to bill calculation
├── AddAppliance.java     # Add appliance and usage
├── DeleteAppliance.java  # Remove an appliance
├── CostOptimizer.java    # Target bill and saving suggestion
├── About.java            # About page
├── Contact.java          # Contact page
├── *.form                # NetBeans GUI Builder layouts
└── illustrations/        # Logo and images
build.xml                 # Ant build script
nbproject/                # NetBeans project configuration
```

## Getting started

### Prerequisites

- [JDK 20](https://www.oracle.com/java/technologies/downloads/) or newer
- [Apache NetBeans](https://netbeans.apache.org/download/index.html)
- [MySQL Server](https://dev.mysql.com/downloads/mysql/)
- [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) (8.0.33 is referenced by the project)

### Database setup

The app connects to a local database named `WattWise` (`jdbc:mysql://localhost:3306/WattWise`). Create it with the tables the code uses:

```sql
CREATE DATABASE WattWise;
USE WattWise;

CREATE TABLE signup (
  name     VARCHAR(100),
  email    VARCHAR(100) PRIMARY KEY,
  password VARCHAR(100)
);

CREATE TABLE powerconsumed (
  email       VARCHAR(100),
  name        VARCHAR(100),
  consumption DOUBLE
);

CREATE TABLE cost (
  email      VARCHAR(100),
  units      DOUBLE,
  total_cost DOUBLE
);
```

The column types above are a suggestion; the code only relies on the table and column names.

### Run

1. Clone the repository:
   ```bash
   git clone https://github.com/riyanachwani/WattWise.git
   ```
2. Open the folder in NetBeans (**File > Open Project**).
3. Add the MySQL Connector/J JAR to the project libraries (the project points to a local path for `mysql-connector-j-8.0.33.jar`, so update it under **Project Properties > Libraries**).
4. Update the MySQL username and password passed to `DriverManager.getConnection(...)` in the source files to match your local MySQL setup.
5. Run the project (main class `Signup`).

## Authors

- **Riya Nachwani** - [github.com/riyanachwani](https://github.com/riyanachwani)
- Premveer Yadav
