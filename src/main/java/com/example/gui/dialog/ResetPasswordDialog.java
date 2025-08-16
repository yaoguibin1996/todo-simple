package com.example.gui.dialog;

import com.example.gui.TodoGuiLauncher;
import com.example.model.User;
import com.example.service.EmailService;
import com.example.service.RegisterService;
import com.example.service.TodoService;
import com.example.utils.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;

/**
 * 重置密码对话框类，用于用户通过邮箱验证码方式重置账户密码。
 * <p>
 * 该对话框提供邮箱输入、验证码发送、新密码设置等功能，支持用户在忘记密码时进行安全重置。
 */
public class ResetPasswordDialog extends JDialog {
    private static final Logger logger = LoggerFactory.getLogger(ResetPasswordDialog.class);

    private final Long userId;

    private final TodoService todoService;
    private CommonUtils commonUtils;
    private EmailService emailService;
    private RegisterService registerService;
    private JTextField emailField;
    private JTextField verificationCodeField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;

    /**
     * 构造方法，初始化重置密码对话框。
     *
     * @param parent           父级对话框窗口
     * @param todoService      任务服务实例，用于获取用户信息
     * @param userId           当前用户的唯一标识符
     * @param commonUtils      工具类实例，用于显示提示信息
     * @param emailService     邮件服务实例，用于发送验证码
     * @param registerService  注册服务实例，用于执行密码重置操作
     */
    public ResetPasswordDialog(JDialog parent, TodoService todoService, Long userId, CommonUtils commonUtils, EmailService emailService, RegisterService registerService) {
        super(parent, "重置密码", true);
        this.userId = userId;
        this.todoService = todoService;
        this.commonUtils = commonUtils;
        this.emailService = emailService;
        this.registerService = registerService;

        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setSize(400, 250);
        setLocationRelativeTo(parent);
    }

    /**
     * 初始化界面组件，包括标签、输入框和按钮，并设置布局约束。
     */
    private void initializeComponents() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;


        // 邮箱输入
        gbc.gridx = 0;
        gbc.gridy = 0;
        add(new JLabel("邮箱:"), gbc);
        gbc.gridx = 1;
        emailField = new JTextField(20);
        emailField.setToolTipText("未绑定邮箱？发送验证码将自动绑定");
        add(emailField, gbc);

        // 发送验证码按钮
        gbc.gridx = 2;
        gbc.gridy = 0;
        JButton sendCodeButton = new JButton("发送验证码");
        add(sendCodeButton, gbc);

        // 验证码输入
        gbc.gridx = 0;
        gbc.gridy = 1;
        add(new JLabel("验证码:"), gbc);
        gbc.gridx = 1;
        verificationCodeField = new JTextField(20);
        add(verificationCodeField, gbc);

        // 新密码
        gbc.gridx = 0;
        gbc.gridy = 2;
        add(new JLabel("新密码:"), gbc);
        gbc.gridx = 1;
        newPasswordField = new JPasswordField(20);
        add(newPasswordField, gbc);

        // 确认密码
        gbc.gridx = 0;
        gbc.gridy = 3;
        add(new JLabel("确认密码:"), gbc);
        gbc.gridx = 1;
        confirmPasswordField = new JPasswordField(20);
        add(confirmPasswordField, gbc);

        // 提交按钮
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton submitButton = new JButton("提交");
        add(submitButton, gbc);

        // 设置事件处理器
        sendCodeButton.addActionListener(e -> handleSendCode());
        submitButton.addActionListener(e -> handleSubmit());
    }

    /**
     * 设置界面布局（当前布局已在 initializeComponents 中完成）。
     */
    private void setupLayout() {
        // 布局已在initializeComponents中设置
    }

    /**
     * 设置事件处理器（当前事件处理已在 initializeComponents 中完成）。
     */
    private void setupEventHandlers() {
        // 事件处理已在initializeComponents中设置
    }

    /**
     * 处理“发送验证码”按钮点击事件。
     * <p>
     * 校验邮箱是否为空，若不为空则调用邮件服务发送验证码，并提示用户。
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
     * 处理“提交”按钮点击事件。
     * <p>
     * 对输入的邮箱、验证码、新密码和确认密码进行校验，若校验通过则调用服务完成密码重置。
     */
    private void handleSubmit() {
        String email = emailField.getText().trim();
        String verificationCode = verificationCodeField.getText().trim();
        String newPassword = new String(newPasswordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (email.isEmpty()) {
            commonUtils.showErrorMessage("邮箱不能为空");
            return;
        }

        if (verificationCode.isEmpty()) {
            commonUtils.showErrorMessage("验证码不能为空");
            return;
        }

        if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
            commonUtils.showErrorMessage("新密码不能为空");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            commonUtils.showErrorMessage("两次输入的密码不一致");
            return;
        }

        try {
            User user = todoService.getUserByUserId(userId);
            String username = user.getUsername();
            registerService.handleResetPassword(username, email, verificationCode, newPassword);
            commonUtils.showInfoMessage("密码重置成功");
            dispose();
        } catch (Exception ex) {
            logger.error("密码重置失败", ex);
            commonUtils.showErrorMessage("密码重置失败: " + ex.getMessage());
        }
    }

}
