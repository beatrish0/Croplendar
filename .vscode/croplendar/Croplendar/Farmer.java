import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** A farmer: manages plots, plants crops, follows the task calendar, records harvests. */
public class Farmer extends User {

    public Farmer(String username, String name, String passwordHash) {
        super(username, name, passwordHash);
    }

    @Override
    public String getRole() {
        return "Farmer";
    }

    @Override
    public void showMenu(AppContext ctx) {
        boolean running = true;
        while (running) {
            printDashboard(ctx);
            int choice = ctx.in.readInt("  Choose: ", 0, 7);
            try {
                switch (choice) {
                    case 1: myPlots(ctx); break;
                    case 2: recommend(ctx); break;
                    case 3: myPlantings(ctx); break;
                    case 4: calendarAndTasks(ctx); break;
                    case 5: recordHarvest(ctx); break;
                    case 6: reports(ctx); break;
                    case 7: advanceTime(ctx); break;
                    default: running = false;
                }
            } catch (CroplendarException e) {
                System.out.println("  ! " + e.getMessage());
                ctx.in.pause();
            }
        }
    }

    // ================= DASHBOARD =================
    private void printDashboard(AppContext ctx) {
        Database db = ctx.db;
        LocalDate today = db.getToday();
        System.out.println();
        System.out.println(Fmt.BAR);
        System.out.println("  CROPLENDAR  |  " + getName() + " (Farmer)");
        System.out.println("  Today: " + Fmt.longDate(today));
        System.out.println(Fmt.BAR);
        System.out.println("  ALERTS");
        List<String> alerts = buildAlerts(ctx);
        if (alerts.isEmpty()) {
            System.out.println("  No alerts.");
        }
        for (String a : alerts) {
            System.out.println("  ! " + a);
        }
        System.out.println();
        System.out.println("  ACTIVE CROPS");
        List<Planting> active = db.getActivePlantingsOf(getUsername());
        if (active.isEmpty()) {
            System.out.println("  (none - start one from Crop Recommendation)");
        }
        for (Planting p : active) {
            int day = p.getDay(today);
            System.out.println(String.format("  %-12s - %-10s Day %d/%d  [%s]", p.getPlotName(), p.getCropName(),
                    day, p.getGrowingDays(), Fmt.progress(day, p.getGrowingDays(), 10)));
        }
        System.out.println(Fmt.LINE);
        System.out.println("  [1] My Plots");
        System.out.println("  [2] Crop Recommendation");
        System.out.println("  [3] My Plantings");
        System.out.println("  [4] Calendar & Tasks");
        System.out.println("  [5] Record Harvest");
        System.out.println("  [6] Reports");
        System.out.println("  [7] Advance Time (simulation)");
        System.out.println("  [0] Logout");
        System.out.println();
    }

    private List<String> buildAlerts(AppContext ctx) {
        Database db = ctx.db;
        LocalDate today = db.getToday();
        List<String> alerts = new ArrayList<>();
        List<Planting> active = db.getActivePlantingsOf(getUsername());

        if (!active.isEmpty()) {
            List<String> plotNames = new ArrayList<>();
            for (Planting p : active) {
                plotNames.add(p.getPlotName());
            }
            for (Calamity c : db.getCalamities()) {
                if (!c.isApplied() && !c.getStartDate().isBefore(today)
                        && !c.getStartDate().isAfter(today.plusDays(7))) {
                    alerts.add(c.getName() + " expected " + Fmt.range(c.getStartDate(), c.getEndDate())
                            + " (" + String.join(", ", plotNames) + ")");
                }
            }
        }

        Calendar cal = new Calendar(db, getUsername());
        int overdue = cal.getOverdueTasks().size();
        int due = cal.getTodayTasks().size();
        if (overdue > 0 || due > 0) {
            List<String> parts = new ArrayList<>();
            if (overdue > 0) {
                parts.add(overdue + " task" + (overdue == 1 ? "" : "s") + " overdue");
            }
            if (due > 0) {
                parts.add(due + " due today");
            }
            alerts.add(String.join(", ", parts));
        }

        int m = today.getMonthValue();
        if (m >= 6 && m <= 11) {
            alerts.add("Typhoon / heavy-rain season (Jun-Nov): keep drains clear before planting.");
        } else if (m >= 3 && m <= 5) {
            alerts.add("Dry-spell season (Mar-May): plan irrigation before planting.");
        }
        return alerts;
    }

