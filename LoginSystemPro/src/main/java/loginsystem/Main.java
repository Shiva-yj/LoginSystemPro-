package loginsystem;

import java.nio.file.Path;
import java.nio.file.Paths;
import javax.swing.*;
import loginsystem.service.ActivityLog;
import loginsystem.service.AuthService;
import loginsystem.service.UserRepository;
import loginsystem.ui.LoginFrame;
import loginsystem.ui.Theme;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                Theme.install();
                Path dir = Paths.get("data");          // data/users.db and data/activity.log
                AuthService auth = new AuthService(
                        new UserRepository(dir.resolve("users.db")),
                        new ActivityLog(dir.resolve("activity.log")));
                new LoginFrame(auth).setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Startup failed: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
