package com.example.di.interfaceinjection;

import com.example.di.MessageService;

/**
 * 透過「介面注入」(Interface Injection) 模式的消費者。
 * 本身也使用建構子注入，但由 Injector 統一管理建立過程。
 */
public class NotificationServiceInterfaceDI {

    private final MessageService messageService;

    public NotificationServiceInterfaceDI(MessageService messageService) {
        this.messageService = messageService;
    }

    public String notify(String message, String receiver) {
        return messageService.sendMessage(message, receiver);
    }
}