    // ================= MY PLOTS =================
    private void myPlots(AppContext ctx) {
        while (true) {
            Database db = ctx.db;
            List<Plot> plots = db.getPlotsOf(getUsername());
            System.out.println("\n--- MY PLOTS ---");
            System.out.println(" #  Name         Size    Soil   Water      Status");
            for (int i = 0; i < plots.size(); i++) {
                Plot p = plots.get(i);
                System.out.println(String.format(" %-2d %-12s %-7s %-6s %-10s %s", i + 1, p.getName(),
                        String.format("%.1f ha", p.getSizeHa()), p.getSoil(), p.getWater(), plotStatus(db, p)));
            }
            if (plots.isEmpty()) {
                System.out.println(" (no plots yet)");
            }
            System.out.println();
            String c = ctx.in.readLine(" [A] Add plot  [E] Edit  [D] Delete  [B] Back: ").toUpperCase();
            try {
                switch (c) {
                    case "A": addPlot(ctx); break;
                    case "E": editPlot(ctx); break;
                    case "D": deletePlot(ctx); break;
                    case "B": return;
                    default: throw new InvalidInputException("Wrong menu choice '" + c + "'.");
                }
            } catch (CroplendarException e) {
                System.out.println("  ! " + e.getMessage());
            }
        }
    }

    private String plotStatus(Database db, Plot p) {
        Planting pl = db.getActivePlantingOnPlot(p.getId());
        return pl == null ? "Free" : pl.getCropName() + " (Day " + pl.getDay(db.getToday()) + ")";
    }

    public void addPlot(AppContext ctx) throws CroplendarException {
        Input in = ctx.in;
        String name = in.readText("  Plot name: ");
        double size = in.readDouble("  Size in hectares (e.g. 0.5): ", 0.01);
        SoilType soil = in.readEnum("  Soil type:", SoilType.values(), null);
        WaterSource water = in.readEnum("  Water source:", WaterSource.values(), null);
        ctx.db.addPlot(new Plot(ctx.db.nextPlotId(), getUsername(), name, size, soil, water));
        System.out.println("  Plot '" + name + "' added.");
    }

    public void editPlot(AppContext ctx) throws CroplendarException {
        Input in = ctx.in;
        Plot p = pickPlot(ctx, "  Plot number to edit: ");
        System.out.println("  Editing " + p.getName() + " (press Enter to keep a value)");
        String name = in.readOptionalText("  Name [" + p.getName() + "]: ");
        if (name != null) {
            for (Plot other : ctx.db.getPlotsOf(getUsername())) {
                if (other != p && other.getName().equalsIgnoreCase(name)) {
                    throw new DuplicateEntryException("You already have a plot named '" + name + "'.");
                }
            }
            p.setName(name);
        }
        Double size = in.readOptionalDouble("  Size in ha [" + p.getSizeHa() + "]: ", 0.01);
        if (size != null) {
            p.setSizeHa(size);
        }
        p.setSoil(in.readEnum("  Soil type:", SoilType.values(), p.getSoil()));
        p.setWater(in.readEnum("  Water source:", WaterSource.values(), p.getWater()));
        System.out.println("  Plot updated.");
    }

    public void deletePlot(AppContext ctx) throws CroplendarException {
        Plot p = pickPlot(ctx, "  Plot number to delete: ");
        if (!p.isAvailable(ctx.db.getToday())) {
            throw new PlotConflictException("'" + p.getName() + "' has an active planting and cannot be deleted.");
        }
        if (ctx.in.readYesNo("  Delete '" + p.getName() + "'? (y/n): ")) {
            ctx.db.getPlots().remove(p);
            System.out.println("  Plot deleted.");
        } else {
            System.out.println("  Cancelled.");
        }
    }

    private Plot pickPlot(AppContext ctx, String prompt) throws CroplendarException {
        List<Plot> plots = ctx.db.getPlotsOf(getUsername());
        if (plots.isEmpty()) {
            throw new PlotNotFoundException("You have no plots yet. Add one first.");
        }
        String raw = ctx.in.readLine(prompt);
        int n;
        try {
            n = Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            throw new InvalidInputException("'" + raw + "' is not a valid number.");
        }
        if (n < 1 || n > plots.size()) {
            throw new PlotNotFoundException("There is no plot number " + n + ".");
        }
        return plots.get(n - 1);
    }

