package com.example.di;

import com.example.di.constructorinjection.NotificationServiceConstructorDI;
import com.example.di.interfaceinjection.*;
import com.example.di.nodependencyinjection.NotificationServiceNoDI;

/**
 * 簡易測試執行器 — 不需要外部測試框架即可驗證所有 DI 模式。
 * 使用斷言 (assert) 來驗證每個測試案例。
 */
public class TestRunner {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("  Dependency Injection 單元測試");
        System.out.println("==========================================\n");

        // ── 測試群組 1：無 DI ──
        testGroup("無依賴注入 (No DI)");
        test("只能使用 Email 發送", () -> {
            NotificationServiceNoDI service = new NotificationServiceNoDI();
            String result = service.notify("Test", "user@example.com");
            assertEqual(result, "Email sent to [user@example.com]: Test");
        });

        // ── 測試群組 2：建構子注入 ──
        testGroup("建構子注入 (Constructor Injection)");

        test("注入 EmailService", () -> {
            NotificationServiceConstructorDI service =
                    new NotificationServiceConstructorDI(new EmailService());
            String result = service.notify("Hello", "user@example.com");
            assertEqual(result, "Email sent to [user@example.com]: Hello");
        });

        test("注入 SmsService — 同一個類別，不同行為", () -> {
            NotificationServiceConstructorDI service =
                    new NotificationServiceConstructorDI(new SmsService());
            String result = service.notify("Hello", "0912345678");
            assertEqual(result, "SMS sent to [0912345678]: Hello");
        });

        test("注入 LineNotifyService", () -> {
            NotificationServiceConstructorDI service =
                    new NotificationServiceConstructorDI(new LineNotifyService());
            String result = service.notify("Hello", "line-user");
            assertEqual(result, "LINE notification sent to [line-user]: Hello");
        });

        test("使用 Mock/Lambda 進行隔離測試", () -> {
            // DI 讓我們可以輕鬆使用 Lambda 或匿名類別作為 Mock
            MessageService mockService = (message, receiver) ->
                    "MOCK: " + message + " -> " + receiver;
            NotificationServiceConstructorDI service =
                    new NotificationServiceConstructorDI(mockService);
            String result = service.notify("Test", "anyone");
            assertEqual(result, "MOCK: Test -> anyone");
        });

        test("null 依賴應拋出 IllegalArgumentException", () -> {
            try {
                new NotificationServiceConstructorDI(null);
                fail("應該拋出 IllegalArgumentException");
            } catch (IllegalArgumentException e) {
                // 預期的例外
                assertTrue(e.getMessage().contains("must not be null"),
                        "錯誤訊息應包含 'must not be null'");
            }
        });

        // ── 測試群組 3：介面注入 ──
        testGroup("介面注入 (Interface Injection)");

        test("EmailServiceInjector 注入 Email 服務", () -> {
            MessageServiceInjector injector = new EmailServiceInjector();
            NotificationServiceInterfaceDI service = injector.getNotificationService();
            String result = service.notify("Hello", "user@example.com");
            assertEqual(result, "Email sent to [user@example.com]: Hello");
        });

        test("SmsServiceInjector 注入 SMS 服務", () -> {
            MessageServiceInjector injector = new SmsServiceInjector();
            NotificationServiceInterfaceDI service = injector.getNotificationService();
            String result = service.notify("Hello", "0912345678");
            assertEqual(result, "SMS sent to [0912345678]: Hello");
        });

        test("不同的 Injector 產生不同行為的 Service", () -> {
            NotificationServiceInterfaceDI emailService =
                    new EmailServiceInjector().getNotificationService();
            NotificationServiceInterfaceDI smsService =
                    new SmsServiceInjector().getNotificationService();

            String emailResult = emailService.notify("Hi", "test@mail.com");
            String smsResult = smsService.notify("Hi", "0900000000");

            assertTrue(emailResult.startsWith("Email sent to"),
                    "Email 結果應以 'Email sent to' 開頭");
            assertTrue(smsResult.startsWith("SMS sent to"),
                    "SMS 結果應以 'SMS sent to' 開頭");
            assertNotEqual(emailResult, smsResult);
        });

        // ── 測試群組 4：驗證多型與替換性 ──
        testGroup("多型與替換性驗證");

        test("所有 MessageService 實作都符合介面契約", () -> {
            MessageService[] services = {
                    new EmailService(),
                    new SmsService(),
                    new LineNotifyService()
            };
            for (MessageService service : services) {
                String result = service.sendMessage("test", "receiver");
                assertTrue(result != null && !result.isEmpty(),
                        service.getClass().getSimpleName() + " 應回傳非空結果");
                assertTrue(result.contains("receiver"),
                        service.getClass().getSimpleName() + " 結果應包含收件人");
                assertTrue(result.contains("test"),
                        service.getClass().getSimpleName() + " 結果應包含訊息內容");
            }
        });

        // ── 結果摘要 ──
        System.out.println("\n==========================================");
        System.out.printf("  測試結果：%d 通過, %d 失敗, 共 %d 個測試%n",
                passed, failed, passed + failed);
        System.out.println("==========================================");

        if (failed > 0) {
            System.exit(1);
        }
    }

    // ── 測試工具方法 ──

    private static void testGroup(String name) {
        System.out.printf("%n── %s ──%n", name);
    }

    private static void test(String name, Runnable testCase) {
        try {
            testCase.run();
            passed++;
            System.out.printf("  ✓ %s%n", name);
        } catch (Exception e) {
            failed++;
            System.out.printf("  ✗ %s — %s%n", name, e.getMessage());
        }
    }

    private static void assertEqual(Object actual, Object expected) {
        if (!expected.equals(actual)) {
            throw new AssertionError(
                    String.format("期望 [%s] 但實際為 [%s]", expected, actual));
        }
    }

    private static void assertNotEqual(Object a, Object b) {
        if (a.equals(b)) {
            throw new AssertionError("兩個值不應相等: " + a);
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void fail(String message) {
        throw new AssertionError(message);
    }

    // Custom AssertionError to avoid confusion with java.lang.AssertionError
    private static class AssertionError extends RuntimeException {
        AssertionError(String message) {
            super(message);
        }
    }
}
