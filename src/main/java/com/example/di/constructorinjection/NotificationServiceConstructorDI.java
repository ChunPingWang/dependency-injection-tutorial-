package com.example.di.constructorinjection;

import com.example.di.MessageService;

/**
 * 透過「建構子注入」(Constructor Injection) 實現依賴注入。
 *
 * 這是最推薦的 DI 方式，優點：
 * 1. 依賴關係在物件建立時就確定，不可變 (immutable)
 * 2. 必要的依賴一定會被提供（編譯期檢查）
 * 3. 容易撰寫單元測試（可注入 Mock 物件）
 * 4. 符合「依賴反轉原則」(Dependency Inversion Principle)
 */
public class NotificationServiceConstructorDI {

    // ✅ 依賴介面，而非具體實作
    private final MessageService messageService;

    /**
     * 透過建構子注入依賴。
     * 呼叫端決定要注入哪種 MessageService 實作。
     *
     * @param messageService 訊息服務實作
     */
    public NotificationServiceConstructorDI(MessageService messageService) {
        if (messageService == null) {
            throw new IllegalArgumentException("MessageService must not be null");
        }
        this.messageService = messageService;
    }

    public String notify(String message, String receiver) {
        return messageService.sendMessage(message, receiver);
    }
}
