
package com.hrportal.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
public class PortalMailService {

    private static final Logger log =
            LoggerFactory.getLogger(PortalMailService.class);

    public record MailEvent(String recipient, String title, String body) {}

    private final ApplicationEventPublisher events;
    private final BrevoEmailService emailService;

    public PortalMailService(
            ApplicationEventPublisher events,
            BrevoEmailService emailService) {

        this.events = events;
        this.emailService = emailService;
    }

    public void sendAfterCommit(String recipient, String title, String body) {

        if (recipient == null || recipient.isBlank()) {
            return;
        }

        events.publishEvent(new MailEvent(recipient, title, body));
    }

    @Async("portalMailExecutor")
    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT,
            fallbackExecution = true)
    public void deliver(MailEvent event) {

        try {

            emailService.sendEmail(
                    event.recipient(),
                    "HR Portal - " + event.title(),
                    event.body() + "\n\nRegards,\nHR Portal Team"
            );

        } catch (Exception ex) {

            log.warn(
                    "Portal notification email failed: {}",
                    ex.getClass().getSimpleName());
        }
    }
}


///==========================================

//package com.hrportal.service;
//
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.ApplicationEventPublisher;
//import org.springframework.mail.SimpleMailMessage;
//import org.springframework.mail.javamail.JavaMailSender;
//import org.springframework.scheduling.annotation.Async;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.event.TransactionPhase;
//import org.springframework.transaction.event.TransactionalEventListener;
//
//@Service
//public class PortalMailService {
//    private static final Logger log = LoggerFactory.getLogger(PortalMailService.class);
//    public record MailEvent(String recipient, String title, String body) {}
//    private final ApplicationEventPublisher events;
//    private final JavaMailSender sender;
//    @Value("${spring.mail.username:}") private String from;
//
//    public PortalMailService(ApplicationEventPublisher events, JavaMailSender sender) {
//        this.events = events;
//        this.sender = sender;
//    }
//
//    public void sendAfterCommit(String recipient, String title, String body) {
//        if (recipient == null || recipient.isBlank()) return;
//        events.publishEvent(new MailEvent(recipient, title, body));
//    }
//
//    @Async("portalMailExecutor")
//    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
//    public void deliver(MailEvent event) {
//        try {
//            SimpleMailMessage mail = new SimpleMailMessage();
//            if (!from.isBlank()) mail.setFrom(from);
//            mail.setTo(event.recipient());
//            mail.setSubject("HR Portal - " + event.title());
//            mail.setText(event.body() + "\n\nRegards,\nHR Portal Team");
//            sender.send(mail);
//        } catch (Exception ex) {
//            log.warn("Portal notification email failed: {}", ex.getClass().getSimpleName());
//        }
//    }
//}
