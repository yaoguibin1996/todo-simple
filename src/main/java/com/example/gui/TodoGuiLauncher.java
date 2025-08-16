package com.example.gui;

import com.example.gui.dialog.ForgotPasswordDialog;
import com.example.gui.dialog.MainUIDialog;
import com.example.gui.dialog.RegisterDialog;
import com.example.model.User;
import com.example.service.EmailService;
import com.example.service.RegisterService;
import com.example.service.TodoService;
import com.example.utils.CommonUtils;
import com.example.utils.PassWordUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.swing.*;
import java.awt.*;

/**
 * 启动Todo应用的GUI界面类。
 * <p>
 * 该类负责初始化并显示登录窗口，处理用户登录、注册和忘记密码等操作。
 * </p>
 */
@Component
public class TodoGuiLauncher {
    private static final Logger logger = LoggerFactory.getLogger(TodoGuiLauncher.class);

    @Autowired
    private PassWordUtils passWordUtils;
    @Resource
    private TodoService todoService;
    @Resource
    private EmailService emailService;
    @Resource
    private RegisterService registerService;
    @Resource
    private CommonUtils commonUtils;

    /**
     * 初始化并启动GUI界面。
     * <p>
     * 使用SwingUtilities.invokeLater确保在事件调度线程中执行GUI初始化。
     * 设置系统外观，并创建登录窗口，包括用户名输入框、密码输入框、登录按钮、注册按钮和忘记密码按钮。
     * </p>
     */
    @PostConstruct
    public void launch() {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            // 初始化窗口
            JFrame frame = new JFrame("TodoSimple");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(400, 300);
            // 设置窗口图标（添加在窗口初始化时）
            try {
                // 从资源目录加载图标
                Image icon = Toolkit.getDefaultToolkit().getImage(getClass().getResource("/icons/icon.png"));
                if (icon != null) {
                    frame.setIconImage(icon);
                } else {
                    logger.warn("图标文件未找到，请检查路径: /icons/icon.png");
                }
            } catch (Exception e) {
                logger.error("加载图标失败", e);
            }

            // 登录面板
            JPanel loginPanel = new JPanel(new GridBagLayout());
            // 创建用户名输入框
            JTextField usernameField = new JTextField(20);
            usernameField.setText("用户名或邮箱");
            usernameField.setForeground(Color.GRAY);

// 使用原子引用包装标志位，确保在匿名类中可变
            final boolean[] hasInput = {false};

// 添加键盘事件监听器
            usernameField.addKeyListener(new java.awt.event.KeyAdapter() {
                @Override
                public void keyTyped(java.awt.event.KeyEvent evt) {
                    // 第一次输入时清除提示文本
                    if (!hasInput[0]) {
                        // 如果当前是提示文本或为空，开始输入时清空
                        if ("用户名或邮箱".equals(usernameField.getText()) ||
                                usernameField.getText().isEmpty()) {
                            usernameField.setText("");
                            usernameField.setForeground(Color.BLACK);
                            hasInput[0] = true;
                        }
                    }
                }
            });

// 添加焦点事件监听器
            usernameField.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusLost(java.awt.event.FocusEvent evt) {
                    // 如果输入为空，恢复提示文本
                    if (usernameField.getText().isEmpty()) {
                        usernameField.setText("用户名或邮箱");
                        usernameField.setForeground(Color.GRAY);
                        hasInput[0] = false;
                    }
                }

                @Override
                public void focusGained(java.awt.event.FocusEvent evt) {
                    // 保持提示文本显示，直到用户开始输入
                }
            });



            JPasswordField passwordField = new JPasswordField(20);
            JButton loginButton = new JButton("登录");
            JButton registerButton = new JButton("注册");

            // 创建底部面板，用于放置“忘记密码”按钮
            JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            bottomPanel.setOpaque(false); // 保持透明，与背景一致
            JButton forgotPasswordButton = new JButton("忘记密码");
            forgotPasswordButton.setFont(new Font("宋体", Font.PLAIN, 10));
            forgotPasswordButton.setForeground(Color.GRAY);
            forgotPasswordButton.setBorderPainted(false);
            forgotPasswordButton.setContentAreaFilled(false);
            forgotPasswordButton.setFocusPainted(false);
            forgotPasswordButton.setHorizontalAlignment(SwingConstants.RIGHT);
            bottomPanel.add(forgotPasswordButton);

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);

            gbc.gridx = 0;
            gbc.gridy = 0;
            loginPanel.add(new JLabel("用户名:"), gbc);

            gbc.gridx = 1;
            loginPanel.add(usernameField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 1;
            loginPanel.add(new JLabel("密码:"), gbc);

            gbc.gridx = 1;
            loginPanel.add(passwordField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 2;
            gbc.gridwidth = 2;
            gbc.anchor = GridBagConstraints.CENTER;
            JPanel buttonPanel = new JPanel();
            buttonPanel.add(loginButton);
            buttonPanel.add(registerButton);
            loginPanel.add(buttonPanel, gbc);

            frame.add(loginPanel, BorderLayout.CENTER);
            frame.add(bottomPanel, BorderLayout.SOUTH);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            // 设置事件监听器
            // 登录按钮
            loginButton.addActionListener(e -> handleLogin(usernameField, passwordField, frame));
            // 注册按钮
            registerButton.addActionListener(e -> showRegisterDialog(frame));
            // 忘记密码按钮
            forgotPasswordButton.addActionListener(e -> showForgotPasswordDialog(frame));

        });
    }

    /**
     * 处理用户登录操作
     *
     * @param usernameField 用户名输入框组件
     * @param passwordField 密码输入框组件
     * @param frame 当前登录窗口框架
     */
    private void handleLogin(JTextField usernameField, JPasswordField passwordField, JFrame frame) {
        String username = usernameField.getText();
        char[] password = passwordField.getPassword();
        // 如果是提示文本状态或空值
        if ("用户名或邮箱".equals(username) || username.isEmpty()) {
            username = "";
        }

        try {
            // 验证用户
            User user = todoService.getUserByUsername(username);

            if (user != null && passWordUtils.verifyPassword(new String(password), user.getPasswordHash())) {
                // 登录成功
                frame.dispose();
                showMainUI(user.getId());
            } else {
                JOptionPane.showMessageDialog(frame, "用户名或密码错误");
            }
        } catch (Exception ex) {
            logger.error("登录失败: ", ex);
            JOptionPane.showMessageDialog(frame, "登录失败: " + ex.getMessage());
            SwingUtilities.invokeLater(this::launch);
        }
    }

    /**
     * 显示忘记密码对话框
     *
     * @param parent 父窗口框架
     */
    private void showForgotPasswordDialog(JFrame parent) {
        new ForgotPasswordDialog(parent, todoService, emailService, registerService, commonUtils).setVisible(true);
    }

    /**
     * 显示注册对话框
     *
     * @param parent 父窗口框架
     */
    private void showRegisterDialog(JFrame parent) {
        new RegisterDialog(parent, emailService, registerService, commonUtils).setVisible(true);
    }

    /**
     * 显示主界面
     *
     * @param userId 用户ID
     */
    private void showMainUI(Long userId) {
        new MainUIDialog(todoService, commonUtils, emailService, registerService, userId, this).setVisible(true);
    }

}
