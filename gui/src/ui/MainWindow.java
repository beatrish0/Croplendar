package ui;

import exception.AppException;
import exception.InvalidInputException;
import model.*;
import service.CropService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;

public final class MainWindow extends JFrame {
    final CropService service;
    User user;
    private String page = "Dashboard";
    private FarmerViews farmerViews;

    @FunctionalInterface interface Action { void run() throws AppException; }

    public static void launch() {
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            try {
                new MainWindow(new CropService("data")).setVisible(true);
            } catch (AppException e) {
                AppDialog.show(null, "Could not open Croplendar", AppDialog.message(e.getMessage()), "Close", null, true);
            }
        });
    }

    MainWindow(CropService service) {
        super("Croplendar");
        this.service = service;
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent event) {
                run(() -> { service.save(); dispose(); });
            }
        });
        login();
    }

    private void login() {
        user = null;
        JPanel screen = new JPanel(new GridBagLayout());
        screen.setBorder(Theme.padding(Theme.PAGE));
        JPanel card = Theme.card();
        JTextField name = field("");
        JPasswordField password = Theme.field(new JPasswordField(20));
        JComboBox<Role> role = Theme.field(new JComboBox<>(Role.values()));
        JButton signIn = Theme.button("Log in", () -> run(() -> {
            char[] secret = password.getPassword();
            try {
                user = service.login(name.getText(), new String(secret), (Role) role.getSelectedItem());
            } finally {
                Arrays.fill(secret, '\0');
                password.setText("");
            }
            farmerViews = new FarmerViews(this);
            page = user.role() == Role.ADMIN ? "Admin Home" : "Dashboard";
            refresh();
        }));
        card.add(Theme.heading("Croplendar"), BorderLayout.NORTH);
        card.add(form("Username", name, "Password", password, "Role", role), BorderLayout.CENTER);
        card.add(Theme.footer(signIn, Theme.secondary("Register as a farmer", this::register)), BorderLayout.SOUTH);
        screen.add(card);
        replace(screen);
        getRootPane().setDefaultButton(signIn);
    }

    private void register() {
        JTextField username = field("");
        JTextField name = field("");
        JPasswordField pass = Theme.field(new JPasswordField(20));
        edit("Register as a farmer", form("Username", username, "Full name", name, "Password", pass), () -> {
            char[] secret = pass.getPassword();
            try {
                service.register(username.getText(), name.getText(), new String(secret));
            } finally {
                Arrays.fill(secret, '\0');
            }
            info("Account created. You can now log in as a farmer.");
        });
    }

    void refresh() {
        JPanel shell = new JPanel(new BorderLayout());
        JPanel sidebar = new JPanel(new BorderLayout(0, Theme.LARGE));
        sidebar.setBackground(Theme.SPRUCE);
        sidebar.setBorder(Theme.padding(Theme.LARGE));
        sidebar.setPreferredSize(new Dimension(Theme.SIDEBAR_WIDTH, 0));
        JPanel menu = box();
        menu.setOpaque(false);
        JLabel logo = Theme.heading("Croplendar");
        logo.setForeground(Theme.PAPER);
        logo.setBorder(Theme.padding(Theme.SMALL));
        menu.add(logo);
        menu.add(Box.createVerticalStrut(Theme.LARGE));
        String[] pages = user.role() == Role.ADMIN
                ? new String[]{"Admin Home", "Crop Manager", "Reports"}
                : new String[]{"Dashboard", "My Plots", "Crop Recommendation", "Calendar and Tasks", "Record Harvest", "Reports"};
        for (String title : pages) sidebarItem(menu, title, () -> { page = title; refresh(); });
        if (user.role() == Role.FARMER) sidebarItem(menu, "Advance Time", this::advance);
        sidebar.add(menu, BorderLayout.CENTER);
        sidebar.add(nav("Logout", this::login), BorderLayout.SOUTH);
        shell.add(sidebar, BorderLayout.WEST);

        JPanel main = new JPanel(new BorderLayout(0, Theme.LARGE));
        main.setBorder(Theme.padding(Theme.PAGE));
        JPanel header = new JPanel(new BorderLayout(Theme.MEDIUM, 0));
        header.add(Theme.heading(page), BorderLayout.WEST);
        JLabel account = Theme.caption(Theme.displayName(user.getName()));
        account.setHorizontalAlignment(SwingConstants.RIGHT);
        account.setToolTipText(account.getText());
        header.add(account);
        header.add(Theme.caption(service.today().toString()), BorderLayout.EAST);
        main.add(header, BorderLayout.NORTH);
        main.add(switch (page) {
            case "My Plots" -> farmerViews.plots();
            case "Crop Recommendation" -> farmerViews.recommend();
            case "Calendar and Tasks" -> farmerViews.calendar();
            case "Record Harvest" -> farmerViews.harvest();
            case "Reports" -> new AdminViews(this).reports();
            case "Admin Home" -> new AdminViews(this).home();
            case "Crop Manager" -> new AdminViews(this).crops();
            default -> farmerViews.dashboard();
        }, BorderLayout.CENTER);
        shell.add(main, BorderLayout.CENTER);
        replace(shell);
        getRootPane().setDefaultButton(null);
    }

    private void advance() {
        JTextField days = field("1");
        JPanel content = new JPanel(new BorderLayout(0, Theme.SMALL));
        content.add(Theme.caption("Current app date: " + service.today()), BorderLayout.NORTH);
        content.add(form("Days (1 to 365)", days));
        JButton reset = Theme.secondary("Reset to Today", () -> resetTime(content));
        reset.setEnabled(!service.today().equals(LocalDate.now()));
        content.add(Theme.footer(reset), BorderLayout.SOUTH);
        edit("Advance Time", content, () -> {
            String result = service.advance(user, integer(days, "Days"));
            farmerViews.moveCalendarToToday();
            refresh();
            info(result);
        });
    }

    private void resetTime(JPanel advanceForm) {
        if (!AppDialog.show(advanceForm, "Reset to Today",
                AppDialog.message("Return to your computer's current date? Saved tasks, plantings, and harvests will be kept."),
                "Reset to Today", "Cancel", false)) return;

        run(() -> {
            service.resetTime();
            farmerViews.moveCalendarToToday();
            SwingUtilities.getWindowAncestor(advanceForm).dispose();
            refresh();
        });
    }

    private void sidebarItem(JPanel menu, String title, Runnable action) {
        menu.add(nav(title, action));
        menu.add(Box.createVerticalStrut(Theme.XS));
    }

    private JButton nav(String title, Runnable action) {
        JButton button = Theme.button(title, page.equals(title)
                ? Theme.ButtonStyle.SELECTED : Theme.ButtonStyle.NAVIGATION, action);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.NAV_HEIGHT));
        return button;
    }

    private void replace(JPanel next) {
        setContentPane(next);
        revalidate();
        repaint();
    }

    void run(Action action) {
        try {
            action.run();
        } catch (AppException error) {
            error("Croplendar", error.getMessage());
        }
    }

    void edit(String title, JComponent content, Action action) {
        while (AppDialog.show(this, title, content, "OK", "Cancel", false)) {
            try {
                action.run();
                return;
            } catch (AppException error) {
                error(title, error.getMessage());
                if (error instanceof exception.DataFileException) return;
            }
        }
    }

    boolean confirm(String text) {
        return AppDialog.show(this, "Confirm", AppDialog.message(text), "Continue", "Cancel", false);
    }

    void info(String text) {
        show("Croplendar", AppDialog.message(text));
    }

    boolean confirmDelete(String text) {
        return AppDialog.show(this, "Confirm removal", AppDialog.message(text), "Remove", "Cancel", true);
    }

    void show(String title, JComponent content) {
        AppDialog.show(this, title, content, "Close", null, false);
    }

    private void error(String title, String text) {
        AppDialog.show(this, title, AppDialog.message(text), "Close", null, true);
    }

    static JPanel form(Object... entries) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(Theme.XS, 0, Theme.XS, Theme.MEDIUM);
        c.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < entries.length; i += 2) {
            c.gridy = i / 2;
            c.gridx = 0;
            c.weightx = 0;
            c.fill = GridBagConstraints.NONE;
            JLabel label = new JLabel(entries[i].toString());
            Component input = (Component) entries[i + 1];
            label.setLabelFor(input);
            panel.add(label, c);
            c.gridx = 1;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            panel.add(input, c);
        }
        return panel;
    }

    static JPanel box() { return Theme.stack(); }

    static JPanel actions(Component... items) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEADING, Theme.SMALL, Theme.XS));
        for (Component item : items) panel.add(item);
        return panel;
    }

    static JTextField field(Object value) { return Theme.field(new JTextField(String.valueOf(value), 20)); }

    static int integer(JTextField field, String label) throws InvalidInputException {
        try { return Integer.parseInt(field.getText().trim()); }
        catch (NumberFormatException e) { throw new InvalidInputException(label + " must be a whole number."); }
    }

    static double number(JTextField field, String label) throws InvalidInputException {
        try { return CropService.positive(Double.parseDouble(field.getText().trim()), label); }
        catch (NumberFormatException e) { throw new InvalidInputException(label + " must be a number."); }
    }

    static LocalDate date(JTextField field) throws InvalidInputException {
        try { return LocalDate.parse(field.getText().trim()); }
        catch (DateTimeParseException e) { throw new InvalidInputException("Enter a date in YYYY-MM-DD format."); }
    }

    static int row(JTable table) throws InvalidInputException {
        int index = table.getSelectedRow();
        if (index < 0) throw new InvalidInputException("Select a row first.");
        return table.convertRowIndexToModel(index);
    }

    static String money(double value) { return String.format(java.util.Locale.US, "P %,.2f", value); }
}

