/** Croplendar: A Crop Planting Calendar & Advisor (console application). */
public class Croplendar {
    private static final String DATA_FOLDER = "data";

    public static void main(String[] args) {
        Database db = new Database();
        DataManager dm = new DataManager(db, DATA_FOLDER);
        Input in = new Input();

        try {
            dm.load();
        } catch (DataFileException e) {
            System.out.println("! " + e.getMessage());
            try {
                if (!in.readYesNo("Start fresh with sample data? This replaces the old save (y/n): ")) {
                    System.out.println("Goodbye.");
                    return;
                }
            } catch (IllegalStateException closed) {
                return;
            }
            db.clear();
            SampleData.populate(db);
        }

        AppContext ctx = new AppContext(db, in, dm);
        try {
            run(ctx);
        } catch (IllegalStateException inputClosed) {
            saveQuietly(ctx);
            System.out.println("\nInput closed. Data Saved.");
        }
    }

    private static void run(AppContext ctx) {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println(Fmt.BAR);
            System.out.println("   CROPLENDAR - Crop Planting Calendar");
            System.out.println(Fmt.BAR);
            System.out.println("  Date today: " + Fmt.mediumDate(ctx.db.getToday()));
            System.out.println();
            System.out.println("  [1] Login");
            System.out.println("  [2] Register (new farmer)");
            System.out.println("  [0] Exit");
            System.out.println();
            int choice = ctx.in.readInt("  Choose: ", 0, 2);
            switch (choice) {
                case 1:
                    User user = login(ctx);
                    if (user != null) {
                        user.showMenu(ctx);
                        System.out.println("  Logged out.");
                        saveQuietly(ctx);
                    }
                    break;
                case 2:
                    register(ctx);
                    break;
                default:
                    saveQuietly(ctx);
                    System.out.println("  Goodbye!");
                    running = false;
            }
        }
    }

    /** Repeats until the credentials are right; a blank username goes back. */
    private static User login(AppContext ctx) {
        while (true) {
            String username = ctx.in.readLine("  Username (blank = back): ");
            if (username.isEmpty()) {
                return null;
            }
            String password = ctx.in.readLine("  Password: ");
            try {
                return ctx.db.authenticate(username, password);
            } catch (AuthenticationException e) {
                System.out.println("  ! " + e.getMessage() + " Try again.");
            }
        }
    }

    private static void register(AppContext ctx) {
        Input in = ctx.in;
        System.out.println("\n--- REGISTER NEW FARMER ---");
        try {
            String name = in.readText("  Full name: ");
            String username = in.readText("  Username: ");
            if (username.contains(" ")) {
                throw new InvalidInputException("Username cannot contain spaces.");
            }
            String password = in.readLine("  Password (at least 4 characters): ");
            if (password.length() < 4 || password.contains(",")) {
                throw new InvalidInputException("Password must be at least 4 characters and contain no commas.");
            }
            ctx.db.addUser(new Farmer(username, name, User.hash(password)));
            saveQuietly(ctx);
            System.out.println("  Account created. You can log in now.");
        } catch (CroplendarException e) {
            System.out.println("  ! " + e.getMessage());
        }
    }

    private static void saveQuietly(AppContext ctx) {
        try {
            ctx.dm.save();
            System.out.println("  Data Saved");
        } catch (DataFileException e) {
            System.out.println("  ! " + e.getMessage());
        }
    }
}
