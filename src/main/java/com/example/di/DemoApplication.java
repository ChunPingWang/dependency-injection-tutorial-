package com.example.di;

import com.example.di.constructorinjection.NotificationServiceConstructorDI;
import com.example.di.interfaceinjection.EmailServiceInjector;
import com.example.di.interfaceinjection.MessageServiceInjector;
import com.example.di.interfaceinjection.NotificationServiceInterfaceDI;
import com.example.di.interfaceinjection.SmsServiceInjector;
import com.example.di.nodependencyinjection.NotificationServiceNoDI;

/**
 * 示範應用程式 — 展示各種依賴注入方式的差異。
 */
public class DemoApplication {

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("  Dependency Injection 教學示範");
        System.out.println("========================================\n");

        // ── 1. 沒有依賴注入 ──
        System.out.println("【1. 沒有依賴注入 (No DI)】");
        NotificationServiceNoDI noDI = new NotificationServiceNoDI();
        System.out.println(noDI.notify("Hello!", "user@example.com"));
        System.out.println("→ 問題：被綁死在 EmailService，無法替換\n");

        // ── 2. 建構子注入 ──
        System.out.println("【2. 建構子注入 (Constructor Injection)】");
        NotificationServiceConstructorDI emailNotifier =
                new NotificationServiceConstructorDI(new EmailService());
        System.out.println(emailNotifier.notify("Hello!", "user@example.com"));

        NotificationServiceConstructorDI smsNotifier =
                new NotificationServiceConstructorDI(new SmsService());
        System.out.println(smsNotifier.notify("Hello!", "0912345678"));

        NotificationServiceConstructorDI lineNotifier =
                new NotificationServiceConstructorDI(new LineNotifyService());
        System.out.println(lineNotifier.notify("Hello!", "line-user"));
        System.out.println("→ 優點：靈活、可測試、鬆耦合\n");

        // ── 3. 介面注入 ──
        System.out.println("【3. 介面注入 (Interface Injection)】");
        MessageServiceInjector emailInjector = new EmailServiceInjector();
        NotificationServiceInterfaceDI service1 = emailInjector.getNotificationService();
        System.out.println(service1.notify("Hello!", "user@example.com"));

        MessageServiceInjector smsInjector = new SmsServiceInjector();
        NotificationServiceInterfaceDI service2 = smsInjector.getNotificationService();
        System.out.println(service2.notify("Hello!", "0912345678"));
        System.out.println("→ 優點：注入邏輯集中管理\n");

        // ── 4. Spring 框架注入（概念說明）──
        System.out.println("【4. Spring 框架注入 (Spring DI)】");
        System.out.println("→ Spring 使用 IoC 容器自動管理 Bean 的建立與注入");
        System.out.println("→ 開發者只需宣告 @Configuration、@Bean、@Service 等註解");
        System.out.println("→ 框架會在啟動時自動掃描、建立並注入所有依賴");
        System.out.println("→ 詳見 springinjection/ 目錄中的程式碼與 README.md 說明\n");

        System.out.println("========================================");
        System.out.println("  示範結束");
        System.out.println("========================================");
    }
}
