USE financial_product_db;

DROP PROCEDURE IF EXISTS sp_get_favorite_products;
DELIMITER //

CREATE PROCEDURE sp_get_favorite_products(
    IN p_UserID VARCHAR(20)
)
BEGIN
    SELECT
        l.SN AS SN,
        p.ProductName AS ProductName,
        p.Price AS Price,
        p.FeeRate AS FeeRate,
        l.Account AS PlannedDebitAccount,
        l.PurchaseQuantity AS PurchaseQuantity,
        l.TotalFee AS TotalFee,
        l.TotalAmount AS TotalAmount,
        u.Account AS DebitAccount,
        u.Email AS Email
    FROM LikeList l
    INNER JOIN `User` u
        ON l.UserID = u.UserID
    INNER JOIN Product p
        ON l.ProductNo = p.`No`
    WHERE l.UserID = p_UserID
    ORDER BY l.SN;
END //

DELIMITER ;


DROP PROCEDURE IF EXISTS sp_add_favorite_product;
DELIMITER //

CREATE PROCEDURE sp_add_favorite_product(
    IN p_UserID VARCHAR(20),
    IN p_ProductName VARCHAR(150),
    IN p_Price DECIMAL(18, 0),
    IN p_FeeRate DECIMAL(8, 6),
    IN p_PurchaseQuantity INT,
    IN p_Account VARCHAR(50)
)
BEGIN
    DECLARE v_ProductNo BIGINT;
    DECLARE v_SN BIGINT;
    DECLARE v_TotalFee DECIMAL(18, 2);
    DECLARE v_TotalAmount DECIMAL(18, 2);

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    IF p_UserID IS NULL OR TRIM(p_UserID) = ''
       OR p_ProductName IS NULL OR TRIM(p_ProductName) = ''
       OR p_Price IS NULL OR p_Price < 0
       OR p_FeeRate IS NULL OR p_FeeRate < 0
       OR p_PurchaseQuantity IS NULL OR p_PurchaseQuantity <= 0
       OR p_Account IS NULL OR TRIM(p_Account) = '' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Invalid input data';
    END IF;

    START TRANSACTION;

    INSERT INTO Product (
        UserID,
        ProductName,
        Price,
        FeeRate
    )
    VALUES (
        p_UserID,
        p_ProductName,
        p_Price,
        p_FeeRate
    );

    SET v_ProductNo = LAST_INSERT_ID();

    SET v_TotalFee = ROUND(
        p_Price * p_PurchaseQuantity * p_FeeRate,
        2
    );

    SET v_TotalAmount = ROUND(
        p_Price * p_PurchaseQuantity + v_TotalFee,
        2
    );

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
        v_ProductNo,
        p_PurchaseQuantity,
        p_Account,
        v_TotalFee,
        v_TotalAmount
    );

    SET v_SN = LAST_INSERT_ID();

    COMMIT;

    SELECT
        v_SN AS SN,
        v_ProductNo AS ProductNo,
        p_UserID AS UserID,
        p_ProductName AS ProductName,
        v_TotalFee AS TotalFee,
        v_TotalAmount AS TotalAmount;
END //

DELIMITER ;


DROP PROCEDURE IF EXISTS sp_update_favorite_product;
DELIMITER //

CREATE PROCEDURE sp_update_favorite_product(
    IN p_SN BIGINT,
    IN p_UserID VARCHAR(20),
    IN p_ProductName VARCHAR(150),
    IN p_Price DECIMAL(18, 0),
    IN p_FeeRate DECIMAL(8, 6),
    IN p_PurchaseQuantity INT,
    IN p_Account VARCHAR(50)
)
BEGIN
    DECLARE v_ProductNo BIGINT;
    DECLARE v_RecordCount INT DEFAULT 0;
    DECLARE v_TotalFee DECIMAL(18, 2);
    DECLARE v_TotalAmount DECIMAL(18, 2);

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    IF p_UserID IS NULL OR TRIM(p_UserID) = '' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'User ID cannot be empty';
    END IF;

    IF p_ProductName IS NULL OR TRIM(p_ProductName) = '' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Product name cannot be empty';
    END IF;

    IF p_Price IS NULL OR p_Price < 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Price cannot be negative';
    END IF;

    IF p_FeeRate IS NULL OR p_FeeRate < 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Fee rate cannot be negative';
    END IF;

    IF p_PurchaseQuantity IS NULL OR p_PurchaseQuantity <= 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Purchase quantity must be greater than zero';
    END IF;

    IF p_Account IS NULL OR TRIM(p_Account) = '' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Account cannot be empty';
    END IF;

    START TRANSACTION;

    SELECT COUNT(*)
    INTO v_RecordCount
    FROM LikeList
    WHERE SN = p_SN
      AND UserID = p_UserID;

    IF v_RecordCount = 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Favorite record does not exist for this user';
    END IF;

    SELECT ProductNo
    INTO v_ProductNo
    FROM LikeList
    WHERE SN = p_SN
      AND UserID = p_UserID;

    UPDATE Product
    SET
        ProductName = p_ProductName,
        Price = p_Price,
        FeeRate = p_FeeRate
    WHERE `No` = v_ProductNo
      AND UserID = p_UserID;

    SET v_TotalFee = ROUND(
        p_Price * p_PurchaseQuantity * p_FeeRate,
        2
    );

    SET v_TotalAmount = ROUND(
        p_Price * p_PurchaseQuantity + v_TotalFee,
        2
    );

    UPDATE LikeList
    SET
        PurchaseQuantity = p_PurchaseQuantity,
        Account = p_Account,
        TotalFee = v_TotalFee,
        TotalAmount = v_TotalAmount
    WHERE SN = p_SN
      AND UserID = p_UserID;

    COMMIT;

    SELECT
        l.SN AS SN,
        l.UserID AS UserID,
        l.ProductNo AS ProductNo,
        p.ProductName AS ProductName,
        p.Price AS Price,
        p.FeeRate AS FeeRate,
        l.PurchaseQuantity AS PurchaseQuantity,
        l.Account AS Account,
        l.TotalFee AS TotalFee,
        l.TotalAmount AS TotalAmount
    FROM LikeList l
    INNER JOIN Product p
        ON l.ProductNo = p.`No`
    WHERE l.SN = p_SN
      AND l.UserID = p_UserID
      AND p.UserID = p_UserID;
END //

DELIMITER ;


DROP PROCEDURE IF EXISTS sp_delete_favorite_product;
DELIMITER //

CREATE PROCEDURE sp_delete_favorite_product(
    IN p_SN BIGINT,
    IN p_UserID VARCHAR(20)
)
BEGIN
    DECLARE v_RecordCount INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    IF p_UserID IS NULL OR TRIM(p_UserID) = '' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'User ID cannot be empty';
    END IF;

    START TRANSACTION;

    SELECT COUNT(*)
    INTO v_RecordCount
    FROM LikeList
    WHERE SN = p_SN
      AND UserID = p_UserID;

    IF v_RecordCount = 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Favorite record does not exist for this user';
    END IF;

    DELETE FROM LikeList
    WHERE SN = p_SN
      AND UserID = p_UserID;

    COMMIT;

    SELECT
        'Favorite product deleted successfully' AS Message,
        p_SN AS DeletedSN;
END //

DELIMITER ;