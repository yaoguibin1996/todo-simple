package com.example.gui.dialog;

import com.example.service.EmailService;
import com.example.service.RegisterService;
import com.example.utils.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

/**
 * 注册对话框类，提供用户注册界面和相关功能逻辑。
 * 包括用户名、邮箱、验证码、密码等输入项，并处理注册和发送验证码操作。
 */
public class RegisterDialog extends JDialog {
    private static final Logger logger = LoggerFactory.getLogger(RegisterDialog.class);

    private final EmailService emailService;
    private final RegisterService registerService;
    private final CommonUtils commonUtils;

    private JTextField usernameField;
    private JTextField emailField;
    private JTextField verificationCodeField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;

    /**
     * 构造函数，初始化注册对话框。
     *
     * @param parent 父窗口(JFrame)，用于设置模态对话框的父级
     * @param emailService 邮件服务类，用于发送验证码
     * @param registerService 注册服务类，用于处理注册逻辑
     * @param commonUtils 工具类，用于显示提示信息
     */
    public RegisterDialog(JFrame parent, EmailService emailService,
                          RegisterService registerService, CommonUtils commonUtils) {
        super(parent, "注册", true);
        this.emailService = emailService;
        this.registerService = registerService;
        this.commonUtils = commonUtils;

        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setSize(400, 320);
        setLocationRelativeTo(parent);
    }

    /**
     * 初始化界面组件，包括文本框、标签、按钮等，并设置布局。
     */
    private void initializeComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 用户名
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("用户名:"), gbc);
        gbc.gridx = 1;
        usernameField = new JTextField(20);
        panel.add(usernameField, gbc);

        // 邮箱
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("邮箱:"), gbc);
        gbc.gridx = 1;
        emailField = new JTextField(20);
        panel.add(emailField, gbc);

        // 验证码
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("验证码:"), gbc);
        gbc.gridx = 1;
        JPanel codePanel = new JPanel(new BorderLayout(5, 0));
        verificationCodeField = new JTextField(15);
        JButton sendVerificationCodeButton = new JButton("发送验证码");
        codePanel.add(verificationCodeField, BorderLayout.CENTER);
        codePanel.add(sendVerificationCodeButton, BorderLayout.EAST);
        panel.add(codePanel, gbc);

        // 密码
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("密码:"), gbc);
        gbc.gridx = 1;
        passwordField = new JPasswordField("",20);
        panel.add(passwordField, gbc);

        // 确认密码
        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(new JLabel("确认密码:"), gbc);
        gbc.gridx = 1;
        confirmPasswordField = new JPasswordField(20);
        panel.add(confirmPasswordField, gbc);

        // 注册按钮
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton registerButton = new JButton("注册");
        panel.add(registerButton, gbc);

        add(panel);

        // 设置事件处理器
        registerButton.addActionListener(e -> handleRegister());
        sendVerificationCodeButton.addActionListener(e -> handleSendVerificationCode());
    }

    /**
     * 设置布局（当前布局已在initializeComponents中完成）。
     */
    private void setupLayout() {
        // 布局已在initializeComponents中设置
    }

    /**
     * 设置事件处理器（当前事件处理已在initializeComponents中完成）。
     */
    private void setupEventHandlers() {
        // 事件处理已在initializeComponents中设置
    }

    /**
     * 处理注册按钮点击事件，验证输入并调用注册服务。
     */
    private void handleRegister() {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        char[] password = passwordField.getPassword();
        char[] confirmPassword = confirmPasswordField.getPassword();
        String verificationCode = verificationCodeField.getText().trim();

        // 检查是否有空字段
        if (username.isEmpty()) {
            commonUtils.showErrorMessage("用户名不能为空");
            return;
        }
        // 校验用户名必须是字母、数字、下划线
        if (!username.matches("[a-zA-Z0-9_]+")) {
            commonUtils.showErrorMessage("用户名必须是字母、数字、下划线");
            return;
        }

        if (!email.isEmpty() && verificationCode.isEmpty()) {
            commonUtils.showErrorMessage("填写了邮箱，则必须填写验证码");
            return;
        }
        // 校验密码强度
        if (!registerService.checkPasswordStrength(new String(password))) {
            commonUtils.showErrorMessage("密码不能少于8位，须包含字母，数字，特殊符号三类中的两类");
            return;
        }

        try {
            boolean registerResult = registerService.handleRegister(username, email, new String(password), new String(confirmPassword), verificationCode);
            if (registerResult){
                commonUtils.showInfoMessage("注册成功");
            }
            dispose();
        } catch (Exception ex) {
            logger.error("注册失败", ex);
            commonUtils.showErrorMessage("注册失败，"+ex.getMessage());
        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(confirmPassword, '\0');
        }
    }

    /**
     * 处理发送验证码按钮点击事件，调用邮件服务发送验证码。
     */
    private void handleSendVerificationCode() {
        String email = emailField.getText().trim();
        if (!email.isEmpty()) {
            try {
                boolean sendResult = emailService.sendVerificationCode(email, "register");
                if (sendResult) {
                    commonUtils.showInfoMessage("验证码已发送至邮箱");
                }
            }catch (Exception ex){
                logger.error("发送验证码失败", ex);
                commonUtils.showErrorMessage("发送验证码失败: " + ex.getMessage());
            }

        } else {
            commonUtils.showErrorMessage("请先填写邮箱");
        }
    }
}
