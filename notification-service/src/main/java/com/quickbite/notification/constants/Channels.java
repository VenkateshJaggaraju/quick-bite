package com.quickbite.notification.constants;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

public final class Channels {
    private Channels() {
    }

    public interface EmailSender {
        void send(String to, String subject, String body);
    }

    public interface SmsSender {
        void send(String phone, String body);
    }

    /**
     * Dev implementations. Replace with SES / SendGrid / Twilio / MSG91 beans; nothing else changes.
     */
    @Component
    @Slf4j
    public static class LogEmailSender implements EmailSender {
        public void send(String to, String subject, String body) {
            log.info("[EMAIL to={}] {} - {}", to, subject, body);
        }
    }

    @Component
    @Slf4j
    public static class LogSmsSender implements SmsSender {
        public void send(String phone, String body) {
            log.info("[SMS to={}] {}", phone, body);
        }
    }
}
