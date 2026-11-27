package reliefmanager.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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
import javax.swing.table.DefaultTableModel;

import reliefmanager.controller.MainController;
import reliefmanager.model.Donation;
import reliefmanager.model.Project;
import reliefmanager.model.VolunteerTeam;
import reliefmanager.service.ProjectService;

/** Lets the user add, edit and delete volunteer teams and see each team's contributions. */
public class TeamsDialog extends JDialog {

    private final ProjectService service;
    private final MainController controller;
    private final TeamsTableModel tableModel;
    private final JTable table;

    public TeamsDialog(Frame owner, ProjectService service, MainController controller) {
        super(owner, "Volunteer teams", true);
        this.service = service;
        this.controller = controller;

        tableModel = new TeamsTableModel(service);
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    onContributions();
                }
            }
        });

        JButton add = new JButton("Add...");
        JButton edit = new JButton("Edit...");
        JButton delete = new JButton("Delete");
        JButton contributions = new JButton("View contributions...");
        JButton close = new JButton("Close");
        add.addActionListener(e -> onAdd());
        edit.addActionListener(e -> onEdit());
        delete.addActionListener(e -> onDelete());
        contributions.addActionListener(e -> onContributions());
        close.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(add);
        buttons.add(edit);
        buttons.add(delete);
        buttons.add(contributions);
        buttons.add(close);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        setSize(780, 380);
        setLocationRelativeTo(owner);
    }

    private void onAdd() {
        showTeamForm("Add team", null).ifPresent(f -> {
            try {
                controller.addTeam(f[0], f[1], f[2]);
                tableModel.reload();
            } catch (IllegalArgumentException e) {
                warn(e.getMessage());
            }
        });
    }

    private void onEdit() {
        selectedTeam().ifPresent(team -> showTeamForm("Edit team", team).ifPresent(f -> {
            try {
                controller.updateTeam(team, f[0], f[1], f[2]);
                tableModel.reload();
            } catch (IllegalArgumentException e) {
                warn(e.getMessage());
            }
        }));
    }

    private void onDelete() {
        selectedTeam().ifPresent(team -> {
            int answer = JOptionPane.showConfirmDialog(this, "Delete team \"" + team.getName() + "\"?",
                    "Please confirm", JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
            try {
                controller.removeTeam(team);
                tableModel.reload();
            } catch (IllegalStateException e) {
                warn("This team has recorded donations, so it cannot be deleted.\n"
                        + "This keeps the donation history complete.");
            }
        });
    }

    /** UC13: all donations of the selected team, grouped by project, with totals per item. */
    private void onContributions() {
        selectedTeam().ifPresent(team -> {
            Map<Project, List<Donation>> contributions = service.getContributions(team);
            if (contributions.isEmpty()) {
                JOptionPane.showMessageDialog(this, team.getName() + " has not made any donations yet.",
                        "Contributions", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            DefaultTableModel model = new DefaultTableModel(new Object[] {"Project", "Item", "Quantity", "Date"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            contributions.forEach((project, donations) -> donations.forEach(d -> model.addRow(new Object[] {
                project.getName(), d.getCategory().getName(),
                d.getQuantity() + " " + d.getCategory().getUnit(), d.getDate()
            })));

            StringBuilder totals = new StringBuilder("<html><b>Totals:</b><br>");
            service.getTotalsByCategory(team).forEach((item, quantity) ->
                    totals.append(item).append(": ").append(quantity).append("<br>"));
            totals.append("</html>");

            JScrollPane scroll = new JScrollPane(new JTable(model));
            scroll.setPreferredSize(new Dimension(580, 200));
            JPanel panel = new JPanel(new BorderLayout(0, 8));
            panel.add(scroll, BorderLayout.CENTER);
            panel.add(new JLabel(totals.toString()), BorderLayout.SOUTH);
            JOptionPane.showMessageDialog(this, panel, "Contributions of " + team.getName(), JOptionPane.PLAIN_MESSAGE);
        });
    }

    /** Small form with three fields. Returns {name, contact person, contact details}, or empty if cancelled. */
    private Optional<String[]> showTeamForm(String title, VolunteerTeam team) {
        JTextField name = new JTextField(team == null ? "" : team.getName(), 22);
        JTextField person = new JTextField(team == null ? "" : team.getContactPerson(), 22);
        JTextField details = new JTextField(team == null ? "" : team.getContactDetails(), 22);
        JPanel form = new JPanel(new GridBagLayout());
        ProjectDialog.addRow(form, 0, "Team name *", name);
        ProjectDialog.addRow(form, 1, "Contact person", person);
        ProjectDialog.addRow(form, 2, "Phone or e-mail", details);

        int answer = JOptionPane.showConfirmDialog(this, form, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return Optional.empty();
        }
        return Optional.of(new String[] {name.getText(), person.getText(), details.getText()});
    }

    private Optional<VolunteerTeam> selectedTeam() {
        int row = table.getSelectedRow();
        if (row < 0) {
            warn("Please select a team first.");
            return Optional.empty();
        }
        return Optional.of(tableModel.getTeamAt(row));
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Volunteer teams", JOptionPane.WARNING_MESSAGE);
    }

    /** Supplies the teams to the table, with the number of donations each has made. */
    private static class TeamsTableModel extends AbstractTableModel {

        private static final String[] COLUMNS = {"Team", "Contact person", "Phone or e-mail", "Donations"};

        private final ProjectService service;
        private List<VolunteerTeam> teams;

        TeamsTableModel(ProjectService service) {
            this.service = service;
            this.teams = new ArrayList<>(service.getTeams());
        }

        void reload() {
            teams = new ArrayList<>(service.getTeams());
            fireTableDataChanged();
        }

        VolunteerTeam getTeamAt(int row) {
            return teams.get(row);
        }

        @Override
        public int getRowCount() {
            return teams.size();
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
        public Object getValueAt(int row, int column) {
            VolunteerTeam t = teams.get(row);
            return switch (column) {
                case 0 -> t.getName();
                case 1 -> t.getContactPerson();
                case 2 -> t.getContactDetails();
                case 3 -> service.getContributions(t).values().stream().mapToInt(List::size).sum();
                default -> throw new IllegalArgumentException("Unknown column " + column);
            };
        }
    }
}