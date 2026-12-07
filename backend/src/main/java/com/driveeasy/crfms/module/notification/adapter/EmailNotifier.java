package com.driveeasy.crfms.module.notification.adapter;

import com.driveeasy.crfms.module.notification.contract.INotifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class EmailNotifier implements INotifier {

    private static final Logger log = LoggerFactory.getLogger(EmailNotifier.class);

    @Override
    public void send(Long recipientId, String title, String message, String type) {
        log.info("[EMAIL DISPATCH] To userId={} | Subject: {} | Body: {}", recipientId, title, message);
    }
}
