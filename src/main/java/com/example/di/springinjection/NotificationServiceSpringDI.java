package com.example.di.springinjection;

import com.example.di.MessageService;

// ====================================================================
// 注意：此檔案展示 Spring 框架的 DI 方式。
// 需要 spring-context 依賴才能編譯。
// 編譯純 Java 範例時，請參考 compile.sh 腳本（排除此目錄）。
// ====================================================================

// @Service  ← Spring 註解，標記為服務層元件
public class NotificationServiceSpringDI {

    private final MessageService messageService;

    // Spring 會自動注入符合型別的 Bean（建構子注入）
    // @Autowired  ← Spring 4.3+ 單一建構子時可省略此註解
    public NotificationServiceSpringDI(MessageService messageService) {
        this.messageService = messageService;
    }

    public String notify(String message, String receiver) {
        return messageService.sendMessage(message, receiver);
    }
}
