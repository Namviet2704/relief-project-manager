package reliefmanager.view;

import java.awt.BorderLayout;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;

import reliefmanager.model.Project;
import reliefmanager.service.ProjectService;

/** The main window: menu bar, project table, map area and status bar. */
public class MainFrame extends JFrame {

    private final ProjectService service;
    private final ProjectTableModel tableModel = new ProjectTableModel();
    private final JTable table = new JTable(tableModel);
    private final JLabel statusBar = new JLabel(" ");

    public MainFrame(ProjectService service) {
        super("Relief Project Manager");
        this.service = service;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setJMenuBar(createMenuBar());

        // Project table
        table.setAutoCreateRowSorter(true);          // click a column header to sort
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.getColumnModel().getColumn(4).setCellRenderer(new ProgressRenderer());

        // Placeholder for the map (step 9)
        JLabel mapPlaceholder = new JLabel("The map will appear here", SwingConstants.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(table), mapPlaceholder);
        split.setResizeWeight(0.55);

        statusBar.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        add(split, BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);

        setSize(1200, 700);
        setLocationRelativeTo(null);   // centre on screen
        refresh();
    }

    private JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu file = new JMenu("File");
        item(file, "New", KeyEvent.VK_N);
        item(file, "Open...", KeyEvent.VK_O);
        item(file, "Save", KeyEvent.VK_S);
        item(file, "Save as...", 0);
        file.addSeparator();
        JMenuItem exit = item(file, "Exit", 0);
        exit.addActionListener(e -> dispose());

        JMenu project = new JMenu("Project");
        item(project, "New project...", 0);
        item(project, "Edit project...", 0);
        item(project, "Delete project", 0);
        project.addSeparator();
        item(project, "Item needs...", 0);

        JMenu donation = new JMenu("Donation");
        item(donation, "Record donation...", 0);

        JMenu teams = new JMenu("Teams");
        item(teams, "Manage teams...", 0);

        JMenu view = new JMenu("View");
        item(view, "Priority list...", 0);

        bar.add(file);
        bar.add(project);
        bar.add(donation);
        bar.add(teams);
        bar.add(view);
        return bar;
    }

    /** Creates a menu item, adds it to the menu and gives it a Ctrl+key shortcut if key is not 0. */
    private JMenuItem item(JMenu menu, String text, int key) {
        JMenuItem menuItem = new JMenuItem(text);
        if (key != 0) {
            menuItem.setAccelerator(KeyStroke.getKeyStroke(key, InputEvent.CTRL_DOWN_MASK));
        }
        menu.add(menuItem);
        return menuItem;
    }

    /** Reloads the table from the service and updates the status bar. */
    public void refresh() {
        tableModel.setProjects(service.getProjects());
        statusBar.setText(service.getProjects().size() + " projects, "
                + service.getTeams().size() + " volunteer teams");
    }

    /** The project selected in the table, if any. */
    public Optional<Project> getSelectedProject() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return Optional.empty();
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        return Optional.of(tableModel.getProjectAt(modelRow));
    }
}