import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;
import java.awt.*;
import java.util.Collections;

public class Main {
    public static void main(String[] args) {
        FlatLaf.setGlobalExtraDefaults(Collections.singletonMap("@accentColor", "#314025"));
        FlatLightLaf.setup();
        UIManager.put("Button.arc", 8);
        UIManager.put("Component.arc", 8);

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Croplendar");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(900, 600);
            frame.setLocationRelativeTo(null);
            frame.getContentPane().setBackground(Color.decode("#F0EFEF"));
            frame.add(new JLabel("Hello Croplendar", SwingConstants.CENTER));
            frame.setVisible(true);
        });
    }
}