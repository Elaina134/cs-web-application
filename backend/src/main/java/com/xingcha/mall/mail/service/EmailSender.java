package com.xingcha.mall.mail.service;

import com.xingcha.mall.mail.entity.EmailLog;
import com.xingcha.mall.mail.mapper.EmailLogMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 邮件发送与失败重试。
 */
@Service
public class EmailSender {

    private static final Logger log = LoggerFactory.getLogger(EmailSender.class);

    private final EmailLogMapper emailLogMapper;
    private final JavaMailSender mailSender;
    private final String mailUsername;
    private final String mailPassword;

    public EmailSender(EmailLogMapper emailLogMapper, JavaMailSender mailSender,
                       @Value("${spring.mail.username:}") String mailUsername,
                       @Value("${spring.mail.password:}") String mailPassword) {
        this.emailLogMapper = emailLogMapper;
        this.mailSender = mailSender;
        this.mailUsername = mailUsername;
        this.mailPassword = mailPassword;
    }

    @Async
    public void sendAsync(Long emailLogId) {
        send(emailLogId);
    }

    public void send(Long emailLogId) {
        if (!StringUtils.hasText(mailUsername) || !StringUtils.hasText(mailPassword)) {
            return;
        }
        EmailLog emailLog = emailLogMapper.findById(emailLogId);
        if (emailLog == null || "SENT".equals(emailLog.getStatus())) {
            return;
        }
        if (emailLog.getRetryCount() != null && emailLog.getRetryCount() >= 3) {
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(mailUsername);
            message.setTo(emailLog.getToEmail());
            message.setSubject(emailLog.getSubject());
            message.setText(emailLog.getContent());
            mailSender.send(message);
            emailLogMapper.markSent(emailLog.getId(), LocalDateTime.now());
        } catch (Exception ex) {
            String error = ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage();
            if (error.length() > 500) {
                error = error.substring(0, 500);
            }
            emailLogMapper.markFailed(emailLog.getId(), error);
            log.warn("Send email failed, id={}", emailLog.getId(), ex);
        }
    }

    @Scheduled(fixedDelay = 60_000, initialDelay = 30_000)
    public void retryPending() {
        if (!StringUtils.hasText(mailUsername) || !StringUtils.hasText(mailPassword)) {
            return;
        }
        List<EmailLog> pending = emailLogMapper.findRetryable(20);
        for (EmailLog emailLog : pending) {
            send(emailLog.getId());
        }
    }
}
