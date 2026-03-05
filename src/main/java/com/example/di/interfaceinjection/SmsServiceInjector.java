package com.example.di.interfaceinjection;

import com.example.di.SmsService;

/**
 * SMS 服務注入器。
 * 負責建立 SmsService 並注入到 NotificationService 中。
 */
public class SmsServiceInjector implements MessageServiceInjector {

    @Override
    public NotificationServiceInterfaceDI getNotificationService() {
        return new NotificationServiceInterfaceDI(new SmsService());
    }
}
