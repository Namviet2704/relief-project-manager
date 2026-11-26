package reliefmanager;

import javax.swing.SwingUtilities;

import reliefmanager.controller.MainController;
import reliefmanager.persistence.DataStore;
import reliefmanager.service.ProjectService;
import reliefmanager.service.SampleData;
import reliefmanager.view.MainFrame;

/** Starts the program: creates the service, the controller and the main window, and connects them. */
public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ProjectService service = new ProjectService(SampleData.create());
            MainController controller = new MainController(service, new DataStore());
            MainFrame frame = new MainFrame(service, controller);
            controller.setView(frame);
            frame.setVisible(true);
        });
    }
}