    // ================= RECOMMENDATION =================
    private void recommend(AppContext ctx) throws CroplendarException {
        Database db = ctx.db;
        Input in = ctx.in;
        List<Plot> plots = db.getPlotsOf(getUsername());
        if (plots.isEmpty()) {
            throw new InvalidInputException("Add a plot first (My Plots).");
        }
        System.out.println("\n--- CROP RECOMMENDATION ---");
        for (int i = 0; i < plots.size(); i++) {
            Plot p = plots.get(i);
            System.out.println(String.format("  [%d] %-12s %.1f ha, %s, %s - %s", i + 1, p.getName(), p.getSizeHa(),
                    p.getSoil(), p.getWater(), plotStatus(db, p)));
        }
        Plot plot = plots.get(in.readInt("  Choose plot: ", 1, plots.size()) - 1);

        LocalDate today = db.getToday();
        Integer m = in.readOptionalInt("  Planting month 1-12 (Enter = " + today.getMonthValue() + "): ", 1, 12);
        Month month = m == null ? today.getMonth() : Month.of(m);

        System.out.println("  Rank crops by:  [1] Season  [2] Soil  [3] Profit");
        int s = in.readInt("  Choose: ", 1, 3);
        RecommendationStrategy strategy = s == 1 ? new SeasonBasedStrategy()
                : s == 2 ? new SoilBasedStrategy() : new ProfitBasedStrategy();
        List<Crop> ranked = new Recommender(strategy).rankCrops(db.getCrops().values(), plot, month);

        System.out.println("\n--- RECOMMENDED FOR " + plot.getName().toUpperCase() + " (" + month + ", "
                + strategy.getName() + ") ---");
        if (ranked.isEmpty()) {
            System.out.println("  No suitable crops found for this plot and month.");
            in.pause();
            return;
        }
        System.out.println(" #  Crop          Match  Days  Est. profit");
        for (int i = 0; i < ranked.size(); i++) {
            Crop c = ranked.get(i);
            System.out.println(String.format(" %-2d %-13s %3.0f%%   %-4d  %s", i + 1, c.getName(),
                    c.computeMatchScore(plot, month), c.getGrowingDays(), Fmt.money(c.estimatedProfit(plot))));
        }
        String raw = in.readLine("\n Enter number to start planting, or [B] back: ");
        if (raw.equalsIgnoreCase("B") || raw.isEmpty()) {
            return;
        }
        int n = Input.parseInt(raw, 1, ranked.size());
        if (month != today.getMonth()) {
            System.out.println("  ! That was a planning view for another month. Advance time (menu 7) to "
                    + month + " before planting.");
            in.pause();
            return;
        }
        startPlanting(ctx, plot, ranked.get(n - 1));
    }

    private void startPlanting(AppContext ctx, Plot plot, Crop crop) throws CroplendarException {
        Database db = ctx.db;
        LocalDate today = db.getToday();
        if (!plot.isAvailable(today)) {
            throw new PlotConflictException("'" + plot.getName() + "' already has an active planting.");
        }
        if (!ctx.in.readYesNo("  Start planting " + crop.getName() + " on " + plot.getName() + " today? (y/n): ")) {
            System.out.println("  Cancelled.");
            return;
        }
        Planting p = new Planting(db.nextPlantingId(), getUsername(), plot.getId(), plot.getName(), crop.getId(),
                crop.getName(), today, crop.getGrowingDays(), crop.expectedYield(plot), 0,
                crop.getPricePerKg(), crop.getCostPerHa() * plot.getSizeHa(), PlantingStatus.ACTIVE);
        plot.startPlanting(p.getId());
        db.getPlantings().add(p);
        List<Task> tasks = p.generateSchedule(db);
        System.out.println("  Planting started! " + tasks.size() + " tasks scheduled. Harvest expected on "
                + Fmt.mediumDate(p.getHarvestDate()) + ".");
        ctx.in.pause();
    }

    // ================= PLANTINGS =================
    private void myPlantings(AppContext ctx) {
        Database db = ctx.db;
        List<Planting> list = db.getPlantingsOf(getUsername());
        System.out.println("\n--- MY PLANTINGS ---");
        if (list.isEmpty()) {
            System.out.println("  (no plantings yet)");
        } else {
            System.out.println(" #  Plot         Crop        Planted       Harvest due   Day      Exp. yield  Status");
            for (int i = 0; i < list.size(); i++) {
                Planting p = list.get(i);
                System.out.println(String.format(" %-2d %-12s %-11s %-13s %-13s %-8s %,7.0f kg  %s", i + 1,
                        p.getPlotName(), p.getCropName(), Fmt.shortDate(p.getStartDate()),
                        Fmt.shortDate(p.getHarvestDate()),
                        p.getDay(db.getToday()) + "/" + p.getGrowingDays(), p.getExpectedYieldKg(),
                        p.isActive() ? "Growing" : "Harvested"));
                if (p.getLostYieldKg() > 0) {
                    System.out.println(String.format("      calamity loss so far: %,.0f kg", p.getLostYieldKg()));
                }
            }
        }
        ctx.in.pause();
    }

