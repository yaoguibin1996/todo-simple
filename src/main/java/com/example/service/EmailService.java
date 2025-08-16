// EmailService.java
package com.example.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import javax.mail.*;
import javax.mail.internet.*;

@Service
public class EmailService {
    private static final Logger logger = LogManager.getLogger(EmailService.class);

    // 邮箱格式验证正则表达式
    private static final String EMAIL_PATTERN =
        "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
    private static final Pattern pattern = Pattern.compile(EMAIL_PATTERN);

    @Value("${email.sender.address}")
    private String senderEmail;

    @Value("${email.sender.authCode}")
    private String authCode;

    @Autowired
    private TodoService todoService;

    // 存储验证码信息，使用线程安全的ConcurrentHashMap
    private final Map<String, Map<String, Object>> verificationCodes = new ConcurrentHashMap<>();

    private String generateVerificationCode() {
        Random random = new Random();
        return String.format("%06d", random.nextInt(999999));
    }

    public boolean sendVerificationCode(String recipientEmail, String emailType) {
        // 验证邮箱格式
        if (!isValidEmail(recipientEmail)) {
            throw new IllegalArgumentException("邮箱格式不正确");
        }

        String code = generateVerificationCode();
        String subject = "";
        String content = "";

        if ("register".equals(emailType)) {
            // 如果是注册先判断邮箱是否已绑定其他用户
            if (todoService.getUserByEmail(recipientEmail)) {
                throw new RuntimeException("该邮箱已绑定其他用户");
            }
            subject = "TodoSimple 注册验证码";
            content = String.format("您正在注册TodoSimple账号，验证码为：%s", code);
        } else {
            subject = "TodoSimple 密码重置验证码";
            content = String.format("您正在重置TodoSimple账号密码，验证码为：%s", code);
        }

        // 存储验证码信息
        Map<String, Object> codeInfo = new HashMap<>();
        codeInfo.put("code", code);
        codeInfo.put("expireTime", System.currentTimeMillis() + 5 * 60 * 1000); // 5分钟有效期
        verificationCodes.put(recipientEmail, codeInfo);

        return sendEmail(recipientEmail, subject, content);
    }

    private boolean sendEmail(String recipientEmail, String subject, String content) {
        Properties props = new Properties();
        String host = "smtp.qq.com";
        props.put("mail.smtp.host", host);
        int port = 465;
        props.put("mail.smtp.socketFactory.port", String.valueOf(port));
        props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.port", String.valueOf(port));

        Session session = Session.getDefaultInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(senderEmail, authCode);
            }
        });

        try {
            Message message = new MimeMessage(session);
            String senderName = "TodoSimple系统";
            message.setFrom(new InternetAddress(senderEmail, senderName));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject(subject);

            String htmlContent = String.format("<html><body><h2>%s</h2><p>%s</p></body></html>", subject, content);
            message.setContent(htmlContent, "text/html; charset=utf-8");
            Transport.send(message);
            // 存储邮件发送记录
            todoService.saveEmail(senderEmail, recipientEmail, content, 1, new Date());
            return true;
        } catch (MessagingException e) {
            logger.error("发送邮件失败: {}", e.getMessage(), e);
            todoService.saveEmail(senderEmail, recipientEmail, e.getMessage(), 0, new Date());
            return false;
        } catch (Exception e) {
            logger.error("发送邮件时发生未知错误: {}", e.getMessage(), e);
            todoService.saveEmail(senderEmail, recipientEmail, "未知错误: " + e.getMessage(), 0, new Date());
            return false;
        }
    }

    public boolean verifyCode(String email, String code) {
        if (!verificationCodes.containsKey(email)) {
            return false;
        }

        Map<String, Object> codeInfo = verificationCodes.get(email);
        long expireTime = (long) codeInfo.get("expireTime");
        String storedCode = (String) codeInfo.get("code");

        if (System.currentTimeMillis() > expireTime) {
            // 清理过期验证码
            verificationCodes.remove(email);
            return false;
        }

        return storedCode.equals(code);
    }

    public boolean isValidEmail(String email) {
        // 使用正则表达式验证邮箱格式
        if (email == null || email.isEmpty()) {
            return false;
        }
        return pattern.matcher(email).matches();
    }
}
