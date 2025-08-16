package com.example.gui.render;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;

public class SelectAllHeaderRenderer extends JCheckBox implements TableCellRenderer {
    private final DefaultTableModel tableModel;

    public SelectAllHeaderRenderer(JTable table, DefaultTableModel tableModel) {
        this.tableModel = tableModel;
        setHorizontalAlignment(SwingConstants.CENTER);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        setIcon(new EmptyCheckBoxIcon());
        setSelectedIcon(new SelectedCheckBoxIcon());
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        // 检查是否全部选中
        boolean allSelected = true;
        if (tableModel.getRowCount() == 0){
            allSelected = false;
        }else {
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                Boolean selected = (Boolean) tableModel.getValueAt(i, 0);
                if (selected == null || !selected) {
                    allSelected = false;
                    break;
                }
            }
        }
        setSelected(allSelected);
        return this;
    }
}
