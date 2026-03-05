package com.example.di;

/**
 * SMS 簡訊服務實作。
 * 實作 MessageService 介面，透過簡訊方式發送訊息。
 */
public class SmsService implements MessageService {

    @Override
    public String sendMessage(String message, String receiver) {
        // 實際專案中，這裡會呼叫簡訊 API
        return String.format("SMS sent to [%s]: %s", receiver, message);
    }
}
