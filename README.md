# Croplendar

## Project Description

Croplendar is a Java Swing desktop application that helps small-scale farmers decide **what to plant, when to plant it, and what to do afterward**. A farmer registers their plots (size, soil type, water source), gets ranked crop recommendations for a chosen planting month, and receives an automatically generated task calendar (planting, watering, fertilizing, pest inspection, harvest). Harvests are recorded to produce profit reports. An administrator maintains the crop catalog and can schedule simulated calamities. A built-in time simulator lets users advance the date to see how a season plays out.

## Problem Being Addressed

Small farmers often choose crops by habit or guesswork, ignoring how well a crop fits the season, their soil, and their water supply. Routine jobs such as watering intervals, fertilizing, and pest checks are tracked by memory or on paper, so they are easily missed. Income and costs are rarely recorded, which makes it hard to see which crops actually earn a profit. Croplendar brings crop selection, scheduling, and record-keeping into a single tool.

## Project Objectives

- Recommend suitable crops for a specific plot and planting month using a transparent scoring system.
- Generate and track a task calendar for every planting so no farm job is forgotten.
- Record harvests and compute profit per crop, per plot, and per season.
- Let an administrator manage the crop catalog (category, growing days, seasons, soils, yield, price, cost).
- Simulate the passage of time and calamities (typhoon, drought, heavy rain) to show their effect on expected yield.
- Apply object-oriented design principles in a complete, working application.

## Target Users

- **Farmers**: small-scale and backyard growers who manage their own plots and want planting guidance, reminders, and profit tracking.
- **Administrators**: agricultural staff or system managers who maintain the crop database, view reports across all farmers, and schedule calamity events.

## Main Features

**Accounts**
- Log in as a Farmer or Admin; farmers can self-register.
- Passwords are stored as SHA-256 hashes, never as plain text.

**Farmer**
- **Dashboard**: overview of the current simulated date and activity.
- **My Plots**: add, edit, and remove plots (size in hectares, soil type, water source).
- **Crop Recommendation**: ranks every crop for a plot and month, with a match score out of 100 (40 season + 40 soil + 20 water). Choose among four strategies: Best overall, Season-based, Soil-based, and Profit-based. Start a planting directly from a recommendation.
- **Calendar and Tasks**: auto-generated tasks with statuses Upcoming, Due Today, Overdue, and Completed.
- **Record Harvest**: log actual yield, price, and cost; harvest tasks are completed through this screen.
- **Reports**: season summary, profit per crop (with chart), and plot history.
- **Advance Time**: move the simulated date forward by 1 to 365 days.

**Admin**
- **Admin Home**: system overview, including all farmers and plots.
- **Crop Manager**: add, edit, and delete crops with input validation.
- Schedule calamities (Typhoon, Drought, Heavy rain) that reduce the expected yield of affected plantings.
- **Reports**: season and profit reports across all farmers.

**System**
- Data persists to CSV files and is saved when the window is closed.
- First-run sample data: an admin account, a demo farmer with three plots, and 14 starter crops.
- Custom-styled Swing interface with a consistent theme.

## Technologies Used

| Area | Technology |
|---|---|
| Language | Java (JDK 17 or newer; built and checked with JDK 21) |
| GUI | Java Swing / AWT |
| Date and time | `java.time` (`LocalDate`, `Month`) |
| Storage | CSV text files via `java.nio.file` |
| Security | `MessageDigest` (SHA-256) |
| Build | Plain `javac`, no external libraries or build tool required |

## Team Members and Roles

| Name | Role |
|---|---|
| Endaya, Gavin Yuan R. | Team Programmer |
| Malabanan, Erlane Loreign H. | Documentation |
| Penaflorida, Bea Trisha A. | Team Leader |
| Valdez, Vincent Aaron C. | Design Programmer |

## OOP Concepts Demonstrated

**Encapsulation**
- Fields are private and exposed through getters. Setters validate input and throw `InvalidInputException` (see `Crop`).
- `User` keeps the password hash private and exposes only `checkPassword()`.
- Getters return defensive copies, such as `EnumSet.copyOf` in `Crop.getMonths()`.

**Inheritance**
- `User` is extended by `Farmer` and `Admin`.
- `Crop` is extended by `Vegetable`, `Grain`, `RootCrop`, and `FruitTree`.
- `Task` is extended by `PlantingTask`, `WateringTask`, `FertilizingTask`, `PestInspectionTask`, and `HarvestTask`.
- `Calamity` is extended by `Typhoon`, `Drought`, and `HeavyRain`.
- `Planting` is extended by `PlantingRecord`, `Harvest` by `HarvestRecord`, and `Report` by `SeasonSummaryReport`, `ProfitPerCropReport`, and `PlotHistoryReport`.

