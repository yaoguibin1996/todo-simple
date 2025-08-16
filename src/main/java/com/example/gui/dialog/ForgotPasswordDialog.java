// src/main/java/com/example/gui/dialog/ForgotPasswordDialog.java
package com.example.gui.dialog;

import com.example.model.User;
import com.example.service.EmailService;
import com.example.service.RegisterService;
import com.example.service.TodoService;
import com.example.utils.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/**
 * 忘记密码对话框
 * 提供用户通过邮箱验证码重置密码的功能
 * @author ygb
 */
public class ForgotPasswordDialog extends JDialog {
    private static final Logger logger = LoggerFactory.getLogger(ForgotPasswordDialog.class);

    private final TodoService todoService;
    private final EmailService emailService;
    private final RegisterService registerService;
    private final CommonUtils commonUtils;

    private JTextField usernameField;
    private JTextField emailField;
    private JTextField verificationCodeField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;

    /**
     * 构造函数
     * @param parent 父窗口
     * @param todoService 任务服务
     * @param emailService 邮箱服务
     * @param registerService 注册服务
     * @param commonUtils 通用工具类
     */
    public ForgotPasswordDialog(JFrame parent, TodoService todoService, EmailService emailService,
                                RegisterService registerService, CommonUtils commonUtils) {
        super(parent, "找回密码", true);
        this.todoService = todoService;
        this.emailService = emailService;
        this.registerService = registerService;
        this.commonUtils = commonUtils;

        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setSize(400, 250);
        setLocationRelativeTo(parent);
    }

    /**
     * 初始化界面组件
     */
    private void initializeComponents() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 用户名输入
        gbc.gridx = 0;
        gbc.gridy = 0;
        add(new JLabel("用户名:"), gbc);
        gbc.gridx = 1;
        usernameField = new JTextField(20);
        add(usernameField, gbc);

        // 邮箱输入
        gbc.gridx = 0;
        gbc.gridy = 1;
        add(new JLabel("邮箱:"), gbc);
        gbc.gridx = 1;
        emailField = new JTextField(20);
        emailField.setToolTipText("未绑定邮箱？发送验证码将自动绑定");
        add(emailField, gbc);

        // 发送验证码按钮
        gbc.gridx = 2;
        gbc.gridy = 1;
        JButton sendCodeButton = new JButton("发送验证码");
        add(sendCodeButton, gbc);

        // 验证码输入
        gbc.gridx = 0;
        gbc.gridy = 2;
        add(new JLabel("验证码:"), gbc);
        gbc.gridx = 1;
        verificationCodeField = new JTextField(20);
        add(verificationCodeField, gbc);

        // 新密码
        gbc.gridx = 0;
        gbc.gridy = 3;
        add(new JLabel("新密码:"), gbc);
        gbc.gridx = 1;
        newPasswordField = new JPasswordField(20);
        add(newPasswordField, gbc);

        // 确认密码
        gbc.gridx = 0;
        gbc.gridy = 4;
        add(new JLabel("确认密码:"), gbc);
        gbc.gridx = 1;
        confirmPasswordField = new JPasswordField(20);
        add(confirmPasswordField, gbc);

        // 提交按钮
        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton submitButton = new JButton("提交");
        add(submitButton, gbc);

        // 设置事件处理器
        sendCodeButton.addActionListener(e -> handleSendCode());
        submitButton.addActionListener(e -> handleSubmit());
        usernameField.addFocusListener(new UsernameFocusListener());
    }

    /**
     * 设置界面布局
     */
    private void setupLayout() {
        // 布局已在initializeComponents中设置
    }

    /**
     * 设置事件处理器
     */
    private void setupEventHandlers() {
        // 事件处理已在initializeComponents中设置
    }

    /**
     * 处理发送验证码按钮点击事件
     */
    private void handleSendCode() {
        String email = emailField.getText().trim();
        if (email.isEmpty()) {
            commonUtils.showErrorMessage("请输入邮箱");
            return;
        }
        try {
            boolean reset = emailService.sendVerificationCode(email, "reset");
            if (reset) {
                commonUtils.showInfoMessage("验证码已发送至邮箱");
            }
        } catch (Exception ex) {
            logger.error("发送验证码失败", ex);
            commonUtils.showErrorMessage("发送验证码失败: " + ex.getMessage());
        }
    }

    /**
     * 处理提交按钮点击事件
     */
    private void handleSubmit() {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String verificationCode = verificationCodeField.getText().trim();
        String newPassword = new String(newPasswordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        // 验证用户名是否为空
        if (username.isEmpty()) {
            commonUtils.showErrorMessage("用户名不能为空");
            return;
        }

        // 验证邮箱是否为空
        if (email.isEmpty()) {
            commonUtils.showErrorMessage("邮箱不能为空");
            return;
        }

        // 验证验证码是否为空
        if (verificationCode.isEmpty()) {
            commonUtils.showErrorMessage("验证码不能为空");
            return;
        }

        // 验证密码是否为空
        if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
            commonUtils.showErrorMessage("新密码不能为空");
            return;
        }

        // 验证两次输入的密码是否一致
        if (!newPassword.equals(confirmPassword)) {
            commonUtils.showErrorMessage("两次输入的密码不一致");
            return;
        }

        try {
            registerService.handleResetPassword(username, email, verificationCode, newPassword);
            commonUtils.showInfoMessage("密码重置成功");
            dispose();
        } catch (Exception ex) {
            logger.error("密码重置失败", ex);
            commonUtils.showErrorMessage("密码重置失败: " + ex.getMessage());
        }
    }

    /**
     * 用户名输入框失去焦点监听器
     * 用于验证用户是否存在
     */
    private class UsernameFocusListener extends FocusAdapter {
        @Override
        public void focusLost(FocusEvent e) {
            String username = usernameField.getText().trim();
            if (username.isEmpty()) {
                return;
            }

            try {
                User user = todoService.getUserByUsername(username);
                if (user == null) {
                    commonUtils.showErrorMessage("用户不存在，请先注册");
                }
            } catch (Exception ex) {
                logger.error("检查用户是否存在失败", ex);
                commonUtils.showErrorMessage("系统错误，请稍后再试");
            }
        }
    }
}
