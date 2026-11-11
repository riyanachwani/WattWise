# WattWise

A Java Swing desktop app, backed by MySQL, that works like a home energy desk: read your electricity meter, see the bill before it arrives, find out which appliances are behind it, and get a plan to bring it down.

![Meter and bill](docs/screenshots/3_meter.png)

## Features

- **Meter and bill**: type the units from your meter and WattWise shows them on a seven-segment LCD, works out the bill at Rs 6.50 per unit and prints it as a bill slip. Each month keeps its latest reading, and the last six months show as a bar chart with the change from the month before.
- **Unaccounted units**: compares the meter with what your appliance list should use, so you can spot appliances you forgot or hours you underestimated.
- **Appliance load list**: pick from 18 typical appliances (air conditioner, fridge, geyser, fan and more) to fill in the wattage, set the hours a day, and see each appliance's kWh and rupees per month and its share of the total, biggest first. Remove an appliance with one confirmation.
- **Savings planner**: enter the bill you'd like to pay. A dial shows this month's bill against the target, and the plan lists which appliances to run for less time, by how much, and what each change saves. It never cuts an appliance by more than half and leaves the fridge and Wi-Fi router alone. If the cuts aren't enough, it says how many units are still left to find.
- **CSV report**: export the bill and the appliance breakdown for the month to open in a spreadsheet.
- **Accounts**: sign up and log in from one window, with a show/hide switch on passwords and an option to remember your email on this computer. Passwords are stored as salted PBKDF2 hashes, and older plain-text passwords are upgraded on the next login.
- **Older databases upgrade themselves**: on start, WattWise adds the wattage column and the monthly history table if they are missing. Old appliance entries without a wattage get a typical value from their name.
- **Clear errors**: wrong input and database problems show a plain message instead of crashing or failing silently.
- **About and contact**: how the numbers are worked out, quick wins for saving power, the founders, and copy buttons for each email and phone number.

## Design: High Voltage

The screens are drawn to look like the hardware on a wall: an energy meter, a bill slip and a switchboard.

- **Graphite** `#15181B` for the side rail and the meter housing.
- **Warm concrete** `#ECEAE4` for the background and **paper** `#FBFAF6` for sheets.
- **Signal yellow** `#FFCE1F` for anything you can press, the open page and hazard-tape details.
- **LCD green-grey** `#A9B79A` with dark segments for meter readouts.
- **Barlow Condensed** for headings and figures and **Barlow** for body text, both bundled in `src/fonts` under the SIL Open Font License.
- Sharp corners, underlined fields with small spaced-out captions, and rectangular buttons.

The screens are hand-written Swing components in `src/` (no GUI-builder forms), sharing the pieces in `Ui.java`, `SegmentDisplay.java` and `Fonts.java`.

| Log in | Sign up |
|---|---|
| ![Log in](docs/screenshots/1_login.png) | ![Sign up](docs/screenshots/2_signup.png) |
| **Appliance load** | **Savings planner** |
| ![Appliance load](docs/screenshots/4_appliances.png) | ![Savings planner](docs/screenshots/5_savings.png) |
| **About** | **Contact** |
| ![About](docs/screenshots/6_about.png) | ![Contact](docs/screenshots/7_contact.png) |

## How the numbers work

- **Bill** = meter units × Rs 6.50.
- **Appliance use per month** = watts × hours a day × 30 ÷ 1000 kWh.
- **Unaccounted** = meter units − the appliance list's total.
- **Savings plan**: starts with the appliance that uses the most energy and trims its daily hours in quarter-hour steps until the target is reached, moving on to the next appliance when it hits the half-way limit.

## Tech stack

- Java 20 or newer, Swing
- MySQL with JDBC (MySQL Connector/J 8.0.33), prepared statements throughout
- JUnit 4 and an in-memory H2 database for tests
- NetBeans / Apache Ant project

## Project structure

```
src/
├── WattWise.java              # Main class: upgrades the database, opens the log-in window
├── AuthWindow.java            # Log in and sign up
├── AppShell.java, Page.java   # Main window with the side rail and header
├── MeterPage.java, AppliancesPage.java, SavingsPage.java,
│   AboutPage.java, ContactPage.java          # Pages
├── Ui.java, SegmentDisplay.java, Fonts.java  # Look and drawing pieces
├── UserDao.java, ApplianceDao.java, BillDao.java, SchemaMigrator.java  # Database
├── BillCalculator.java, SavingsPlanner.java, ApplianceCatalog.java,
│   ReportExporter.java, Validation.java, PasswordHasher.java
├── Database.java, Session.java, Settings.java, Dialogs.java
├── fonts/                     # Barlow typefaces and their licence
└── illustrations/             # Founder avatars
test/                          # Unit, data access and page tests
database/schema.sql            # Creates the database and tables
scripts/                       # fetch-libs.sh and run-tests.sh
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

A database from an older version keeps working: WattWise adds what's missing when it starts.

### Tests

```bash
sh scripts/run-tests.sh
```

This compiles the app and runs 85 tests covering validation, password hashing, bill maths, the savings planner, the appliance catalogue, the CSV report, the database upgrade, the data access classes and the meter, appliance and savings pages.

## Authors

- **Riya Nachwani** - [github.com/riyanachwani](https://github.com/riyanachwani)
- Premveer Yadav