    // ================= CALENDAR & TASKS =================
    private void calendarAndTasks(AppContext ctx) throws CroplendarException {
        Database db = ctx.db;
        List<Planting> active = db.getActivePlantingsOf(getUsername());
        if (active.isEmpty()) {
            throw new InvalidInputException("You have no active plantings, so there are no tasks yet.");
        }
        Set<String> ids = new HashSet<>();
        String title;
        boolean all = false;
        if (active.size() == 1) {
            ids.add(active.get(0).getId());
            title = active.get(0).getPlotName() + " - " + active.get(0).getCropName();
        } else {
            System.out.println();
            for (int i = 0; i < active.size(); i++) {
                System.out.println("  [" + (i + 1) + "] " + active.get(i).getPlotName() + " - "
                        + active.get(i).getCropName());
            }
            String raw = ctx.in.readLine("  Choose # or [A] all plantings: ");
            if (raw.equalsIgnoreCase("A")) {
                all = true;
                title = "All plantings";
                for (Planting p : active) {
                    ids.add(p.getId());
                }
            } else {
                Planting p = active.get(Input.parseInt(raw, 1, active.size()) - 1);
                ids.add(p.getId());
                title = p.getPlotName() + " - " + p.getCropName();
            }
        }

        Calendar cal = new Calendar(db, getUsername());
        while (true) {
            LocalDate today = db.getToday();
            List<Task> overdue = filter(cal.getOverdueTasks(), ids);
            List<Task> now = filter(cal.getTodayTasks(), ids);
            List<Task> next = filter(cal.getUpcomingTasks(7), ids);
            List<Task> shown = new ArrayList<>();

            System.out.println("\n--- TASKS (" + title + ") ---");
            printGroup(" OVERDUE", overdue, shown, all, db, true);
            printGroup(" TODAY", now, shown, all, db, false);
            printGroup(" NEXT 7 DAYS", next, shown, all, db, false);
            if (shown.isEmpty()) {
                System.out.println("  (no tasks due in the next 7 days)");
            }
            System.out.println();
            String raw = ctx.in.readLine(" Enter task number to mark DONE, or [B] back: ");
            if (raw.equalsIgnoreCase("B")) {
                return;
            }
            try {
                Task t = shown.get(Input.parseInt(raw, 1, Math.max(1, shown.size())) - 1);
                if (shown.isEmpty()) {
                    throw new InvalidInputException("There are no tasks to mark.");
                }
                if (!t.canMarkManually()) {
                    System.out.println("  ! Harvest is finished through [5] Record Harvest.");
                } else {
                    t.markDone();
                    System.out.println("  Marked done: " + t.getDescription() + " (" + Fmt.shortDate(t.getDueDate()) + ")");
                }
            } catch (CroplendarException e) {
                System.out.println("  ! " + e.getMessage());
            }
        }
    }

    private List<Task> filter(List<Task> tasks, Set<String> plantingIds) {
        List<Task> out = new ArrayList<>();
        for (Task t : tasks) {
            if (plantingIds.contains(t.getPlantingId())) {
                out.add(t);
            }
        }
        return out;
    }

    private void printGroup(String label, List<Task> tasks, List<Task> shown, boolean withPlot, Database db,
                            boolean overdue) {
        if (tasks.isEmpty()) {
            return;
        }
        System.out.println(label);
        for (Task t : tasks) {
            shown.add(t);
            String when = overdue ? "was due " + Fmt.shortDate(t.getDueDate()) : Fmt.shortDate(t.getDueDate());
            String extra = "";
            if (withPlot) {
                try {
                    extra = "  (" + db.getPlot(t.getPlotId()).getName() + ")";
                } catch (PlotNotFoundException e) {
                    extra = "";
                }
            }
            System.out.println(String.format("  %2d. [ ] %-12s %s%s", shown.size(), t.getDescription(), when, extra));
        }
    }

