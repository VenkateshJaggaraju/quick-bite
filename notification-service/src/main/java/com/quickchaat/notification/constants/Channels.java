package com.quickchaat.notification.constants;

public final class Channels {
    private Channels() {
    }

    public interface EmailSender {
        void send(String to, String subject, String body);
    }

    public interface SmsSender {
        void send(String phone, String body);
    }

}
