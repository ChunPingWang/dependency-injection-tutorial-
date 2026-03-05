package com.example.di.interfaceinjection;

import com.example.di.EmailService;

/**
 * Email 服務注入器。
 * 負責建立 EmailService 並注入到 NotificationService 中。
 */
public class EmailServiceInjector implements MessageServiceInjector {

    @Override
    public NotificationServiceInterfaceDI getNotificationService() {
        return new NotificationServiceInterfaceDI(new EmailService());
    }
}
