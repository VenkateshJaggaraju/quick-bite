package com.quickchaat.notification.service.impl;

import com.quickchaat.notification.constants.Channels.SmsSender;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class LogSmsSender implements SmsSender {
    @Override
    public void send(String phone, String body) {
        log.info("[SMS to={}] {}", phone, body);
    }
}
