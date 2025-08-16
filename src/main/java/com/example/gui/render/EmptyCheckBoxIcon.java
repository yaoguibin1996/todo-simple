// CheckBoxIcon.java
package com.example.gui.render;

import javax.swing.*;
import java.awt.*;

public class EmptyCheckBoxIcon implements Icon {
    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 灰色边框
        g2d.setColor(new Color(180, 180, 180));
        g2d.fillRoundRect(x, y, 12, 12, 4, 4);
        g2d.setColor(Color.GRAY);
        g2d.drawRect(x, y, 12, 12);
        g2d.dispose();
    }

    @Override
    public int getIconWidth() {
        return 12;
    }

    @Override
    public int getIconHeight() {
        return 12;
    }
}
