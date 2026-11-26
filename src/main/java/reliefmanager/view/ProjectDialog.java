package reliefmanager.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Locale;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import reliefmanager.model.DisasterType;
import reliefmanager.model.Location;
import reliefmanager.model.Project;
import reliefmanager.model.Urgency;

/** Form for creating or editing a project. Validates the input before closing. */
public class ProjectDialog extends JDialog {

    /** The validated values entered by the user. */
    public record ProjectInput(String name, String description, Location location,
                               DisasterType disasterType, Urgency urgency) { }

    private final JTextField nameField = new JTextField(25);
    private final JTextArea descriptionArea = new JTextArea(3, 25);
    private final JTextField placeField = new JTextField(25);
    private final JTextField latitudeField = new JTextField(10);
    private final JTextField longitudeField = new JTextField(10);
    private final JComboBox<DisasterType> typeBox = new JComboBox<>(DisasterType.values());
    private final JComboBox<Urgency> urgencyBox = new JComboBox<>(Urgency.values());

    /** Stays null if the user cancels. */
    private ProjectInput result;

    private ProjectDialog(Frame owner, String title) {
        super(owner, title, true);   // true = modal: the main window is blocked while this is open

        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        addRow(form, 0, "Name *", nameField);
        addRow(form, 1, "Description", new JScrollPane(descriptionArea));
        addRow(form, 2, "Place name *", placeField);
        addRow(form, 3, "Latitude *", latitudeField);
        addRow(form, 4, "Longitude *", longitudeField);
        addRow(form, 5, "Disaster type", typeBox);
        addRow(form, 6, "Urgency", urgencyBox);

        JButton save = new JButton("Save");
        JButton cancel = new JButton("Cancel");
        save.addActionListener(e -> onSave());
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancel);
        buttons.add(save);
        getRootPane().setDefaultButton(save);   // Enter = Save

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
    }

    /** Puts a label in column 0 and a field in column 1 of the given row. */
    private static void addRow(JPanel form, int row, String label, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.NORTHWEST;

        c.gridx = 0;
        form.add(new JLabel(label), c);

        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        form.add(field, c);
    }

    /** Opens an empty form. If lat/lon are given (map click), the coordinates are filled in. */
    public static Optional<ProjectInput> showForNew(Frame owner, Double latitude, Double longitude) {
        ProjectDialog dialog = new ProjectDialog(owner, "New project");
        dialog.urgencyBox.setSelectedItem(Urgency.MEDIUM);
        if (latitude != null && longitude != null) {
            dialog.latitudeField.setText(format(latitude));
            dialog.longitudeField.setText(format(longitude));
        }
        dialog.setVisible(true);   // waits here until the dialog is closed
        return Optional.ofNullable(dialog.result);
    }

    /** Opens the form filled with the project's current data. */
    public static Optional<ProjectInput> showForEdit(Frame owner, Project project) {
        ProjectDialog dialog = new ProjectDialog(owner, "Edit project");
        dialog.nameField.setText(project.getName());
        dialog.descriptionArea.setText(project.getDescription());
        dialog.placeField.setText(project.getLocation().placeName());
        dialog.latitudeField.setText(format(project.getLocation().latitude()));
        dialog.longitudeField.setText(format(project.getLocation().longitude()));
        dialog.typeBox.setSelectedItem(project.getDisasterType());
        dialog.urgencyBox.setSelectedItem(project.getUrgency());
        dialog.setVisible(true);
        return Optional.ofNullable(dialog.result);
    }

    private static String format(double value) {
        return String.format(Locale.ROOT, "%.5f", value);
    }

    private void onSave() {
        try {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                throw new IllegalArgumentException("Please enter a project name.");
            }
            double latitude = parseNumber(latitudeField.getText(), "Latitude");
            double longitude = parseNumber(longitudeField.getText(), "Longitude");
            Location location = new Location(placeField.getText(), latitude, longitude);

            result = new ProjectInput(name, descriptionArea.getText(), location,
                    (DisasterType) typeBox.getSelectedItem(), (Urgency) urgencyBox.getSelectedItem());
            dispose();
        } catch (IllegalArgumentException e) {
            // Invalid input: explain the problem and keep the form open
            JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid input", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** Accepts both 47.49 and 47,49 as decimal separators. */
    private static double parseNumber(String text, String field) {
        try {
            return Double.parseDouble(text.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " must be a number, for example 47.4979");
        }
    }
}