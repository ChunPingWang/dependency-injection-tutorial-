# Dependency Injection (依賴注入) 教學

> 以 Java 為範例，從零開始理解 Dependency Injection 的核心概念與實作方式。

## 目錄

- [什麼是依賴注入？](#什麼是依賴注入)
- [為什麼需要依賴注入？](#為什麼需要依賴注入)
- [核心概念](#核心概念)
- [架構圖](#架構圖)
- [類別圖](#類別圖)
- [循序圖](#循序圖)
- [四種實作方式](#四種實作方式)
- [專案結構](#專案結構)
- [快速開始](#快速開始)
- [測試驗證](#測試驗證)

---

## 什麼是依賴注入？

**依賴注入 (Dependency Injection, DI)** 是一種設計模式，將物件所需要的「依賴」從外部注入，而非由物件自己建立。

### 簡單比喻

想像你去餐廳吃飯：

| 方式 | 比喻 | 程式碼 |
|------|------|--------|
| **沒有 DI** | 自己進廚房煮菜 | `new EmailService()` 寫在類別裡面 |
| **有 DI** | 餐廳把菜端給你 | `EmailService` 從外部傳入建構子 |

### 一句話總結

> **「不要自己 new 依賴，讓別人給你。」**

---

## 為什麼需要依賴注入？

### 沒有 DI 的問題

```java
// ❌ 反面教材：緊耦合
public class NotificationService {
    // 直接 new —— 被綁死了！
    private final EmailService emailService = new EmailService();

    public void notify(String message, String receiver) {
        emailService.sendMessage(message, receiver);
    }
}
```

**問題：**
1. 無法替換成 SMS、LINE 或其他通知方式
2. 無法注入 Mock 物件進行單元測試
3. 違反開放封閉原則 (OCP)
4. 違反依賴反轉原則 (DIP)

### 有 DI 的好處

```java
// ✅ 正面教材：鬆耦合
public class NotificationService {
    private final MessageService messageService; // 依賴介面

    // 從外部注入！
    public NotificationService(MessageService messageService) {
        this.messageService = messageService;
    }
}
```

**好處：**
1. 可自由替換不同的實作 (Email / SMS / LINE)
2. 容易進行單元測試（注入 Mock）
3. 符合 SOLID 設計原則
4. 程式碼更靈活、更容易維護

---

## 核心概念

### SOLID 原則中與 DI 相關的兩個原則

| 原則 | 說明 | 與 DI 的關係 |
|------|------|-------------|
| **開放封閉原則 (OCP)** | 對擴展開放，對修改封閉 | 新增 `LineNotifyService` 不需修改 `NotificationService` |
| **依賴反轉原則 (DIP)** | 高階模組不應依賴低階模組，兩者都應依賴抽象 | `NotificationService` 依賴 `MessageService` 介面 |

### 控制反轉 (IoC) vs 依賴注入 (DI)

```
IoC (控制反轉) ── 一種設計思想
 └── DI (依賴注入) ── IoC 的一種實現方式
```

- **IoC**：物件的控制權（建立、管理）從程式碼轉移到外部容器
- **DI**：具體的做法 —— 透過建構子、Setter 或介面注入依賴

---

## 架構圖

### 整體架構

```
┌─────────────────────────────────────────────────────────┐
│                    應用程式 (Client)                       │
│                                                         │
│   ┌─────────────────────────────────────────────┐       │
│   │          NotificationService                │       │
│   │  ┌─────────────────────────────────────┐    │       │
│   │  │    MessageService (介面)             │    │       │
│   │  │    + sendMessage(msg, receiver)      │    │       │
│   │  └──────────────┬──────────────────────┘    │       │
│   │                 │ 依賴介面                    │       │
│   └─────────────────┼───────────────────────────┘       │
│                     │                                   │
│         ┌───────────┼───────────┐                       │
│         │           │           │                       │
│   ┌─────▼───┐ ┌─────▼───┐ ┌────▼────────┐              │
│   │  Email  │ │   SMS   │ │    LINE     │              │
│   │ Service │ │ Service │ │NotifyService│              │
│   └─────────┘ └─────────┘ └─────────────┘              │
│     具體實作      具體實作       具體實作                   │
└─────────────────────────────────────────────────────────┘
```

### 有 DI vs 無 DI 的對比

```
【無 DI — 緊耦合】                  【有 DI — 鬆耦合】

NotificationService                NotificationService
        │                                  │
        │ new (直接建立)                     │ 依賴注入 (介面)
        ▼                                  ▼
  EmailService                      <<MessageService>>
  (被綁死了!)                              │
                                ┌──────────┼──────────┐
                                ▼          ▼          ▼
                           EmailService SmsService LineService
                           (可替換!)    (可替換!)   (可替換!)
```

---

## 類別圖

### 完整類別圖 (UML Class Diagram)

```
┌──────────────────────────────────────────────────────────────────────┐
│                                                                      │
│                    <<interface>>                                      │
│               ┌──────────────────┐                                   │
│               │  MessageService  │                                   │
│               ├──────────────────┤                                   │
│               │ + sendMessage(   │                                   │
│               │     message: String,                                 │
│               │     receiver: String                                 │
│               │   ): String      │                                   │
│               └────────┬─────────┘                                   │
│                        │                                             │
│            implements  │  implements                                  │
│         ┌──────────────┼──────────────┐                              │
│         │              │              │                              │
│  ┌──────▼───────┐ ┌────▼─────┐ ┌─────▼──────────┐                   │
│  │ EmailService │ │SmsService│ │LineNotifyService│                   │
│  ├──────────────┤ ├──────────┤ ├────────────────-┤                   │
│  │+sendMessage()│ │+sendMsg()│ │ +sendMessage()  │                   │
│  └──────────────┘ └──────────┘ └────────────────-┘                   │
│                                                                      │
│  ┌─────────────────────────────────────┐                             │
│  │ NotificationServiceConstructorDI    │                             │
│  ├─────────────────────────────────────┤                             │
│  │ - messageService: MessageService    │─────────── uses ──────┐     │
│  ├─────────────────────────────────────┤                       │     │
│  │ + NotificationServiceConstructorDI( │               <<interface>> │
│  │     messageService: MessageService) │               MessageService│
│  │ + notify(message, receiver): String │                             │
│  └─────────────────────────────────────┘                             │
│                                                                      │
│          <<interface>>                                               │
│  ┌───────────────────────┐       ┌──────────────────────────────┐    │
│  │MessageServiceInjector │       │NotificationServiceInterfaceDI│    │
│  ├───────────────────────┤       ├──────────────────────────────┤    │
│  │+getNotificationService│──────▶│ - messageService             │    │
│  │  (): NotificationSvc  │create │ + notify(): String           │    │
│  └───────────┬───────────┘       └──────────────────────────────┘    │
│              │                                                       │
│       implements                                                     │
│     ┌────────┴──────────┐                                            │
│     │                   │                                            │
│ ┌───▼──────────────┐ ┌──▼───────────────┐                            │
│ │EmailServiceInject│ │SmsServiceInjector│                            │
│ └──────────────────┘ └──────────────────┘                            │
│                                                                      │
└──────────────────────────────────────────────────────────────────────┘
```

---

## 循序圖

### 1. 無 DI 的循序圖

```
Client                NotificationServiceNoDI         EmailService
  │                            │                          │
  │  new()                     │                          │
  │───────────────────────────▶│                          │
  │                            │  new EmailService()      │
  │                            │─────────────────────────▶│
  │                            │  (內部直接建立,緊耦合)     │
  │                            │◀─────────────────────────│
  │                            │                          │
  │  notify("Hello","user")    │                          │
  │───────────────────────────▶│                          │
  │                            │  sendMessage()           │
  │                            │─────────────────────────▶│
  │                            │     "Email sent to..."   │
  │                            │◀─────────────────────────│
  │     result                 │                          │
  │◀───────────────────────────│                          │
```

### 2. 建構子注入的循序圖

```
Client              MessageService(impl)    NotificationServiceConstructorDI
  │                        │                          │
  │  new EmailService()    │                          │
  │───────────────────────▶│                          │
  │  emailService          │                          │
  │◀───────────────────────│                          │
  │                        │                          │
  │  new NotificationService(emailService)            │
  │──────────────────────────────────────────────────▶│
  │                        │    保存 messageService    │
  │                        │◀─────────────────────────│
  │  service               │                          │
  │◀──────────────────────────────────────────────────│
  │                        │                          │
  │  service.notify("Hello", "user@example.com")      │
  │──────────────────────────────────────────────────▶│
  │                        │  sendMessage()           │
  │                        │◀─────────────────────────│
  │                        │  "Email sent to..."      │
  │                        │─────────────────────────▶│
  │  result                │                          │
  │◀──────────────────────────────────────────────────│
  │                        │                          │
  │  *** 替換成 SmsService ***                         │
  │                        │                          │
  │  new SmsService()      │                          │
  │───────────────────────▶│                          │
  │  smsService            │                          │
  │◀───────────────────────│                          │
  │                        │                          │
  │  new NotificationService(smsService)              │
  │──────────────────────────────────────────────────▶│
  │  service2              │                          │
  │◀──────────────────────────────────────────────────│
  │                        │                          │
  │  service2.notify("Hello", "0912345678")           │
  │──────────────────────────────────────────────────▶│
  │                        │  sendMessage()           │
  │                        │◀─────────────────────────│
  │                        │  "SMS sent to..."        │
  │                        │─────────────────────────▶│
  │  result                │                          │
  │◀──────────────────────────────────────────────────│
```

### 3. 介面注入的循序圖

```
Client           EmailServiceInjector    EmailService    NotificationServiceInterfaceDI
  │                      │                    │                      │
  │  new()               │                    │                      │
  │─────────────────────▶│                    │                      │
  │  injector            │                    │                      │
  │◀─────────────────────│                    │                      │
  │                      │                    │                      │
  │  getNotificationService()                 │                      │
  │─────────────────────▶│                    │                      │
  │                      │  new EmailService()│                      │
  │                      │───────────────────▶│                      │
  │                      │  emailService      │                      │
  │                      │◀──────────────────-│                      │
  │                      │                    │                      │
  │                      │  new NotificationService(emailService)    │
  │                      │──────────────────────────────────────────▶│
  │                      │                    │    service           │
  │                      │◀─────────────────────────────────────────-│
  │  service             │                    │                      │
  │◀─────────────────────│                    │                      │
  │                      │                    │                      │
  │  service.notify("Hello", "user@example.com")                    │
  │────────────────────────────────────────────────────────────────-▶│
  │                      │                    │  sendMessage()       │
  │                      │                    │◀─────────────────────│
  │                      │                    │  "Email sent..."     │
  │                      │                    │─────────────────────▶│
  │  result              │                    │                      │
  │◀────────────────────────────────────────────────────────────────-│
```

### 4. Spring IoC 容器的循序圖

```
Application        Spring IoC Container        AppConfig       Bean instances
    │                      │                       │                 │
    │  new AnnotationConfig│                       │                 │
    │  ApplicationContext  │                       │                 │
    │─────────────────────▶│                       │                 │
    │                      │  讀取 @Configuration   │                 │
    │                      │──────────────────────▶│                 │
    │                      │                       │                 │
    │                      │  呼叫 @Bean 方法       │                 │
    │                      │──────────────────────▶│                 │
    │                      │  messageService()     │                 │
    │                      │◀──────────────────────│                 │
    │                      │                       │  new EmailService
    │                      │                       │────────────────▶│
    │                      │                       │  emailService   │
    │                      │                       │◀────────────────│
    │                      │  notificationService()│                 │
    │                      │──────────────────────▶│                 │
    │                      │                       │  new Notification
    │                      │                       │  Service(email) │
    │                      │                       │────────────────▶│
    │                      │  Bean 建立完成         │                 │
    │                      │◀──────────────────────│                 │
    │  context             │                       │                 │
    │◀─────────────────────│                       │                 │
    │                      │                       │                 │
    │  getBean(Notific...) │                       │                 │
    │─────────────────────▶│                       │                 │
    │  service (Singleton) │                       │                 │
    │◀─────────────────────│                       │                 │
    │                      │                       │                 │
    │  service.notify()    │                       │                 │
    │─────────────────────────────────────────────────────────────-─▶│
    │  result              │                       │                 │
    │◀─────────────────────────────────────────────────────────────-─│
```

---

## 四種實作方式

### 方式一：無依賴注入 (反面教材)

```java
// ❌ 不推薦
public class NotificationServiceNoDI {
    private final EmailService emailService = new EmailService(); // 緊耦合！

    public String notify(String message, String receiver) {
        return emailService.sendMessage(message, receiver);
    }
}
```

**問題：** 想改用 SMS？必須修改原始碼。想寫單元測試？無法注入 Mock。

---

### 方式二：建構子注入 (最推薦)

```java
// ✅ 最推薦的方式
public class NotificationServiceConstructorDI {
    private final MessageService messageService; // 依賴介面

    public NotificationServiceConstructorDI(MessageService messageService) {
        this.messageService = messageService; // 從外部注入
    }

    public String notify(String message, String receiver) {
        return messageService.sendMessage(message, receiver);
    }
}
```

**使用方式：**
```java
// 使用 Email
var service = new NotificationServiceConstructorDI(new EmailService());

// 想改 SMS？只需換這一行！
var service = new NotificationServiceConstructorDI(new SmsService());

// 單元測試？用 Lambda 就行！
var mock = new NotificationServiceConstructorDI((msg, rcv) -> "MOCK");
```

**優點：**
- 依賴不可變 (final)
- 編譯時期檢查
- 最容易測試

---

### 方式三：介面注入

```java
// 注入器介面
public interface MessageServiceInjector {
    NotificationServiceInterfaceDI getNotificationService();
}

// Email 注入器
public class EmailServiceInjector implements MessageServiceInjector {
    @Override
    public NotificationServiceInterfaceDI getNotificationService() {
        return new NotificationServiceInterfaceDI(new EmailService());
    }
}
```

**使用方式：**
```java
MessageServiceInjector injector = new EmailServiceInjector();
var service = injector.getNotificationService();
service.notify("Hello", "user@example.com");
```

**適用場景：** 當建立依賴的邏輯比較複雜，需要集中管理時。

---

### 方式四：Spring 框架注入

```java
@Configuration
public class AppConfig {
    @Bean
    public MessageService messageService() {
        return new EmailService(); // 只需改這裡就能切換實作
    }

    @Bean
    public NotificationServiceSpringDI notificationService(MessageService messageService) {
        return new NotificationServiceSpringDI(messageService);
    }
}

@Service
public class NotificationServiceSpringDI {
    private final MessageService messageService;

    // Spring 自動注入！
    public NotificationServiceSpringDI(MessageService messageService) {
        this.messageService = messageService;
    }
}
```

**使用方式：**
```java
ApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);
var service = context.getBean(NotificationServiceSpringDI.class);
service.notify("Hello", "user@example.com");
```

**優點：** 框架自動管理所有 Bean 的生命週期與依賴關係。

---

## 四種方式比較

| 特性 | 無 DI | 建構子注入 | 介面注入 | Spring DI |
|------|-------|-----------|---------|-----------|
| 耦合度 | 緊耦合 | 鬆耦合 | 鬆耦合 | 鬆耦合 |
| 可測試性 | 差 | 優 | 優 | 優 |
| 可替換性 | 不可 | 容易 | 容易 | 容易 |
| 複雜度 | 低 | 低 | 中 | 中高 |
| 適用場景 | 原型/小工具 | 一般應用 | 工廠模式 | 企業級應用 |
| 推薦程度 | ❌ | ⭐⭐⭐ | ⭐⭐ | ⭐⭐⭐ |

---

## 專案結構

```
dependency-injection-tutorial/
├── pom.xml                                    # Maven 設定 (含 Spring 依賴)
├── compile.sh                                 # 編譯腳本 (純 Java，無需 Maven)
├── README.md                                  # 本文件
│
├── src/main/java/com/example/di/
│   ├── MessageService.java                    # 🔷 核心介面
│   ├── EmailService.java                      # 📧 Email 實作
│   ├── SmsService.java                        # 📱 SMS 實作
│   ├── LineNotifyService.java                 # 💬 LINE 實作
│   ├── DemoApplication.java                   # 🚀 示範主程式
│   │
│   ├── nodependencyinjection/                 # ❌ 反面教材
│   │   └── NotificationServiceNoDI.java
│   │
│   ├── constructorinjection/                  # ✅ 建構子注入
│   │   └── NotificationServiceConstructorDI.java
│   │
│   ├── interfaceinjection/                    # 🔌 介面注入
│   │   ├── MessageServiceInjector.java
│   │   ├── NotificationServiceInterfaceDI.java
│   │   ├── EmailServiceInjector.java
│   │   └── SmsServiceInjector.java
│   │
│   └── springinjection/                       # 🌱 Spring 框架注入
│       ├── AppConfig.java
│       └── NotificationServiceSpringDI.java
│
└── src/test/java/com/example/di/
    └── TestRunner.java                        # 🧪 測試執行器 (10 個測試案例)
```

---

## 快速開始

### 環境需求

- Java 17 或以上

### 編譯與執行

```bash
# 1. 編譯
./compile.sh

# 2. 執行示範程式
java -cp out com.example.di.DemoApplication

# 3. 執行測試
java -cp out com.example.di.TestRunner
```

### 使用 Maven (需要網路下載依賴)

```bash
# 編譯
mvn compile

# 執行測試
mvn test

# 執行示範
mvn exec:java -Dexec.mainClass="com.example.di.DemoApplication"
```

---

## 測試驗證

本專案包含 10 個測試案例，涵蓋所有 DI 模式：

| # | 測試案例 | 驗證內容 |
|---|---------|---------|
| 1 | 無 DI 只能用 Email | 驗證緊耦合的限制 |
| 2 | 建構子注入 EmailService | 驗證 Email 發送正確 |
| 3 | 建構子注入 SmsService | 驗證 SMS 發送正確 |
| 4 | 建構子注入 LineNotifyService | 驗證 LINE 通知正確 |
| 5 | Mock/Lambda 隔離測試 | 驗證可注入任意實作 |
| 6 | null 依賴拋出例外 | 驗證防禦性程式設計 |
| 7 | EmailServiceInjector | 驗證介面注入 Email |
| 8 | SmsServiceInjector | 驗證介面注入 SMS |
| 9 | 不同 Injector 不同行為 | 驗證多型替換性 |
| 10 | 所有實作符合介面契約 | 驗證 Liskov 替換原則 |

執行測試結果：

```
==========================================
  Dependency Injection 單元測試
==========================================

── 無依賴注入 (No DI) ──
  ✓ 只能使用 Email 發送

── 建構子注入 (Constructor Injection) ──
  ✓ 注入 EmailService
  ✓ 注入 SmsService — 同一個類別，不同行為
  ✓ 注入 LineNotifyService
  ✓ 使用 Mock/Lambda 進行隔離測試
  ✓ null 依賴應拋出 IllegalArgumentException

── 介面注入 (Interface Injection) ──
  ✓ EmailServiceInjector 注入 Email 服務
  ✓ SmsServiceInjector 注入 SMS 服務
  ✓ 不同的 Injector 產生不同行為的 Service

── 多型與替換性驗證 ──
  ✓ 所有 MessageService 實作都符合介面契約

==========================================
  測試結果：10 通過, 0 失敗, 共 10 個測試
==========================================
```

---

## 延伸學習

1. **Spring Boot** — 實際企業開發中最常用的 DI 框架
2. **Google Guice** — 輕量級 DI 框架
3. **Dagger 2** — Android 開發常用的編譯期 DI 框架
4. **CDI (Contexts and Dependency Injection)** — Java EE 標準

---

## License

MIT License
