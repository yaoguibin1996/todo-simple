package com.example.utils;

import com.example.constant.GlobalConstant;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ButtonUtils {
    public static JButton createVerticalButton(JButton button, String iconPath) {
        // 1. 设置图标
        Image icon = Toolkit.getDefaultToolkit().getImage(ButtonUtils.class.getResource(iconPath));
        button.setIcon(new ImageIcon(icon));

        // 3. 设置图标对齐（顶部对齐）
        button.setVerticalAlignment(SwingConstants.TOP);

        // 4. 设置文字对齐（下方居中）
        button.setHorizontalTextPosition(SwingConstants.CENTER);
        button.setVerticalTextPosition(SwingConstants.BOTTOM);

        // 5. 设置按钮样式（保持透明背景）
        button.setOpaque(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        // 6. 调整按钮尺寸
//        button.setPreferredSize(new Dimension(80, 60));


        // 7. 调整内边距（避免文字贴边）
        button.setMargin(new Insets(GlobalConstant.ZERO_DISTANCE, 20, 0, 20));

        // 8. 设置字体大小（可选）
        Font originalFont = button.getFont();
        Font smallFont = originalFont.deriveFont(originalFont.getSize2D() - 2f);
        button.setFont(smallFont);

        // 9. 添加悬停效果（可选）
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(240, 240, 240));
                button.setOpaque(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(null);
                button.setOpaque(false);
            }
        });

        return button;
    }


}
