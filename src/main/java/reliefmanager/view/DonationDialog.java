package reliefmanager.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import reliefmanager.model.ItemCategory;
import reliefmanager.model.Project;
import reliefmanager.model.VolunteerTeam;

/** Form for recording a donation to one project. Items can only be chosen from that project's categories. */
public class DonationDialog extends JDialog {

    /** The validated values entered by the user. */
    public record DonationInput(VolunteerTeam team, ItemCategory category, int quantity, LocalDate date) { }

    private final JComboBox<VolunteerTeam> teamBox;
    private final JComboBox<ItemCategory> categoryBox;
    private final JTextField quantityField = new JTextField(8);
    private final JLabel unitLabel = new JLabel();
    private final JTextField dateField = new JTextField(LocalDate.now().toString(), 10);

    private DonationInput result;

    private DonationDialog(Frame owner, Project project, List<VolunteerTeam> teams) {
        super(owner, "Record donation – " + project.getName(), true);

        teamBox = new JComboBox<>(teams.toArray(new VolunteerTeam[0]));
        categoryBox = new JComboBox<>(project.getCategories().toArray(new ItemCategory[0]));
        categoryBox.addActionListener(e -> updateUnit());
        updateUnit();

        JPanel quantityPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        quantityPanel.add(quantityField);
        quantityPanel.add(new JLabel("  "));
        quantityPanel.add(unitLabel);

        JPanel form = new JPanel(new java.awt.GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        ProjectDialog.addRow(form, 0, "Volunteer team", teamBox);
        ProjectDialog.addRow(form, 1, "Item", categoryBox);
        ProjectDialog.addRow(form, 2, "Quantity *", quantityPanel);
        ProjectDialog.addRow(form, 3, "Date (YYYY-MM-DD) *", dateField);

        JButton save = new JButton("Save");
        JButton cancel = new JButton("Cancel");
        save.addActionListener(e -> onSave());
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancel);
        buttons.add(save);
        getRootPane().setDefaultButton(save);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
    }

    /** Shows the unit of the selected item next to the quantity, e.g. "bottles". */
    private void updateUnit() {
        ItemCategory category = (ItemCategory) categoryBox.getSelectedItem();
        unitLabel.setText(category == null ? "" : category.getUnit());
    }

    public static Optional<DonationInput> show(Frame owner, Project project, List<VolunteerTeam> teams) {
        DonationDialog dialog = new DonationDialog(owner, project, teams);
        dialog.setVisible(true);
        return Optional.ofNullable(dialog.result);
    }

    private void onSave() {
        try {
            int quantity = NeedsDialog.parsePositiveInt(quantityField.getText());
            LocalDate date;
            try {
                date = LocalDate.parse(dateField.getText().trim());
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Date must be in the format YYYY-MM-DD, for example 2026-11-26.");
            }
            if (date.isAfter(LocalDate.now())) {
                throw new IllegalArgumentException("The date cannot be in the future.");
            }
            result = new DonationInput((VolunteerTeam) teamBox.getSelectedItem(),
                    (ItemCategory) categoryBox.getSelectedItem(), quantity, date);
            dispose();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid input", JOptionPane.WARNING_MESSAGE);
        }
    }
}