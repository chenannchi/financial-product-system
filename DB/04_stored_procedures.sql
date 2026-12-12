
USE financial_product_db;


-- =========================================
-- 1. 查詢使用者喜好的金融商品清單
-- =========================================

DROP PROCEDURE IF EXISTS sp_get_favorite_products;

DELIMITER //

CREATE PROCEDURE sp_get_favorite_products(
    IN p_UserID VARCHAR(20)
)
BEGIN
    SELECT
        p.ProductName,
        l.Account AS PlannedDebitAccount,
        l.TotalFee,
        l.TotalAmount,
        u.Account AS DebitAccount,
        u.Email
    FROM LikeList l
    INNER JOIN `User` u
        ON l.UserID = u.UserID
    INNER JOIN Product p
        ON l.ProductNo = p.`No`
    WHERE l.UserID = p_UserID
    ORDER BY l.SN;
END //

DELIMITER ;



-- =========================================
-- 2. 新增使用者喜好的金融商品
-- =========================================

DROP PROCEDURE IF EXISTS sp_add_favorite_product;

DELIMITER //

CREATE PROCEDURE sp_add_favorite_product(
    IN p_UserID VARCHAR(20),
    IN p_ProductNo BIGINT,
    IN p_PurchaseQuantity INT,
    IN p_Account VARCHAR(50)
)
BEGIN
    DECLARE v_Price DECIMAL(18, 2);
    DECLARE v_FeeRate DECIMAL(8, 6);
    DECLARE v_TotalFee DECIMAL(18, 2);
    DECLARE v_TotalAmount DECIMAL(18, 2);
    DECLARE v_UserCount INT DEFAULT 0;
    DECLARE v_ProductCount INT DEFAULT 0;

    -- 發生錯誤時回復交易
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    -- 驗證購買數量
    IF p_PurchaseQuantity IS NULL OR p_PurchaseQuantity <= 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Purchase quantity must be greater than zero';
    END IF;

    -- 驗證扣款帳號
    IF p_Account IS NULL OR TRIM(p_Account) = '' THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Account cannot be empty';
    END IF;

    -- 確認使用者存在
    SELECT COUNT(*)
    INTO v_UserCount
    FROM `User`
    WHERE UserID = p_UserID;

    IF v_UserCount = 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'User does not exist';
    END IF;

    -- 確認商品存在並取得價格及手續費率
    SELECT COUNT(*)
    INTO v_ProductCount
    FROM Product
    WHERE `No` = p_ProductNo;

    IF v_ProductCount = 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Product does not exist';
    END IF;

    SELECT Price, FeeRate
    INTO v_Price, v_FeeRate
    FROM Product
    WHERE `No` = p_ProductNo;

    -- 計算手續費與預計扣款金額
    SET v_TotalFee = ROUND(
        v_Price * p_PurchaseQuantity * v_FeeRate, 2
    );

    SET v_TotalAmount = ROUND(
        v_Price * p_PurchaseQuantity + v_TotalFee, 2
    );

    START TRANSACTION;

    INSERT INTO LikeList (
        UserID,
        ProductNo,
        PurchaseQuantity,
        Account,
        TotalFee,
        TotalAmount
    )
    VALUES (
        p_UserID,
        p_ProductNo,
        p_PurchaseQuantity,
        p_Account,
        v_TotalFee,
        v_TotalAmount
    );

    COMMIT;

    -- 回傳新增結果
    SELECT
        LAST_INSERT_ID() AS SN,
        p_UserID AS UserID,
        p_ProductNo AS ProductNo,
        p_PurchaseQuantity AS PurchaseQuantity,
        v_TotalFee AS TotalFee,
        v_TotalAmount AS TotalAmount;

END //

DELIMITER ;


-- =========================================
-- 3. 修改使用者喜好的金融商品
-- =========================================

DROP PROCEDURE IF EXISTS sp_update_favorite_product;

DELIMITER //

CREATE PROCEDURE sp_update_favorite_product(
    IN p_SN BIGINT,
    IN p_PurchaseQuantity INT,
    IN p_Account VARCHAR(50)
)
BEGIN
    DECLARE v_Price DECIMAL(18, 2);
    DECLARE v_FeeRate DECIMAL(8, 6);
    DECLARE v_ProductNo BIGINT;
    DECLARE v_TotalFee DECIMAL(18, 2);
    DECLARE v_TotalAmount DECIMAL(18, 2);
    DECLARE v_RecordCount INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    -- 驗證購買數量
    IF p_PurchaseQuantity IS NULL OR p_PurchaseQuantity <= 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Purchase quantity must be greater than zero';
    END IF;

    -- 驗證扣款帳號
    IF p_Account IS NULL OR TRIM(p_Account) = '' THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Account cannot be empty';
    END IF;

    START TRANSACTION;

    -- 確認喜好紀錄存在
    SELECT COUNT(*)
    INTO v_RecordCount
    FROM LikeList
    WHERE SN = p_SN;

    IF v_RecordCount = 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Favorite record does not exist';
    END IF;

    -- 取得商品編號及商品價格
    SELECT ProductNo
    INTO v_ProductNo
    FROM LikeList
    WHERE SN = p_SN;

    SELECT Price, FeeRate
    INTO v_Price, v_FeeRate
    FROM Product
    WHERE `No` = v_ProductNo;

    -- 重新計算金額
    SET v_TotalFee = ROUND(
        v_Price * p_PurchaseQuantity * v_FeeRate, 2
    );

    SET v_TotalAmount = ROUND(
        v_Price * p_PurchaseQuantity + v_TotalFee, 2
    );

    -- 更新喜好紀錄
    UPDATE LikeList
    SET
        PurchaseQuantity = p_PurchaseQuantity,
        Account = p_Account,
        TotalFee = v_TotalFee,
        TotalAmount = v_TotalAmount
    WHERE SN = p_SN;

    COMMIT;

    -- 回傳修改結果
    SELECT *
    FROM LikeList
    WHERE SN = p_SN;

END //

DELIMITER ;


-- =========================================
-- 4. 刪除使用者喜好的金融商品
-- =========================================

DROP PROCEDURE IF EXISTS sp_delete_favorite_product;

DELIMITER //

CREATE PROCEDURE sp_delete_favorite_product(
    IN p_SN BIGINT
)
BEGIN
    DECLARE v_RecordCount INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    -- 確認喜好紀錄是否存在
    SELECT COUNT(*)
    INTO v_RecordCount
    FROM LikeList
    WHERE SN = p_SN;

    IF v_RecordCount = 0 THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Favorite record does not exist';
    END IF;

    -- 刪除指定喜好紀錄
    DELETE FROM LikeList
    WHERE SN = p_SN;

    COMMIT;

    SELECT
        'Favorite product deleted successfully' AS Message,
        p_SN AS DeletedSN;

END //

DELIMITER ;


