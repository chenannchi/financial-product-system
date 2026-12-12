USE financial_product_db;

-- =========================================
-- 1. User 使用者資料表
-- =========================================
CREATE TABLE IF NOT EXISTS `User` (
    UserID VARCHAR(20) PRIMARY KEY COMMENT '使用者 ID',
    UserName VARCHAR(100) NOT NULL COMMENT '使用者名稱',
    Email VARCHAR(255) NOT NULL COMMENT '使用者電子郵件',
    Account VARCHAR(50) NOT NULL COMMENT '預設扣款帳號'
);

-- =========================================
-- 2. Product 金融商品資料表
-- =========================================
CREATE TABLE IF NOT EXISTS Product (
    `No` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '產品流水號',
    UserID VARCHAR(20) NOT NULL COMMENT '建立商品的使用者 ID',
    ProductName VARCHAR(150) NOT NULL COMMENT '產品名稱',
    Price DECIMAL(18, 0) NOT NULL,
    FeeRate DECIMAL(8, 6) NOT NULL COMMENT '手續費率，例如 0.1 代表 10%',

    CONSTRAINT fk_product_user
        FOREIGN KEY (UserID)
        REFERENCES `User`(UserID),

    CONSTRAINT chk_product_price CHECK (Price >= 0),
    CONSTRAINT chk_product_fee_rate CHECK (FeeRate >= 0)
);

-- =========================================
-- 3. LikeList 喜好清單資料表
-- =========================================
CREATE TABLE IF NOT EXISTS LikeList (
    SN BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '喜好清單流水序號',
    UserID VARCHAR(20) NOT NULL COMMENT '使用者 ID',
    ProductNo BIGINT NOT NULL COMMENT '產品流水號',
    PurchaseQuantity INT NOT NULL COMMENT '購買數量',
    Account VARCHAR(50) NOT NULL COMMENT '預計扣款帳號',
    TotalFee DECIMAL(18, 2) NOT NULL DEFAULT 0 COMMENT '總手續費用',
    TotalAmount DECIMAL(18, 2) NOT NULL DEFAULT 0 COMMENT '預計扣款總金額',

    CONSTRAINT fk_likelist_user
        FOREIGN KEY (UserID)
        REFERENCES `User`(UserID),

    CONSTRAINT fk_likelist_product
        FOREIGN KEY (ProductNo)
        REFERENCES Product(`No`),

    CONSTRAINT chk_purchase_quantity
        CHECK (PurchaseQuantity > 0),

    CONSTRAINT chk_total_fee
        CHECK (TotalFee >= 0),

    CONSTRAINT chk_total_amount
        CHECK (TotalAmount >= 0)
);
