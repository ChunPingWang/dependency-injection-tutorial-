package com.example.di;

/**
 * LINE Notify 通知服務實作。
 * 實作 MessageService 介面，透過 LINE 發送通知。
 */
public class LineNotifyService implements MessageService {

    @Override
    public String sendMessage(String message, String receiver) {
        // 實際專案中，這裡會呼叫 LINE Notify API
        return String.format("LINE notification sent to [%s]: %s", receiver, message);
    }
}
