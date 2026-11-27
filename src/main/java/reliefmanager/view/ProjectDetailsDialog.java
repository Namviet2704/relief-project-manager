package reliefmanager.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.Window;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTree;
import javax.swing.tree.DefaultMutableTreeNode;

import reliefmanager.model.Donation;
import reliefmanager.model.ItemCategory;
import reliefmanager.model.Location;
import reliefmanager.model.Need;
import reliefmanager.model.Project;

/** Read-only view of one project: its data, its needs with progress bars, and a tree of needs and donations. */
public class ProjectDetailsDialog extends JDialog {

    public ProjectDetailsDialog(Window owner, Project project) {
        super(owner, "Project details – " + project.getName(), ModalityType.APPLICATION_MODAL);

        // ----- Basic data -----
        Location loc = project.getLocation();
        JTextArea description = new JTextArea(project.getDescription(), 2, 40);
        description.setEditable(false);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setOpaque(false);

        int percent = (int) Math.round(project.getFulfilmentPercent());
        JProgressBar overall = new JProgressBar(0, 100);
        overall.setValue(percent);
        overall.setStringPainted(true);
        overall.setString(percent + " %");

        JPanel info = new JPanel(new GridBagLayout());
        info.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        ProjectDialog.addRow(info, 0, "Name", new JLabel(project.getName()));
        ProjectDialog.addRow(info, 1, "Place", new JLabel(String.format(Locale.ROOT, "%s  (%.4f, %.4f)",
                loc.placeName(), loc.latitude(), loc.longitude())));
        ProjectDialog.addRow(info, 2, "Type", new JLabel(project.getDisasterType() + ", "
                + project.getUrgency() + " urgency"));
        ProjectDialog.addRow(info, 3, "Created", new JLabel(project.getCreatedDate().toString()));
        ProjectDialog.addRow(info, 4, "Description", description);
        ProjectDialog.addRow(info, 5, "Fulfilment", overall);

        // ----- Needs with progress bars -----
        JTable needsTable = new JTable(new NeedsDialog.NeedsTableModel(project));
        needsTable.setRowHeight(24);
        needsTable.getColumnModel().getColumn(4).setCellRenderer(new ProgressRenderer());

        // ----- Tree: project -> needs -> donations -----
        JTree tree = new JTree(buildTree(project));
        for (int i = 0; i < tree.getRowCount(); i++) {
            tree.expandRow(i);   // open every branch
        }

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(needsTable), new JScrollPane(tree));
        split.setResizeWeight(0.4);
        split.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));

        JButton close = new JButton("Close");
        close.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(close);

        add(info, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        setSize(740, 640);
        setLocationRelativeTo(owner);
    }

    /** Builds the tree: the project at the root, one branch per need, one leaf per donation. */
    private static DefaultMutableTreeNode buildTree(Project project) {
        DefaultMutableTreeNode root = new DefaultMutableTreeNode(String.format("%s – %.0f %% fulfilled",
                project.getName(), project.getFulfilmentPercent()));

        for (Need need : project.getNeeds()) {
            ItemCategory c = need.getCategory();
            DefaultMutableTreeNode needNode = new DefaultMutableTreeNode(String.format("%s: %d / %d %s (%.0f %%)",
                    c.getName(), need.getReceivedQuantity(), need.getRequiredQuantity(), c.getUnit(),
                    need.getFulfilmentPercent()));
            for (Donation d : project.getDonations()) {
                if (d.getCategory().equals(c)) {
                    needNode.add(new DefaultMutableTreeNode(String.format("%s – %s – %d %s",
                            d.getDate(), d.getTeam().getName(), d.getQuantity(), c.getUnit())));
                }
            }
            if (needNode.getChildCount() == 0) {
                needNode.add(new DefaultMutableTreeNode("No donations yet"));
            }
            root.add(needNode);
        }
        if (root.getChildCount() == 0) {
            root.add(new DefaultMutableTreeNode("No item needs yet"));
        }
        return root;
    }
}