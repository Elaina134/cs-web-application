package com.xingcha.mall.mail.service;

import com.xingcha.mall.mail.event.EmailCreatedEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 事务提交后发送邮件。
 */
@Component
public class EmailDispatchListener {

    private final EmailSender emailSender;

    public EmailDispatchListener(EmailSender emailSender) {
        this.emailSender = emailSender;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onEmailCreated(EmailCreatedEvent event) {
        emailSender.sendAsync(event.emailLogId());
    }
}
