package com.example.di.springinjection;

import com.example.di.EmailService;
import com.example.di.MessageService;

// ====================================================================
// 注意：此檔案展示 Spring 框架的 DI 配置方式。
// 需要 spring-context 依賴才能編譯。
// 編譯純 Java 範例時，請參考 compile.sh 腳本（排除此目錄）。
// ====================================================================

// @Configuration  ← Spring 註解
public class AppConfig {

    // @Bean  ← 宣告一個由 Spring 容器管理的 Bean
    public MessageService messageService() {
        return new EmailService();
    }

    // @Bean
    public NotificationServiceSpringDI notificationService(MessageService messageService) {
        return new NotificationServiceSpringDI(messageService);
    }
}