**Abstraction**
- Abstract classes (`User`, `Crop`, `Task`, `Calamity`, `Report`) declare abstract methods such as `getCategory()`, `getDescription()`, `applyEffect()`, and `generate()`.
- The interfaces `RecommendationStrategy` and `Saveable` define contracts without implementation.

**Polymorphism**
- Each `Task` subclass supplies its own description and type code, and `HarvestTask` overrides `canMarkManually()`.
- Each `Calamity` subclass applies a different yield reduction through `applyEffect()`.
- Reports are generated through the common `Report.generate()` call.
- `Recommender` ranks crops through any `RecommendationStrategy` without knowing which one it is using.

**Design patterns**
- **Strategy**: `BestOverallStrategy`, `SeasonBasedStrategy`, `SoilBasedStrategy`, and `ProfitBasedStrategy` are interchangeable at runtime via `Recommender.setStrategy()`.
- **Factory**: `CropFactory.create()` builds the right `Crop` subclass from a `Category`.

**Exception handling**
- A custom exception hierarchy rooted at `AppException` / `CroplendarException`, with `InvalidInputException`, `AuthenticationException`, `DuplicateEntryException`, `PlotConflictException`, `DataFileException`, and others.
- The UI catches these exceptions and shows friendly dialogs.

**Separation of concerns**
- The code is split into `model`, `service`, `data`, `ui`, `util`, and `exception` packages.

## Instructions for Running the Program

**Requirements:** JDK 17 or newer (Swing is included in the JDK). A graphical desktop environment is needed because the app opens a window.

1. Extract the project so that `Main.java` and the folders `model/`, `service/`, `data/`, `ui/`, `util/`, and `exception/` sit in the same directory (the `src` folder).
2. Open a terminal in that directory and compile:

   ```bash
   # macOS / Linux
   mkdir -p out
   javac -d out $(find . -name "*.java")
   ```

   ```powershell
   # Windows (PowerShell)
   mkdir out
   javac -d out (Get-ChildItem -Recurse -Filter *.java).FullName
   ```

3. Run:

   ```bash
   java -cp out Main
   ```

Alternatively, open the `src` folder in an IDE (IntelliJ IDEA, Eclipse, VS Code, NetBeans) and run `Main.java`.

**First run:** a `data/` folder of CSV files is created in the directory you run the program from, and sample data is loaded. Run the program from the same directory each time so your saved data is found.

**Demo accounts**

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Farmer | `farmer` | `farmer123` |

You can also click **Register as a farmer** on the login screen to create a new account. Select the matching role in the drop-down before logging in.

**Quick walkthrough**
1. Log in as `farmer`.
2. Open **Crop Recommendation**, pick a plot and a month, and compare strategies.
3. Start a planting, then open **Calendar and Tasks**.
4. Click **Advance Time** to move forward and watch tasks become due or overdue.
5. Use **Record Harvest** once the harvest task is due, then open **Reports**.

## Sample Screenshots

| Screen | Preview |
|---|---|
| Login | ![Login](screenshots/login.png) |
| Farmer Dashboard | ![Dashboard](screenshots/dashboard.png) |
| My Plots | ![My Plots](screenshots/my-plots.png) |
| Add Plot | ![Add Plot](screenshots/add-plot.png) |
| Crop Recommendation | ![Crop Recommendation](screenshots/recommendation.png) |
| Calendar and Tasks (task list) | ![Calendar and Tasks](screenshots/calendar-tasks.png) |
| Calendar and Tasks (month grid) | ![Month grid](screenshots/calendar-grid.png) |
| Reports (profit per crop) | ![Reports](screenshots/reports-profit.png) |
| Admin Crop Manager | ![Crop Manager](screenshots/crop-manager.png) |

## Known Limitations

- Desktop only (Swing); there is no web or mobile version.
- Data is stored in local CSV files, so there is no multi-user or networked access and no database.
- Sample yield, price, and cost figures are placeholders and should be replaced with real local figures (for example, from the Department of Agriculture).
- The calendar uses a simulated date. Dates do not advance on their own and move only through **Advance Time**.
- Prices are in pesos and there is no multi-currency support.
- Calamities are simulated by the admin and are not linked to real weather data.
- Passwords use unsalted SHA-256, which is fine for a classroom project but not for production use.
- There are no automated unit tests.

## Future Improvements

- Replace CSV storage with a database such as SQLite or MySQL.
- Integrate real weather forecasts and market price data.
- Add salted password hashing (for example, bcrypt or PBKDF2).
- Add reminders and notifications, and export reports to PDF or Excel.
- Support more crop categories, varieties, and per-crop fertilizer schedules.
- Add a mobile or web version and multi-language support.
- Add unit tests for scoring, task generation, and persistence.

## Project Contributors

- Endaya, Gavin Yuan R.
- Malabanan, Erlane Loreign H.
- Penaflorida, Bea Trisha A.
- Valdez, Vincent Aaron C.
