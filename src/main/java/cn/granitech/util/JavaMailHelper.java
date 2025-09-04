package cn.granitech.util;

import cn.granitech.exception.ServiceException;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.List;
import java.util.Properties;

public class JavaMailHelper {
    /**
     * 发送邮件核心方法
     *
     * @param host        SMTP服务器地址
     * @param port        SMTP端口
     * @param useSSL      是否使用SSL加密
     * @param useSTARTTLS 是否使用STARTTLS加密
     * @param username    发件账号
     * @param password    发件密码
     * @param toEmails    收件人列表
     * @param subject     邮件主题
     * @param content     邮件内容
     * @param isHtml      是否为HTML内容
     */
    public static void sendEmail(String host, int port, boolean useSSL, boolean useSTARTTLS,
                                 String username, String password, List<String> toEmails,
                                 String subject, String content, boolean isHtml)
            throws MessagingException {
        // 参数校验
        validateParameters(host, port, useSSL, useSTARTTLS, username, password, toEmails);
        // 创建邮件配置
        Properties props = createMailProperties(host, port, useSSL, useSTARTTLS);
        // 创建邮件会话
        Session session = createMailSession(props, username, password);
        // 构建邮件消息
        Message message = buildEmailMessage(session, username, toEmails, subject, content, isHtml);
        // 发送邮件
        Transport.send(message);
    }

    private static void validateParameters(String host, int port, boolean useSSL,
                                           boolean useSTARTTLS, String username,
                                           String password, List<String> toEmails) {
        if (host == null || host.isEmpty()) {
            throw new ServiceException("SMTP服务器未配置！");
        }
        if (port <= 0 || port > 65535) {
            throw new ServiceException(String.format("SMTP服务器端口异常:%s", port));
        }
        if (useSSL && useSTARTTLS) {
            throw new ServiceException("无法同时启用SSL和STARTTLS");
        }
        if (username == null || username.isEmpty()) {
            throw new ServiceException("邮件发送账号未配置！");
        }
        if (password == null || password.isEmpty()) {
            throw new ServiceException("发送账号密码未配置！");
        }
        if (toEmails == null || toEmails.isEmpty()) {
            throw new ServiceException("邮件接收账号未配置！");
        }
    }

    private static Properties createMailProperties(String host, int port,
                                                   boolean useSSL, boolean useSTARTTLS) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", port);
        if (useSSL) {
            props.put("mail.smtp.ssl.enable", "true");
            props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
            props.put("mail.smtp.socketFactory.port", port);
        } else if (useSTARTTLS) {
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.starttls.required", "true");
        }
        // 解决部分邮件服务器证书校验问题
        props.put("mail.smtp.ssl.trust", host);
        return props;
    }

    private static Session createMailSession(Properties props,
                                             String username, String password) {
        return Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });
    }

    private static Message buildEmailMessage(Session session, String fromEmail,
                                             List<String> toEmails, String subject,
                                             String content, boolean isHtml)
            throws MessagingException {
        Message message = new MimeMessage(session);

        // 设置发件人
        message.setFrom(new InternetAddress(fromEmail));

        // 设置收件人
        InternetAddress[] addresses = toEmails.stream()
                .map(email -> {
                    try {
                        return new InternetAddress(email);
                    } catch (Exception e) {
                        throw new ServiceException("无效的邮件地址: " + email);
                    }
                })
                .toArray(InternetAddress[]::new);
        message.setRecipients(Message.RecipientType.TO, addresses);

        // 设置邮件主题和内容
        message.setSubject(subject);
        setMessageContent(message, content, isHtml);

        return message;
    }

    private static void setMessageContent(Message message, String content,
                                          boolean isHtml) throws MessagingException {
        if (isHtml) {
            message.setContent(content, "text/html; charset=utf-8");
        } else {
            message.setText(content);
        }
    }
}
