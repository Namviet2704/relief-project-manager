package reliefmanager;

import javax.swing.SwingUtilities;

import reliefmanager.service.ProjectService;
import reliefmanager.service.SampleData;
import reliefmanager.view.MainFrame;

/** Starts the program. */
public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ProjectService service = new ProjectService(SampleData.create());
            MainFrame frame = new MainFrame(service);
            frame.setVisible(true);
        });
    }
}