package com.example.gui.render;

import javax.swing.*;
import java.awt.*;

public class SelectedCheckBoxIcon implements Icon {
    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 红色背景
        g2d.setColor(new Color(200, 50, 50));
        g2d.fillRoundRect(x, y, 12, 12, 4, 4);

        // 白色对钩（使用更平滑的路径）
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // 对钩路径点
        int[] xPoints = {x + 2, x + 5, x + 11};
        int[] yPoints = {y + 6, y + 9, y + 2};

        // 绘制对钩
        g2d.drawPolyline(xPoints, yPoints, 3);

        g2d.dispose();
    }


    @Override
    public int getIconWidth() {
        return 16;
    }

    @Override
    public int getIconHeight() {
        return 16;
    }
}
