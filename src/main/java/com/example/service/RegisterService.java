package com.example.service;

import com.example.model.User;
import com.example.utils.CommonUtils;
import com.example.utils.PassWordUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.regex.Pattern;

/**
 * @author ygb
 */
@Service
public class RegisterService {
    private static final Logger logger = LogManager.getLogger(RegisterService.class);


    @Resource
    private EmailService emailService;
    @Resource
    private TodoService todoService;
    @Resource
    private PassWordUtils passWordUtils;

    private static final Pattern LETTER_PATTERN = Pattern.compile(".*[a-zA-Z]+.*");
    private static final Pattern DIGIT_PATTERN = Pattern.compile(".*\\d.*");
    private static final Pattern SPECIAL_CHAR_PATTERN = Pattern.compile(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]+.*");

    /**
     * 处理用户注册逻辑
     *
     * @param username        用户名
     * @param email           邮箱地址（可选）
     * @param rawPassword     原始密码
     * @param confirmPassword 确认密码
     * @param verificationCode 验证码（如果填写了邮箱则必须提供）
     * @return 注册是否成功
     * @throws IllegalArgumentException 当输入参数不合法时抛出
     * @throws RuntimeException         当注册过程中发生异常时抛出
     */
    public boolean handleRegister(String username, String email,
                                  String rawPassword, String confirmPassword,
                                  String verificationCode) {
        // 输入验证
        if (StringUtils.isBlank(username) || StringUtils.isBlank(rawPassword)) {
            logger.warn("用户名或密码为空");
            throw new IllegalArgumentException("用户名和密码不能为空");
        }

        if (!rawPassword.equals(confirmPassword)) {
            logger.warn("两次输入的密码不一致");
            throw new IllegalArgumentException("两次输入的密码不一致");
        }

        // 验证邮箱格式（符合项目规范）
        if (StringUtils.isNotBlank(email) && !emailService.isValidEmail(email)) {
            logger.warn("邮箱格式不正确: {}", email);
            throw new IllegalArgumentException("邮箱格式不正确");
        }

        // 验证验证码（如果填写了邮箱和验证码）
        if (StringUtils.isNotBlank(email) && StringUtils.isBlank(verificationCode)) {
            logger.warn("请填写验证码");
            throw new IllegalArgumentException("请填写验证码");
        }

        // 验证验证码
        if (StringUtils.isNotBlank(email) && StringUtils.isNotBlank(verificationCode)) {
            if (!emailService.verifyCode(email.trim(), verificationCode.trim())) {
                logger.warn("验证码无效或已过期: {}", verificationCode);
                throw new IllegalArgumentException("验证码无效或已过期");
            }
        }

        // 检查用户名是否已存在
        User existingUser = todoService.getUserByUsername(username.trim());

        if (existingUser != null) {
            logger.warn("用户名已存在: {}", username);
            throw new IllegalArgumentException("用户名已存在");
        }

        try {
            String passwordHash = passWordUtils.hashPassword(rawPassword.trim());
            // 创建新用户
            User newUser = new User();
            newUser.setUsername(username.trim());
            newUser.setPasswordHash(passwordHash);
            newUser.setEmail(StringUtils.isNotBlank(email) ? email.trim() : null);
            todoService.createUser(newUser);
            logger.info("注册成功: {}", username);
            return true;
        } catch (Exception e) {
            logger.error("注册失败", e);
            throw new RuntimeException("注册失败: " + e.getMessage(), e);
        }
    }

    /**
     * 处理用户重置密码逻辑
     *
     * @param username    用户名
     * @param email       邮箱地址
     * @param code        验证码
     * @param newPassword 新密码
     * @throws IllegalArgumentException 当输入参数不合法时抛出
     * @throws RuntimeException         当验证码错误或用户不存在时抛出
     */
    public void handleResetPassword(String username, String email, String code, String newPassword) {
        // 参数校验
        if (StringUtils.isBlank(username) || StringUtils.isBlank(email) ||
                StringUtils.isBlank(code) || StringUtils.isBlank(newPassword)) {
            throw new IllegalArgumentException("所有字段都必须填写");
        }

        // 1. 校验验证码是否正确
        if (!emailService.verifyCode(email, code)) {
            throw new RuntimeException("验证码错误");
        }

        // 2. 查询用户是否存在
        User user = todoService.getUserByUsername(username);
        if (user == null) {
            logger.warn("用户不存在，请先注册: {}", username);
            throw new RuntimeException("用户不存在,请先注册");
        }

        // 3. 如果未绑定邮箱，自动绑定该邮箱
        if (user.getEmail() == null) {
            logger.info("为用户 {} 自动绑定邮箱: {}", username, email);
            todoService.updateEmail(user.getId(), email);
        }

        // 4. 更新密码
        String encodedPassword = passWordUtils.hashPassword(newPassword);
        todoService.updatePasswordByUser(username, encodedPassword);
    }

    /**
     * 检查密码强度是否符合要求
     * 密码长度应在8到128之间，并且至少包含字母、数字、特殊字符中的两种类型
     *
     * @param s 待检查的密码字符串
     * @return 密码强度是否符合要求
     */
    public boolean checkPasswordStrength(String s) {
        if (s == null || s.length() < 8 || s.length() > 128) {
            return false;
        }

        int typeCount = 0;

        if (LETTER_PATTERN.matcher(s).matches()) {
            typeCount++;
        }

        if (DIGIT_PATTERN.matcher(s).matches()) {
            typeCount++;
        }

        if (SPECIAL_CHAR_PATTERN.matcher(s).matches()) {
            typeCount++;
        }

        return typeCount >= 2;
    }
}
