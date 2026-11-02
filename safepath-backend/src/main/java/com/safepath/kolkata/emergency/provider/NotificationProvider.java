package com.safepath.kolkata.emergency.provider;

import com.safepath.kolkata.emergency.dto.DeliveryStatus;
import com.safepath.kolkata.emergency.entity.EmergencyContact;
import com.safepath.kolkata.emergency.entity.SosEvent;

public interface NotificationProvider {

    record DispatchResult(DeliveryStatus status, String reference) {}

    DispatchResult sendEmergencyAlert(EmergencyContact contact, SosEvent event);
}
