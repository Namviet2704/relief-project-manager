package reliefmanager.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import reliefmanager.model.DisasterType;
import reliefmanager.model.Project;
import reliefmanager.service.ProjectService;

/** Shows the projects in priority order and lets the user filter them by type and place. */
public class PriorityDialog extends JDialog {

    private static final String ALL_TYPES = "All types";

    private final ProjectService service;
    private final ProjectTableModel tableModel = new ProjectTableModel();
    private final JTable table = new JTable(tableModel);
    private final JComboBox<Object> typeBox = new JComboBox<>();
    private final JTextField placeField = new JTextField(15);
    private final JLabel messageLabel = new JLabel(" ");

    public PriorityDialog(Frame owner, ProjectService service) {
        super(owner, "Priority list", true);
        this.service = service;

        // ----- Filter -----
        typeBox.addItem(ALL_TYPES);
        for (DisasterType type : DisasterType.values()) {
            typeBox.addItem(type);
        }
        typeBox.addActionListener(e -> applyFilter());
        placeField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });
        JButton clear = new JButton("Clear filter");
        clear.addActionListener(e -> {
            typeBox.setSelectedItem(ALL_TYPES);
            placeField.setText("");
        });

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filter.setBorder(BorderFactory.createTitledBorder("Filter"));
        filter.add(new JLabel("Type"));
        filter.add(typeBox);
        filter.add(new JLabel("Place contains"));
        filter.add(placeField);
        filter.add(clear);

        // ----- Table (not sortable: the order is the priority) -----
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(4).setCellRenderer(new ProgressRenderer());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (e.getClickCount() == 2 && row >= 0) {
                    new ProjectDetailsDialog(PriorityDialog.this, tableModel.getProjectAt(row)).setVisible(true);
                }
            }
        });

        // ----- Bottom -----
        JLabel hint = new JLabel("Ranked by urgency (highest first), then by fulfilment (lowest first). "
                + "Double-click a project to see its details.");
        JButton close = new JButton("Close");
        close.addActionListener(e -> dispose());
        JPanel closePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        closePanel.add(close);
        JPanel south = new JPanel(new BorderLayout());
        south.setBorder(BorderFactory.createEmptyBorder(4, 8, 0, 8));
        south.add(messageLabel, BorderLayout.NORTH);
        south.add(hint, BorderLayout.CENTER);
        south.add(closePanel, BorderLayout.SOUTH);

        add(filter, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
        setSize(950, 460);
        setLocationRelativeTo(owner);
        applyFilter();
    }

    /** Asks the service for the matching projects in priority order and shows them. */
    private void applyFilter() {
        Object selected = typeBox.getSelectedItem();
        DisasterType type = selected instanceof DisasterType t ? t : null;
        List<Project> result = service.filter(type, placeField.getText());
        tableModel.setProjects(result);

        if (service.getProjects().isEmpty()) {
            messageLabel.setText("There are no projects yet.");
        } else if (result.isEmpty()) {
            messageLabel.setText("No project matches the filter.");
        } else {
            messageLabel.setText(result.size() + " of " + service.getProjects().size() + " projects shown");
        }
    }
}