    // ================= HARVEST =================
    private void recordHarvest(AppContext ctx) throws CroplendarException {
        Database db = ctx.db;
        Input in = ctx.in;
        List<Planting> active = db.getActivePlantingsOf(getUsername());
        if (active.isEmpty()) {
            throw new InvalidInputException("You have no active plantings to harvest.");
        }
        System.out.println("\n--- RECORD HARVEST ---");
        for (int i = 0; i < active.size(); i++) {
            Planting p = active.get(i);
            System.out.println(String.format("  [%d] %-12s %-10s Day %d/%d", i + 1, p.getPlotName(), p.getCropName(),
                    p.getDay(db.getToday()), p.getGrowingDays()));
        }
        Planting p = active.get(in.readInt("  Choose planting: ", 1, active.size()) - 1);

        if (db.getToday().isBefore(p.getHarvestDate())) {
            System.out.println("  ! Not ready yet: harvest is due " + Fmt.mediumDate(p.getHarvestDate()) + ".");
            if (!in.readYesNo("  Harvest early anyway? (y/n): ")) {
                return;
            }
        }
        double expected = p.getExpectedYieldKg();
        Double y = in.readOptionalDouble(String.format("  Actual yield in kg (Enter = %,.0f expected): ", expected), 0);
        double yield = y == null ? expected : y;
        Double pr = in.readOptionalDouble(String.format("  Selling price per kg (Enter = P %.2f): ", p.getPricePerKg()), 0);
        double price = pr == null ? p.getPricePerKg() : pr;
        Double co = in.readOptionalDouble(String.format("  Total production cost in P (Enter = P %,.0f): ",
                p.getCostEstimate()), 0);
        double cost = co == null ? p.getCostEstimate() : co;

        Harvest h = new Harvest(db.nextHarvestId(), p.getId(), getUsername(), p.getCropId(), p.getCropName(),
                p.getPlotId(), p.getPlotName(), db.getToday(), yield, price, cost, p.getLostYieldKg() * price);
        db.getHarvests().add(h);
        p.markHarvested();
        try {
            db.getPlot(p.getPlotId()).finishHarvest();
        } catch (PlotNotFoundException e) {
            // plot no longer exists; nothing to free
        }
        db.getTasks().removeIf(t -> t.getPlantingId().equals(p.getId()) && !t.isDone() && !(t instanceof HarvestTask));
        for (Task t : db.getTasks()) {
            if (t.getPlantingId().equals(p.getId()) && t instanceof HarvestTask) {
                t.markDone();
            }
        }

        System.out.println("\n  Harvest recorded for " + p.getCropName() + " on " + p.getPlotName() + ":");
        System.out.println("   Revenue: " + Fmt.money(h.getRevenue()));
        System.out.println("   Cost:    " + Fmt.money(h.getCost()));
        System.out.println("   Profit:  " + Fmt.money(h.computeProfit()));
        double diff = h.computeProfit() - p.getEstimatedProfit();
        System.out.println(String.format("   Estimated profit was %s (%s %s).", Fmt.money(p.getEstimatedProfit()),
                diff >= 0 ? "above by" : "below by", Fmt.money(Math.abs(diff))));
        if (p.getLostYieldKg() > 0) {
            System.out.println(String.format("   Calamities cost you about %,.0f kg (%s).", p.getLostYieldKg(),
                    Fmt.money(h.getCalamityLoss())));
        }
        in.pause();
    }

    // ================= REPORTS =================
    private void reports(AppContext ctx) {
        while (true) {
            System.out.print(new SeasonSummaryReport(ctx.db, getUsername()).generate());
            System.out.print(new ProfitPerCropReport(ctx.db, getUsername()).generate());
            System.out.println();
            String c = ctx.in.readLine(" [P] Plot history  [B] Back: ").toUpperCase();
            if (c.equals("B")) {
                return;
            } else if (c.equals("P")) {
                System.out.print(new PlotHistoryReport(ctx.db, getUsername()).generate());
                ctx.in.pause();
            } else {
                System.out.println("  ! Wrong menu choice '" + c + "'.");
            }
        }
    }

    // ================= TIME =================
    private void advanceTime(AppContext ctx) throws CroplendarException {
        int n = ctx.in.readInt("  Advance how many days (1-365)? ", 1, 365);
        List<String> events = ctx.clock.advanceDays(n);
        System.out.println("  Date is now " + Fmt.longDate(ctx.db.getToday()) + ".");
        for (String e : events) {
            System.out.println("  ! " + e);
        }
        ctx.in.pause();
    }
}
