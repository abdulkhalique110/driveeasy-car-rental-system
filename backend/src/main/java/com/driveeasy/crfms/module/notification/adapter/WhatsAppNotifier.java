package com.driveeasy.crfms.module.notification.adapter;

import com.driveeasy.crfms.module.notification.contract.INotifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class WhatsAppNotifier implements INotifier {

    private static final Logger log = LoggerFactory.getLogger(WhatsAppNotifier.class);

    @Override
    public void send(Long recipientId, String title, String message, String type) {
        log.info("[WHATSAPP DISPATCH] To userId={} | *{}*: {}", recipientId, title, message);
    }
}
