package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;

final class AppDialog {
    private AppDialog() {}

    static JComponent message(String text) {
        JTextArea body = Theme.body(text);
        body.setSize(Theme.DIALOG_WIDTH, Short.MAX_VALUE);
        Dimension needed = body.getPreferredSize();
        body.setPreferredSize(new Dimension(Theme.DIALOG_WIDTH, needed.height));
        return body;
    }

    static boolean show(Component parent, String title, JComponent content, String accept,
            String cancel, boolean danger) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        if (parent instanceof Window window) owner = window;
        JDialog dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        JPanel panel = new JPanel(new BorderLayout(0, Theme.LARGE));
        panel.setBorder(Theme.padding(Theme.PAGE));
        dialog.setContentPane(panel);

        JLabel heading = Theme.section(title);
        heading.setToolTipText(title);
        Dimension headingSize = heading.getPreferredSize();
        headingSize.width = Math.min(headingSize.width, Theme.DIALOG_WIDTH);
        heading.setPreferredSize(headingSize);
        panel.add(heading, BorderLayout.NORTH);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int frameAllowance = 7 * Theme.PAGE;
        int maxHeight = Math.min(screen.height - frameAllowance,
                owner == null ? Theme.DIALOG_WIDTH + 4 * Theme.PAGE : owner.getHeight() - frameAllowance);
        if (content.getPreferredSize().height > maxHeight) {
            JScrollPane scroll = Theme.verticalScroll(content);
            scroll.setPreferredSize(new Dimension(content.getPreferredSize().width + Theme.PAGE, maxHeight));
            panel.add(scroll);
        } else {
            panel.add(content);
        }

        boolean[] accepted = {false};
        Runnable approve = () -> { accepted[0] = true; dialog.dispose(); };
        JButton primary = danger ? Theme.danger(accept, approve) : Theme.button(accept, approve);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.TRAILING, Theme.SMALL, 0));
        if (cancel != null) buttons.add(Theme.secondary(cancel, dialog::dispose));
        buttons.add(primary);
        panel.add(buttons, BorderLayout.SOUTH);

        dialog.getRootPane().setDefaultButton(primary);
        dialog.getRootPane().registerKeyboardAction(event -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
        return accepted[0];
    }
}

