import database.Database;
import repository.DatabaseInitializer;
import view.Dashboard;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        Database.initialize();
        DatabaseInitializer.initialize();

        SwingUtilities.invokeLater(() -> {
            new Dashboard().setVisible(true);
        });
    }
}
