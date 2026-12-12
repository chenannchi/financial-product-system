
USE financial_product_db;

-- =========================================
-- 1. 新增使用者資料
-- =========================================
INSERT INTO `User` (UserID, UserName, Email, Account)
VALUES
('A1236456789', '王小明', 'test@email.com', '1111999666'),
('B1234567890', '陳小華', 'test2@email.com', '2222888777');

-- 2. 新增金融商品資料
INSERT INTO Product (UserID, ProductName, Price, FeeRate)
VALUES
('A1236456789', '基金A', 10000, 0.01),
('A1236456789', '基金B', 20000, 0.02),
('B1234567890', '基金C', 30000, 0.01);

-- =========================================
-- 3. 新增喜好清單資料
-- =========================================
INSERT INTO LikeList
(UserID, ProductNo, PurchaseQuantity, Account, TotalFee, TotalAmount)
VALUES
('A1236456789', 1, 2, '1111999666', 200.00, 20200.00),
('A1236456789', 2, 1, '1111999666', 400.00, 20400.00),
('B1234567890', 1, 3, '2222888777', 300.00, 30300.00);
