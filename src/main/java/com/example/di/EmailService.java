package com.example.di;

/**
 * Email 訊息服務實作。
 * 實作 MessageService 介面，透過 Email 方式發送訊息。
 */
public class EmailService implements MessageService {

    @Override
    public String sendMessage(String message, String receiver) {
        // 實際專案中，這裡會呼叫 SMTP 伺服器發送郵件
        return String.format("Email sent to [%s]: %s", receiver, message);
    }
}
