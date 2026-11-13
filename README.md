# Croplendar: A Crop Planting Calendar & Advisor

Console-based Java application (OOP 101, BSIT-2111 Group 3). No external libraries; Java 11 or newer.

## Build and run

```
mkdir out
javac -d out *.java
java -cp out Croplendar
```

Data is saved as CSV files in a `data/` folder next to where you run the program. Delete that folder to reset to the sample data.

## Sample accounts (created on first run)

| Role   | Username | Password |
|--------|----------|----------|
| Admin  | admin    | admin123 |
| Farmer | juan     | juan123  |

New farmers can register from the login screen.

## Quick demo

1. Login as `juan`, choose **[2] Crop Recommendation**, pick a plot, rank by Profit, start a planting.
2. **[4] Calendar & Tasks** shows overdue / today / next 7 days; mark tasks done.
3. Login as `admin`, **[2] Schedule Calamity**, then as `juan` use **[7] Advance Time** to see it hit.
4. **[5] Record Harvest**, then **[6] Reports**.

## OOP map

| Concept | Where |
|---|---|
| Encapsulation | private fields + validating setters (`Plot`, `Crop`, `Harvest`, `User.checkPassword`), status only via `Plot.startPlanting/finishHarvest`, `Task.markDone` |
| Inheritance | `User` -> `Admin`, `Farmer`; `Task` -> `WateringTask`, `FertilizingTask`, `PestInspectionTask`, `HarvestTask`; `Calamity` -> `Typhoon`, `Drought`, `HeavyRain`; `Report` -> `SeasonSummaryReport`, `ProfitPerCropReport`, `PlotHistoryReport` |
| Polymorphism | `Calamity.applyEffect`, `Report.generate`, `Task.getDescription`; Strategy pattern via `RecommendationStrategy`; overloaded `Calendar.getTasks()` / `getTasks(status)` / `getTasks(plot)` |
| Abstraction | abstract `User`, `Task`, `Calamity`, `Report`; interfaces `RecommendationStrategy`, `Saveable` |
| Exceptions | `InvalidInputException`, `PlotConflictException`, `CropNotFoundException`, `PlotNotFoundException`, `DuplicateEntryException`, `AuthenticationException`, `DataFileException` |
| Collections | `ArrayList` (plots, plantings, tasks, harvests), `HashMap` (users, crops, profit per crop), `Comparator` sorting, enums |
| File handling | `DataManager` with `BufferedReader` / `BufferedWriter` in try-with-resources |

## Notes

- Crop figures in the sample database are rough estimates for demonstration; the admin can edit them.
- Calamities are simulated with preset percentage losses, not real weather data.
- Admin menu has an extra option **[4] View All Farmers & Plots** (from the proposal).

