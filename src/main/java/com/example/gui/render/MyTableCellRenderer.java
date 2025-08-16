package com.example.gui.render;

import com.example.gui.manager.HoverTableRowTable;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class MyTableCellRenderer extends DefaultTableCellRenderer {
    private final JCheckBox checkBox = new JCheckBox();

    public MyTableCellRenderer() {
        setHorizontalAlignment(SwingConstants.CENTER);
        // 初始化复选框样式
        checkBox.setHorizontalAlignment(SwingConstants.CENTER);
        checkBox.setOpaque(false);
        checkBox.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        // 设置图标
        checkBox.setIcon(new EmptyCheckBoxIcon());
        checkBox.setSelectedIcon(new SelectedCheckBoxIcon());
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus,
                                                   int row, int column) {
        if (column == 0) { // 第一列使用复选框
            if (value instanceof Boolean) {
                // 设置选中状态
                checkBox.setSelected((Boolean) value);
            }

            return checkBox;
        } else {
            // 其他列使用原有渲染方式
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            // 设置水平居中对齐
            setHorizontalAlignment(SwingConstants.CENTER);

            // 处理悬停效果
            if (table instanceof HoverTableRowTable) {
                HoverTableRowTable hoverTable = (HoverTableRowTable) table;
                if (row == hoverTable.getRollOverRowIndex() && !isSelected) {
                    setBackground(hoverTable.getRollOverColor());
                } else if (isSelected) {
                    setBackground(table.getSelectionBackground());
                    setForeground(table.getSelectionForeground());
                } else {
                    // 只有在状态列才设置特殊背景色
                    if (isStatusColumn(table, column)) {
                        // 获取状态列的值
                        Object statusValue = value; // 状态列的值就是当前单元格的值

                        // 根据状态设置背景色
                        if ("已完成".equals(statusValue)) {
                            setBackground(Color.GREEN);
                        } else if ("未完成".equals(statusValue)) {
                            setBackground(Color.RED);
                        } else {
                            setBackground(table.getBackground());
                        }
                    } else {
                        // 非状态列使用默认背景色
                        setBackground(table.getBackground());
                    }
                    setForeground(table.getForeground());
                }
            } else {
                // 处理选中状态
                if (isSelected) {
                    setBackground(table.getSelectionBackground());
                    setForeground(table.getSelectionForeground());
                } else {
                    // 只有在状态列才设置特殊背景色
                    if (isStatusColumn(table, column)) {
                        // 获取状态列的值
                        Object statusValue = value; // 状态列的值就是当前单元格的值

                        // 根据状态设置背景色
                        if ("已完成".equals(statusValue)) {
                            setBackground(Color.GREEN);
                        } else if ("未完成".equals(statusValue)) {
                            setBackground(Color.RED);
                        } else {
                            setBackground(table.getBackground());
                        }
                    } else {
                        // 非状态列使用默认背景色
                        setBackground(table.getBackground());
                    }
                    setForeground(table.getForeground());
                }
            }

            // 设置内边距，让内容看起来更美观
            setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

            return this;
        }
    }

    // 判断是否为状态列
    private boolean isStatusColumn(JTable table, int column) {
        try {
            String columnName = table.getColumnModel().getColumn(column).getHeaderValue().toString();
            return "状态".equals(columnName);
        } catch (Exception e) {
            // 如果无法获取列名，根据列索引判断（假设状态列是倒数第二列）
            return column == table.getColumnCount() - 2;
        }
    }
}
