# 金融商品喜好紀錄系統

Java 21、Spring Boot、Maven、MySQL 8.4 後端實作題。資料庫腳本位於 `DB/`，後端位於 `backend/`。

## 執行前準備

請先安裝並啟動 MySQL 8.4，並確認本機可透過 `localhost:3306` 連線。你需要一個有建立資料庫、資料表及 Stored Procedures 權限的 MySQL 帳號。

### 建立資料庫與預存程序

使用 MySQL Workbench 連線到本機 MySQL，依序開啟並執行以下腳本中的全部內容：

1. `DB/01_create_database.sql`：建立 `financial_product_db`。
2. `DB/02_create_tables.sql`：建立資料表。
3. `DB/03_insert_data.sql`：加入範例使用者、商品及喜好資料。
4. `DB/04_stored_procedures.sql`：建立四個 Stored Procedures。

`03_insert_data.sql` 會新增範例資料，請勿重複執行，以免重複新增資料。`04_stored_procedures.sql` 會先刪除同名程序再建立，重新執行會重建這四個程序。

## 設定並啟動後端

1. 在 IntelliJ IDEA 開啟 `backend/`，等待 Maven 載入依賴，並確認使用 Java 21。
2. 開啟 **Run → Edit Configurations…**，選擇後端啟動設定。若尚未建立，新增 Spring Boot 或 Application 設定，主類別選 `com.esun.financial.BackendApplication`。
3. 在 **Environment variables** 設定資料庫帳密：
   - `DB_PASSWORD`：必填，填入你自己的 MySQL 密碼。
   - `DB_USERNAME`：選填；未設定時預設為 `root`。
4. 儲存設定後按 **Run** 啟動後端。

後端的資料庫連線位址目前設定為 `localhost:3306`。若 MySQL 位於其他主機或使用不同連接埠，請調整 `backend/src/main/resources/application.properties` 的 `spring.datasource.url`。

## 本機環境變數說明

`backend/.env.example` 僅供參考，列出需要的變數名稱。此專案目前沒有自動載入 `.env` 的設定；請依上方步驟在 IntelliJ 設定環境變數。請勿將真實資料庫密碼寫入 README 或提交到 Git。

## 範例登入使用者

完成資料庫初始化並執行 `DB/03_insert_data.sql` 後，可在前端登入頁使用以下帳號：

- 使用者 ID：`A1236456789`
- 密碼：不需要（目前為 MVP 假登入）

前端只檢查使用者 ID 不可空白；要查到資料庫中的範例喜好商品，請使用上述種子資料中的 ID。
