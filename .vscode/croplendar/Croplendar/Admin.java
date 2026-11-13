import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/** Manages the crop database, schedules calamities and views every farmer's data. */
public class Admin extends User {

    public Admin(String username, String name, String passwordHash) {
        super(username, name, passwordHash);
    }

    @Override
    public String getRole() {
        return "Admin";
    }

    @Override
    public void showMenu(AppContext ctx) {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println(Fmt.BAR);
            System.out.println("  CROPLENDAR  |  " + getName() + " (Admin)");
            System.out.println("  Today: " + Fmt.longDate(ctx.db.getToday()));
            System.out.println(Fmt.BAR);
            System.out.println("  [1] Manage Crop Database (add / edit / remove)");
            System.out.println("  [2] Schedule Calamity (Typhoon / Drought / Heavy rain)");
            System.out.println("  [3] View All Farmers' Reports");
            System.out.println("  [4] View All Farmers & Plots");
            System.out.println("  [0] Logout");
            System.out.println();
            int choice = ctx.in.readInt("  Choose: ", 0, 4);
            try {
                switch (choice) {
                    case 1: manageCrops(ctx); break;
                    case 2: scheduleCalamity(ctx); break;
                    case 3: viewReports(ctx); break;
                    case 4: viewFarmers(ctx); break;
                    default: running = false;
                }
            } catch (CroplendarException e) {
                System.out.println("  ! " + e.getMessage());
                ctx.in.pause();
            }
        }
    }

    // ---------------- crops ----------------
    private void manageCrops(AppContext ctx) {
        while (true) {
            System.out.println("\n--- CROP DATABASE ---");
            System.out.println(String.format(" %-4s %-13s %-5s %-9s %-24s %-5s %-9s %-6s %s",
                    "ID", "Crop", "Days", "Seasons", "Soils", "Irrig", "Yield/ha", "P/kg", "Cost/ha"));
            for (Crop c : ctx.db.getCrops().values()) {
                System.out.println(String.format(" %-4s %-13s %-5d %-9s %-24s %-5s %-9.0f %-6.0f %,.0f",
                        c.getId(), c.getName(), c.getGrowingDays(), shortList(c.getSeasons()),
                        shortList(c.getSoils()), c.needsIrrigation() ? "Yes" : "No", c.getYieldPerHa(),
                        c.getPricePerKg(), c.getCostPerHa()));
            }
            System.out.println();
            String c = ctx.in.readLine(" [A] Add  [E] Edit  [R] Remove  [B] Back: ").toUpperCase();
            try {
                switch (c) {
                    case "A": addCrop(ctx); break;
                    case "E": editCrop(ctx); break;
                    case "R": removeCrop(ctx); break;
                    case "B": return;
                    default: throw new InvalidInputException("Wrong menu choice '" + c + "'.");
                }
            } catch (CroplendarException e) {
                System.out.println("  ! " + e.getMessage());
            }
        }
    }

    private static String shortList(EnumSet<?> set) {
        List<String> parts = new ArrayList<>();
        for (Object o : set) {
            parts.add(o.toString());
        }
        return String.join("/", parts);
    }

    public void addCrop(AppContext ctx) throws CroplendarException {
        Input in = ctx.in;
        String name = in.readText("  Crop name: ");
        int days = in.readInt("  Growing days (1-400): ", 1, 400);
        EnumSet<Season> seasons = in.readEnumSet("  Suitable seasons:", Season.class, null);
        EnumSet<SoilType> soils = in.readEnumSet("  Suitable soils:", SoilType.class, null);
        boolean irrigation = in.readYesNo("  Needs irrigation? (y/n): ");
        double yield = in.readDouble("  Expected yield (kg per hectare): ", 0.01);
        double price = in.readDouble("  Selling price (P per kg): ", 0.01);
        double cost = in.readDouble("  Production cost (P per hectare): ", 0);
        Crop crop = new Crop(ctx.db.nextCropId(), name, days, seasons, soils, irrigation, yield, price, cost);
        ctx.db.addCrop(crop, this);
        System.out.println("  Crop '" + crop.getName() + "' added with ID " + crop.getId() + ".");
    }

    public void editCrop(AppContext ctx) throws CroplendarException {
        Input in = ctx.in;
        Crop c = ctx.db.getCrop(in.readLine("  Crop ID or name to edit: "));
        System.out.println("  Editing " + c.getName() + " (press Enter to keep a value)");

        String name = in.readOptionalText("  Name [" + c.getName() + "]: ");
        if (name != null) {
            Crop other = ctx.db.findCropByName(name);
            if (other != null && other != c) {
                throw new DuplicateEntryException("A crop named '" + name + "' already exists.");
            }
            c.setName(name);
        }
        Integer days = in.readOptionalInt("  Growing days [" + c.getGrowingDays() + "]: ", 1, 400);
        if (days != null) {
            c.setGrowingDays(days);
        }
        c.setSeasons(in.readEnumSet("  Suitable seasons:", Season.class, c.getSeasons()));
        c.setSoils(in.readEnumSet("  Suitable soils:", SoilType.class, c.getSoils()));
        c.setNeedsIrrigation(in.readYesNo("  Needs irrigation? (y/n, Enter = keep "
                + (c.needsIrrigation() ? "yes" : "no") + "): ", c.needsIrrigation()));
        Double y = in.readOptionalDouble("  Yield kg/ha [" + c.getYieldPerHa() + "]: ", 0.01);
        if (y != null) {
            c.setYieldPerHa(y);
        }
        Double p = in.readOptionalDouble("  Price P/kg [" + c.getPricePerKg() + "]: ", 0.01);
        if (p != null) {
            c.setPricePerKg(p);
        }
        Double cost = in.readOptionalDouble("  Cost P/ha [" + c.getCostPerHa() + "]: ", 0);
        if (cost != null) {
            c.setCostPerHa(cost);
        }
        System.out.println("  Crop updated.");
    }

    public void removeCrop(AppContext ctx) throws CroplendarException {
        Crop c = ctx.db.getCrop(ctx.in.readLine("  Crop ID or name to remove: "));
        if (ctx.in.readYesNo("  Remove '" + c.getName() + "'? (y/n): ")) {
            ctx.db.removeCrop(c.getId(), this);
            System.out.println("  Crop removed.");
        } else {
            System.out.println("  Cancelled.");
        }
    }

    // ---------------- calamities ----------------
    private void scheduleCalamity(AppContext ctx) throws CroplendarException {
        Database db = ctx.db;
        System.out.println("\n--- SCHEDULED CALAMITIES ---");
        if (db.getCalamities().isEmpty()) {
            System.out.println("  (none)");
        }
        for (Calamity c : db.getCalamities()) {
            System.out.println(String.format("  %-4s %-10s %-12s %s", c.getId(), c.getName(),
                    Fmt.range(c.getStartDate(), c.getEndDate()), c.isApplied() ? "(already happened)" : "(pending)"));
        }
        System.out.println();
        System.out.println("  [1] Typhoon   [2] Drought   [3] Heavy rain   [0] Back");
        int type = ctx.in.readInt("  Choose: ", 0, 3);
        if (type == 0) {
            return;
        }
        int inDays = ctx.in.readInt("  Starts in how many days (1-90)? ", 1, 90);
        int duration = ctx.in.readInt("  Lasts how many days (1-30)? ", 1, 30);
        LocalDate start = db.getToday().plusDays(inDays);
        String id = db.nextCalamityId();
        Calamity c;
        switch (type) {
            case 1: c = new Typhoon(id, start, duration, false); break;
            case 2: c = new Drought(id, start, duration, false); break;
            default: c = new HeavyRain(id, start, duration, false);
        }
        db.getCalamities().add(c);
        System.out.println("  " + c.getName() + " scheduled for " + Fmt.range(start, c.getEndDate())
                + ". Farmers will see an alert; it hits active plantings when the date arrives.");
        ctx.in.pause();
    }

    // ---------------- reports ----------------
    private void viewReports(AppContext ctx) {
        List<Farmer> farmers = ctx.db.getFarmers();
        if (farmers.isEmpty()) {
            System.out.println("  No farmers registered yet.");
            return;
        }
        for (Farmer f : farmers) {
            System.out.print(new SeasonSummaryReport(ctx.db, f.getUsername(),
                    "REPORTS (This season) - " + f.getName() + " (" + f.getUsername() + ")").generate());
        }
        System.out.println("\n=== ALL FARMERS COMBINED ===");
        System.out.print(new SeasonSummaryReport(ctx.db, null, "REPORTS (This season) - All farmers").generate());
        System.out.print(new ProfitPerCropReport(ctx.db, null).generate());
        ctx.in.pause();
    }

    private void viewFarmers(AppContext ctx) {
        System.out.println("\n--- FARMERS & PLOTS ---");
        for (Farmer f : ctx.db.getFarmers()) {
            List<Plot> plots = ctx.db.getPlotsOf(f.getUsername());
            System.out.println(" " + f.getName() + " (" + f.getUsername() + ") - " + plots.size() + " plot(s)");
            for (Plot p : plots) {
                Planting pl = ctx.db.getActivePlantingOnPlot(p.getId());
                String status = pl == null ? "Free"
                        : pl.getCropName() + " (Day " + pl.getDay(ctx.db.getToday()) + ")";
                System.out.println(String.format("    %-12s %.1f ha  %-6s %-10s %s", p.getName(), p.getSizeHa(),
                        p.getSoil(), p.getWater(), status));
            }
        }
        ctx.in.pause();
    }
}
