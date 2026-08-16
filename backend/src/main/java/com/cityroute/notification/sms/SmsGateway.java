package com.cityroute.notification.sms;

/**
 * Outbound text messages. v1 is a log-only mock so demos never send real SMS.
 */
public interface SmsGateway {

    void send(String destination, String body);
}
