package com.example.gui.manager;

import com.example.gui.render.EmptyCheckBoxIcon;
import com.example.gui.render.SelectedCheckBoxIcon;
import javax.swing.*;
import javax.swing.table.TableCellEditor;
import java.awt.*;
import java.awt.event.ItemEvent;

public class CustomCheckBoxEditor extends AbstractCellEditor implements TableCellEditor {
    private final JCheckBox checkBox = new JCheckBox();
    private boolean value;

    public CustomCheckBoxEditor() {
        checkBox.setHorizontalAlignment(SwingConstants.CENTER);
        checkBox.setOpaque(false);
        checkBox.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        // 使用统一图标
        checkBox.setIcon(new EmptyCheckBoxIcon());
        checkBox.setSelectedIcon(new SelectedCheckBoxIcon());

        // 添加状态改变监听器
        checkBox.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                value = true;
                fireEditingStopped();
            } else if (e.getStateChange() == ItemEvent.DESELECTED) {
                value = false;
                fireEditingStopped();
            }
        });
    }

    @Override
    public Object getCellEditorValue() {
        return value;
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
        if (value instanceof Boolean) {
            this.value = (Boolean) value;
            checkBox.setSelected(this.value);
        }
        return checkBox;
    }
}
