package reliefmanager.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;

import reliefmanager.controller.MainController;
import reliefmanager.model.Need;
import reliefmanager.model.Project;

/** Lets the user add, change and delete the item categories and needs of one project. */
public class NeedsDialog extends JDialog {

    private final Project project;
    private final MainController controller;
    private final NeedsTableModel tableModel;
    private final JTable table;

    private final JTextField nameField = new JTextField(14);
    private final JTextField unitField = new JTextField(8);
    private final JTextField requiredField = new JTextField(6);

    public NeedsDialog(Frame owner, Project project, MainController controller) {
        super(owner, "Item needs – " + project.getName(), true);
        this.project = project;
        this.controller = controller;

        // Table of the project's needs
        tableModel = new NeedsTableModel(project);
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(4).setCellRenderer(new ProgressRenderer());

        // Row for adding a new category
        JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addPanel.setBorder(BorderFactory.createTitledBorder("Add item category"));
        addPanel.add(new JLabel("Name"));
        addPanel.add(nameField);
        addPanel.add(new JLabel("Unit"));
        addPanel.add(unitField);
        addPanel.add(new JLabel("Required"));
        addPanel.add(requiredField);
        JButton add = new JButton("Add");
        add.addActionListener(e -> onAdd());
        addPanel.add(add);

        // Buttons for the selected row
        JButton change = new JButton("Change required...");
        JButton delete = new JButton("Delete");
        JButton close = new JButton("Close");
        change.addActionListener(e -> onChangeRequired());
        delete.addActionListener(e -> onDelete());
        close.addActionListener(e -> dispose());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(change);
        actions.add(delete);
        actions.add(close);

        JPanel south = new JPanel(new BorderLayout());
        south.add(addPanel, BorderLayout.NORTH);
        south.add(actions, BorderLayout.SOUTH);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
        setSize(760, 420);
        setLocationRelativeTo(owner);
    }

    private void onAdd() {
        try {
            int required = parsePositiveInt(requiredField.getText());
            controller.addCategory(project, nameField.getText(), unitField.getText(), required);
            tableModel.reload();
            nameField.setText("");
            unitField.setText("");
            requiredField.setText("");
            nameField.requestFocus();
        } catch (IllegalArgumentException e) {
            warn(e.getMessage());
        }
    }

    private void onChangeRequired() {
        selectedNeed().ifPresent(need -> {
            String answer = JOptionPane.showInputDialog(this,
                    "New required quantity for " + need.getCategory() + ":", need.getRequiredQuantity());
            if (answer == null) {
                return;   // cancelled
            }
            try {
                controller.changeRequiredQuantity(project, need.getCategory(), parsePositiveInt(answer));
                tableModel.reload();
            } catch (IllegalArgumentException e) {
                warn(e.getMessage());
            }
        });
    }

    private void onDelete() {
        selectedNeed().ifPresent(need -> {
            long donations = project.getDonations().stream()
                    .filter(d -> d.getCategory().equals(need.getCategory()))
                    .count();
            String name = need.getCategory().getName();
            String message = donations == 0
                    ? "Delete \"" + name + "\"?"
                    : String.format("Delete \"%s\"?%nIts %d donations will also be deleted.", name, donations);
            int answer = JOptionPane.showConfirmDialog(this, message, "Please confirm", JOptionPane.YES_NO_OPTION);
            if (answer == JOptionPane.YES_OPTION) {
                controller.removeCategory(project, need.getCategory());
                tableModel.reload();
            }
        });
    }

    private Optional<Need> selectedNeed() {
        int row = table.getSelectedRow();
        if (row < 0) {
            warn("Please select an item category first.");
            return Optional.empty();
        }
        return Optional.of(tableModel.getNeedAt(row));
    }

    /** Parses a whole number greater than zero, with a clear message if the text is not one. */
    static int parsePositiveInt(String text) {
        int value;
        try {
            value = Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Quantity must be a whole number, for example 500.");
        }
        if (value <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        return value;
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid input", JOptionPane.WARNING_MESSAGE);
    }

    /** Supplies the project's needs to the table. */
    private static class NeedsTableModel extends AbstractTableModel {

        private static final String[] COLUMNS = {"Item", "Unit", "Required", "Received", "Fulfilment", "Missing"};

        private final Project project;
        private List<Need> needs;

        NeedsTableModel(Project project) {
            this.project = project;
            this.needs = new ArrayList<>(project.getNeeds());
        }

        /** Reads the needs from the project again after a change. */
        void reload() {
            needs = new ArrayList<>(project.getNeeds());
            fireTableDataChanged();
        }

        Need getNeedAt(int row) {
            return needs.get(row);
        }

        @Override
        public int getRowCount() {
            return needs.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNS.length;
        }

        @Override
        public String getColumnName(int column) {
            return COLUMNS[column];
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return switch (column) {
                case 2, 3, 5 -> Integer.class;
                case 4 -> Double.class;
                default -> String.class;
            };
        }

        @Override
        public Object getValueAt(int row, int column) {
            Need n = needs.get(row);
            return switch (column) {
                case 0 -> n.getCategory().getName();
                case 1 -> n.getCategory().getUnit();
                case 2 -> n.getRequiredQuantity();
                case 3 -> n.getReceivedQuantity();
                case 4 -> n.getFulfilmentPercent();
                case 5 -> n.getMissingQuantity();
                default -> throw new IllegalArgumentException("Unknown column " + column);
            };
        }
    }
}