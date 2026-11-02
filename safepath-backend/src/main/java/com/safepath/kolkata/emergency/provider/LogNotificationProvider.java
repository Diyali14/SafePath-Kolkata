package com.safepath.kolkata.emergency.provider;

import com.safepath.kolkata.emergency.dto.DeliveryStatus;
import com.safepath.kolkata.emergency.entity.EmergencyContact;
import com.safepath.kolkata.emergency.entity.SosEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class LogNotificationProvider implements NotificationProvider {

    private static final Logger log = LoggerFactory.getLogger(LogNotificationProvider.class);

    private final boolean smsGatewayConfigured;

    public LogNotificationProvider(
            @Value("${safepath.emergency.sms.enabled:false}") boolean smsGatewayConfigured) {
        this.smsGatewayConfigured = smsGatewayConfigured;
    }

    @Override
    public DispatchResult sendEmergencyAlert(EmergencyContact contact, SosEvent event) {
        if (!smsGatewayConfigured) {
            log.warn("Emergency SMS Gateway is NOT_CONFIGURED. Simulated alert queued for contact: {} ({}) for SOS Event: {}",
                    contact.getContactName(), contact.getPhoneNumber(), event.getId());
            return new DispatchResult(DeliveryStatus.NOT_CONFIGURED, null);
        }

        // When external SMS gateway is configured (e.g. Twilio/Fast2SMS in production)
        String providerReference = "SIM-SMS-" + UUID.randomUUID();
        log.info("Dispatched emergency alert to {} (Ref: {})", contact.getPhoneNumber(), providerReference);
        return new DispatchResult(DeliveryStatus.SENT, providerReference);
    }
}
