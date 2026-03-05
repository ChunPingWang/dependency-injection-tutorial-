package com.example.di.nodependencyinjection;

import com.example.di.EmailService;

/**
 * 反面教材：沒有使用依賴注入的通知服務。
 *
 * 問題：
 * 1. EmailService 在類別內部直接 new，形成「緊耦合」(tight coupling)
 * 2. 無法在不修改原始碼的情況下替換為 SmsService 或其他實作
 * 3. 單元測試困難：無法注入 Mock 物件
 * 4. 違反「開放封閉原則」(Open-Closed Principle)
 */
public class NotificationServiceNoDI {

    // ❌ 直接在類別中建立依賴物件 — 這就是緊耦合
    private final EmailService emailService = new EmailService();

    public String notify(String message, String receiver) {
        return emailService.sendMessage(message, receiver);
    }
}
