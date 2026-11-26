package reliefmanager.view;

import java.awt.Component;

import javax.swing.JProgressBar;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;

/** Draws a percentage value (0–100) as a progress bar inside a table cell. */
public class ProgressRenderer extends JProgressBar implements TableCellRenderer {

    public ProgressRenderer() {
        super(0, 100);
        setStringPainted(true);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        int percent = (int) Math.round((Double) value);
        setValue(percent);
        setString(percent + " %");
        return this;
    }
}