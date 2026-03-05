package com.example.di.interfaceinjection;

/**
 * 注入器介面 — 定義「如何注入依賴」的契約。
 *
 * 介面注入 (Interface Injection) 的核心概念：
 * 由注入器負責建立依賴並注入到消費者中。
 */
public interface MessageServiceInjector {

    /**
     * 建立並回傳已注入依賴的消費者物件。
     *
     * @return 已配置好依賴的 NotificationServiceInterfaceDI 實例
     */
    NotificationServiceInterfaceDI getNotificationService();
}
