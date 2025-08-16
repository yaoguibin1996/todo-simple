// HoverTableRowTable.java
package com.example.gui.manager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class HoverTableRowTable extends JTable {
    private int rollOverRowIndex = -1;
    private Color rollOverColor;
    private Color originalColor;

    public HoverTableRowTable(DefaultTableModel tableModel) {
        super(tableModel);
        init();
    }

    private void init() {
        // 设置悬停颜色（比默认背景色稍深）
        originalColor = getBackground();
        rollOverColor = new Color(
                Math.max(0, originalColor.getRed() - 20),
                Math.max(0, originalColor.getGreen() - 20),
                Math.max(0, originalColor.getBlue() - 20)
        );

        // 添加鼠标移动监听器
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int row = rowAtPoint(e.getPoint());
                if (row != rollOverRowIndex) {
                    int previousRow = rollOverRowIndex;
                    rollOverRowIndex = row;
                    // 只重绘受影响的行
                    if (previousRow >= 0) {
                        repaint(getCellRect(previousRow, 0, true));
                    }
                    if (rollOverRowIndex >= 0) {
                        repaint(getCellRect(rollOverRowIndex, 0, true));
                    }
                }
            }
        });

        // 添加鼠标离开监听器
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                if (rollOverRowIndex >= 0) {
                    int oldRow = rollOverRowIndex;
                    rollOverRowIndex = -1;
                    repaint(getCellRect(oldRow, 0, true));
                }
            }
        });
    }

    public int getRollOverRowIndex() {
        return rollOverRowIndex;
    }

    public Color getRollOverColor() {
        return rollOverColor;
    }

    public Color getOriginalColor() {
        return originalColor;
    }
}
