package reliefmanager.view;

import java.awt.BorderLayout;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.filechooser.FileNameExtensionFilter;

import reliefmanager.controller.MainController;
import reliefmanager.model.Project;
import reliefmanager.model.VolunteerTeam;
import reliefmanager.service.ProjectService;

/** The main window: menu bar, project table, map and status bar. */
public class MainFrame extends JFrame {

    /** The user's answer when asked about unsaved changes. */
    public enum SaveChoice { SAVE, DISCARD, CANCEL }

    private final ProjectService service;
    private final MainController controller;
    private final ProjectTableModel tableModel = new ProjectTableModel();
    private final JTable table = new JTable(tableModel);
    private final MapPanel mapPanel;
    private final JLabel statusBar = new JLabel(" ");
    private final JFileChooser fileChooser = new JFileChooser();

    public MainFrame(ProjectService service, MainController controller) {
        super("Relief Project Manager");
        this.service = service;
        this.controller = controller;

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                controller.exit();
            }
        });

        fileChooser.setFileFilter(new FileNameExtensionFilter("Relief data files (*.relief)", "relief"));
        setJMenuBar(createMenuBar());

        // Map
        mapPanel = new MapPanel(service);
        mapPanel.setOnProjectClicked(controller::projectClickedOnMap);
        mapPanel.setOnEmptySpotClicked(controller::emptySpotClickedOnMap);

        // Project table
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.getColumnModel().getColumn(4).setCellRenderer(new ProgressRenderer());
        // When a row is selected, highlight the same project on the map
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mapPanel.setSelectedProject(getSelectedProject().orElse(null));
            }
        });

        // Double-click a row to see the project's details
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    controller.showProjectDetails();
                }
            }
        });

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(table), mapPanel);
        split.setResizeWeight(0.45);
        split.setDividerLocation(540);

        statusBar.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        add(split, BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);

        setSize(1300, 750);
        setLocationRelativeTo(null);
        refresh();
    }

    private JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu file = new JMenu("File");
        item(file, "New", KeyEvent.VK_N).addActionListener(e -> controller.newFile());
        item(file, "Open...", KeyEvent.VK_O).addActionListener(e -> controller.openFile());
        item(file, "Save", KeyEvent.VK_S).addActionListener(e -> controller.saveFile());
        item(file, "Save as...", 0).addActionListener(e -> controller.saveFileAs());
        file.addSeparator();
        item(file, "Exit", 0).addActionListener(e -> controller.exit());

        JMenu project = new JMenu("Project");
        item(project, "New project...", 0).addActionListener(e -> controller.newProject());
        item(project, "Edit project...", 0).addActionListener(e -> controller.editProject());
        item(project, "Delete project", 0).addActionListener(e -> controller.deleteProject());
        project.addSeparator();
        item(project, "Item needs...", 0).addActionListener(e -> controller.openItemNeeds());

        JMenu donation = new JMenu("Donation");
        item(donation, "Record donation...", 0).addActionListener(e -> controller.recordDonation());

        JMenu teams = new JMenu("Teams");
        item(teams, "Manage teams...", 0).addActionListener(e -> controller.openTeams());

        JMenu view = new JMenu("View");
        item(view, "Priority list...", 0).addActionListener(e -> controller.openPriorityList());
        item(view, "Project details...", 0).addActionListener(e -> controller.showProjectDetails());

        bar.add(file);
        bar.add(project);
        bar.add(donation);
        bar.add(teams);
        bar.add(view);
        return bar;
    }

    private JMenuItem item(JMenu menu, String text, int key) {
        JMenuItem menuItem = new JMenuItem(text);
        if (key != 0) {
            menuItem.setAccelerator(KeyStroke.getKeyStroke(key, InputEvent.CTRL_DOWN_MASK));
        }
        menu.add(menuItem);
        return menuItem;
    }

    // ---------- Called by the controller ----------

    /** Reloads the table and the map from the service and updates the status bar. */
    public void refresh() {
        tableModel.setProjects(service.getProjects());
        mapPanel.setSelectedProject(null);
        mapPanel.repaint();
        setStatus(service.getProjects().size() + " projects, "
                + service.getTeams().size() + " volunteer teams");
    }

    public void setStatus(String text) {
        statusBar.setText(text);
    }

    public Optional<Project> getSelectedProject() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return Optional.empty();
        }
        return Optional.of(tableModel.getProjectAt(table.convertRowIndexToModel(viewRow)));
    }

    /** Selects the project's row in the table and scrolls to it. */
    public void selectProject(Project project) {
        int modelRow = tableModel.indexOf(project);
        if (modelRow < 0) {
            return;
        }
        int viewRow = table.convertRowIndexToView(modelRow);
        table.setRowSelectionInterval(viewRow, viewRow);
        table.scrollRectToVisible(table.getCellRect(viewRow, 0, true));
    }

    public Optional<Path> chooseFileToOpen() {
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            return Optional.of(fileChooser.getSelectedFile().toPath());
        }
        return Optional.empty();
    }

    public Optional<Path> chooseFileToSave() {
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            return Optional.of(fileChooser.getSelectedFile().toPath());
        }
        return Optional.empty();
    }

    public SaveChoice askSaveChanges() {
        int answer = JOptionPane.showConfirmDialog(this,
                "You have unsaved changes. Do you want to save them first?",
                "Unsaved changes", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        return switch (answer) {
            case JOptionPane.YES_OPTION -> SaveChoice.SAVE;
            case JOptionPane.NO_OPTION -> SaveChoice.DISCARD;
            default -> SaveChoice.CANCEL;
        };
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

        public Optional<ProjectDialog.ProjectInput> showNewProjectDialog(Double latitude, Double longitude) {
        return ProjectDialog.showForNew(this, latitude, longitude);
    }

    public Optional<ProjectDialog.ProjectInput> showEditProjectDialog(Project project) {
        return ProjectDialog.showForEdit(this, project);
    }

    /** Asks a yes/no question. Returns true if the user answered Yes. */
    public boolean confirm(String message) {
        return JOptionPane.showConfirmDialog(this, message, "Please confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    public boolean isOnMap(double latitude, double longitude) {
        return mapPanel.isOnMap(latitude, longitude);
    }

    public void showNeedsDialog(Project project) {
        new NeedsDialog(this, project, controller).setVisible(true);
    }

    public Optional<DonationDialog.DonationInput> showDonationDialog(Project project, List<VolunteerTeam> teams) {
        return DonationDialog.show(this, project, teams);
    }

    public void showTeamsDialog() {
        new TeamsDialog(this, service, controller).setVisible(true);
    }

    public void showPriorityDialog() {
        new PriorityDialog(this, service).setVisible(true);
    }

    public void showProjectDetails(Project project) {
        new ProjectDetailsDialog(this, project).setVisible(true);
    }
}