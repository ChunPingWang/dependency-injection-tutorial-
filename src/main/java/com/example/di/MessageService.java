package com.example.di;

/**
 * 訊息服務介面 - 定義發送訊息的契約。
 * 這是依賴注入的核心：透過介面來定義行為，而非依賴具體實作。
 */
public interface MessageService {

    /**
     * 發送訊息給指定的收件人。
     *
     * @param message 訊息內容
     * @param receiver 收件人
     * @return 發送結果描述
     */
    String sendMessage(String message, String receiver);
}
