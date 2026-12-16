# Java 多人聊天室

用 Java 原生 TCP Socket 實作的命令列聊天室。伺服器為每條連線分配數字 ID，通知現有成員有人加入，並依收件 ID 決定訊息要送給誰。

## 操作方式

| 操作 | 用戶端選項 | 伺服器收到的格式 | 收件人 |
| --- | --- | --- | --- |
| 群發 | 1 | `[-1]hello` | 全部連線，包含自己 |
| 私訊 | 2，接著輸入 ID | `[2]hello` | ID 為 2 的連線 |
| 結束 | 在訊息欄輸入 `exit` | 用戶端關閉 Socket | 本機 |

`server.java` 以每條連線一個執行緒的方式讀取訊息，透過 `castmsg` 和 `sendPrivate` 分送。`client.java` 將鍵盤輸入與接收訊息分到不同執行緒。

## 執行本機測試

需要 JDK，在 JDK 21 測過。從專案根目錄執行下列指令。測試只在本機回送介面建立臨時連接埠，不需啟動互動式伺服器。

```sh
mkdir out
javac -proc:none -encoding UTF-8 -d out server.java client.java tests/LoopbackCheck.java
java -cp out LoopbackCheck
```

測試依序接入三個模擬用戶端，檢查初始 ID、加入通知及群發。第二個用戶端傳私訊給第三個，再送出另一則群發，藉由三端的接收順序檢查私訊只出現在指定端。全部通過時會印出 `PASS`。

## 手動試用

編譯後在一個終端執行 `java -cp out server`，再於其他終端分別執行 `java -cp out client`。用戶端預設連到本機 5050 埠。原始伺服器會監聽所有介面，建議在隔離的開發環境中操作。

## 專案範圍

2023 年網路程式設計實作。兩個 Java 主檔保留原始邏輯，`tests/LoopbackCheck.java` 是整理時補上的回歸測試。尚未處理斷線後移除用戶端、無效訊息格式和大量同時連線時的共享資料同步。此版本適合展示訊息傳遞機制。
