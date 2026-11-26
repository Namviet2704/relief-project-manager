package reliefmanager.view;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import reliefmanager.model.DisasterType;
import reliefmanager.model.Project;
import reliefmanager.model.Urgency;

/** Supplies the project list to the JTable: one row per project. */
public class ProjectTableModel extends AbstractTableModel {

    private static final String[] COLUMNS = {
        "Project", "Place", "Type", "Urgency", "Fulfilment", "Most missing"
    };

    private List<Project> projects = new ArrayList<>();

    /** Replaces the rows with the given projects and refreshes the table. */
    public void setProjects(List<Project> projects) {
        this.projects = new ArrayList<>(projects);
        fireTableDataChanged();
    }

    public Project getProjectAt(int row) {
        return projects.get(row);
    }

    @Override
    public int getRowCount() {
        return projects.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    /** The column types let the table sort urgency by level and fulfilment by number. */
    @Override
    public Class<?> getColumnClass(int column) {
        return switch (column) {
            case 2 -> DisasterType.class;
            case 3 -> Urgency.class;
            case 4 -> Double.class;
            default -> String.class;
        };
    }

    @Override
    public Object getValueAt(int row, int column) {
        Project p = projects.get(row);
        return switch (column) {
            case 0 -> p.getName();
            case 1 -> p.getLocation().placeName();
            case 2 -> p.getDisasterType();
            case 3 -> p.getUrgency();
            case 4 -> p.getFulfilmentPercent();
            case 5 -> p.getMostMissingNeed().map(n -> n.getCategory().getName()).orElse("–");
            default -> throw new IllegalArgumentException("Unknown column " + column);
        };
    }

    /** Row index of a project in the model, or -1 if it is not in the table. */
    public int indexOf(Project project) {
        return projects.indexOf(project);
    }
}