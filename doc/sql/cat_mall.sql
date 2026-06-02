-- ============================================================
-- Cat Mall Database DDL
-- Version: 1.0.0
-- Engine: InnoDB, Charset: utf8mb4
-- Description: Complete schema for cat-mall mini-program
-- ============================================================

CREATE DATABASE IF NOT EXISTS cat_mall DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE cat_mall;

-- ------------------------------------------------------------
-- 1. t_user - User table
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_user;
CREATE TABLE t_user (
    id              BIGINT          NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT 'User ID',
    openid          VARCHAR(64)     NOT NULL DEFAULT ''                COMMENT 'WeChat OpenID',
    unionid         VARCHAR(64)     NOT NULL DEFAULT ''                COMMENT 'WeChat UnionID',
    nickname        VARCHAR(64)     NOT NULL DEFAULT ''                COMMENT 'Nickname',
    avatar          VARCHAR(512)    NOT NULL DEFAULT ''                COMMENT 'Avatar URL',
    phone           VARCHAR(20)     NOT NULL DEFAULT ''                COMMENT 'Phone number',
    gender          TINYINT         NOT NULL DEFAULT 0                 COMMENT 'Gender: 0=unknown, 1=male, 2=female',
    status          TINYINT         NOT NULL DEFAULT 1                 COMMENT 'Status: 0=disabled, 1=normal',
    vip_level       TINYINT         NOT NULL DEFAULT 0                 COMMENT 'VIP level: 0=normal, 1=VIP, 2=SVIP',
    vip_expire_time DATETIME        NULL     DEFAULT NULL              COMMENT 'VIP expiry time',
    balance         DECIMAL(10,2)   NOT NULL DEFAULT 0.00              COMMENT 'Account balance',
    points          INT             NOT NULL DEFAULT 0                 COMMENT 'Current points',
    total_points_earned INT         NOT NULL DEFAULT 0                 COMMENT 'Total points earned (lifetime)',
    last_login_time DATETIME        NULL     DEFAULT NULL              COMMENT 'Last login time',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    UNIQUE INDEX idx_openid (openid),
    INDEX idx_unionid (unionid),
    INDEX idx_phone (phone),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='User table';

-- ------------------------------------------------------------
-- 2. t_address - User shipping address
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_address;
CREATE TABLE t_address (
    id              BIGINT          NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT 'Address ID',
    user_id         BIGINT          NOT NULL DEFAULT 0                 COMMENT 'User ID',
    receiver_name   VARCHAR(32)     NOT NULL DEFAULT ''                COMMENT 'Receiver name',
    phone           VARCHAR(20)     NOT NULL DEFAULT ''                COMMENT 'Receiver phone',
    province        VARCHAR(32)     NOT NULL DEFAULT ''                COMMENT 'Province',
    city            VARCHAR(32)     NOT NULL DEFAULT ''                COMMENT 'City',
    district        VARCHAR(32)     NOT NULL DEFAULT ''                COMMENT 'District',
    detail          VARCHAR(255)    NOT NULL DEFAULT ''                COMMENT 'Detail address',
    is_default      TINYINT         NOT NULL DEFAULT 0                 COMMENT 'Is default: 0=no, 1=yes',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='User shipping address';

-- ------------------------------------------------------------
-- 3. t_checkin - Daily check-in
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_checkin;
CREATE TABLE t_checkin (
    id              BIGINT          NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT 'Check-in ID',
    user_id         BIGINT          NOT NULL DEFAULT 0                 COMMENT 'User ID',
    checkin_date    DATE            NOT NULL                           COMMENT 'Check-in date',
    points_earned   INT             NOT NULL DEFAULT 0                 COMMENT 'Points earned',
    consecutive_days INT            NOT NULL DEFAULT 1                 COMMENT 'Consecutive check-in days',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    UNIQUE INDEX uk_user_date (user_id, checkin_date),
    INDEX idx_user_id (user_id),
    INDEX idx_checkin_date (checkin_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Daily check-in record';

-- ------------------------------------------------------------
-- 4. t_category - Product category
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_category;
CREATE TABLE t_category (
    id              BIGINT          NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT 'Category ID',
    parent_id       BIGINT          NOT NULL DEFAULT 0                 COMMENT 'Parent category ID, 0=top-level',
    name            VARCHAR(64)     NOT NULL DEFAULT ''                COMMENT 'Category name',
    icon            VARCHAR(512)    NOT NULL DEFAULT ''                COMMENT 'Category icon URL',
    sort            INT             NOT NULL DEFAULT 0                 COMMENT 'Sort order',
    is_show         TINYINT         NOT NULL DEFAULT 1                 COMMENT 'Is shown: 0=hidden, 1=shown',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    INDEX idx_parent_id (parent_id),
    INDEX idx_sort (sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Product category';

-- ------------------------------------------------------------
-- 5. t_brand - Product brand
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_brand;
CREATE TABLE t_brand (
    id              BIGINT          NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT 'Brand ID',
    name            VARCHAR(64)     NOT NULL DEFAULT ''                COMMENT 'Brand name',
    logo            VARCHAR(512)    NOT NULL DEFAULT ''                COMMENT 'Brand logo URL',
    description     VARCHAR(512)    NOT NULL DEFAULT ''                COMMENT 'Brand description',
    sort            INT             NOT NULL DEFAULT 0                 COMMENT 'Sort order',
    is_show         TINYINT         NOT NULL DEFAULT 1                 COMMENT 'Is shown: 0=hidden, 1=shown',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    INDEX idx_sort (sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Product brand';

-- ------------------------------------------------------------
-- 6. t_product - Product (SPU)
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_product;
CREATE TABLE t_product (
    id                  BIGINT          NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT 'Product ID',
    category_id         BIGINT          NOT NULL DEFAULT 0                 COMMENT 'Category ID',
    brand_id            BIGINT          NOT NULL DEFAULT 0                 COMMENT 'Brand ID',
    name                VARCHAR(128)    NOT NULL DEFAULT ''                COMMENT 'Product name',
    subtitle            VARCHAR(256)    NOT NULL DEFAULT ''                COMMENT 'Product subtitle',
    main_image          VARCHAR(512)    NOT NULL DEFAULT ''                COMMENT 'Main image URL',
    images              TEXT            NULL                               COMMENT 'Product images (JSON array)',
    detail              LONGTEXT        NULL                               COMMENT 'Product detail (rich HTML)',
    price               DECIMAL(10,2)   NOT NULL DEFAULT 0.00             COMMENT 'Original price',
    vip_price           DECIMAL(10,2)   NOT NULL DEFAULT 0.00             COMMENT 'VIP price',
    cost_price          DECIMAL(10,2)   NOT NULL DEFAULT 0.00             COMMENT 'Cost price',
    stock               INT             NOT NULL DEFAULT 0                 COMMENT 'Total stock',
    sales               INT             NOT NULL DEFAULT 0                 COMMENT 'Total sales volume',
    freight             DECIMAL(10,2)   NOT NULL DEFAULT 0.00             COMMENT 'Freight',
    keywords            VARCHAR(256)    NOT NULL DEFAULT ''                COMMENT 'SEO keywords',
    is_hot              TINYINT         NOT NULL DEFAULT 0                 COMMENT 'Is hot product: 0=no, 1=yes',
    is_new              TINYINT         NOT NULL DEFAULT 0                 COMMENT 'Is new product: 0=no, 1=yes',
    is_seckill          TINYINT         NOT NULL DEFAULT 0                 COMMENT 'Is flash sale: 0=no, 1=yes',
    seckill_price       DECIMAL(10,2)   NULL     DEFAULT NULL              COMMENT 'Flash sale price',
    seckill_start_time  DATETIME        NULL     DEFAULT NULL              COMMENT 'Flash sale start time',
    seckill_end_time    DATETIME        NULL     DEFAULT NULL              COMMENT 'Flash sale end time',
    status              TINYINT         NOT NULL DEFAULT 1                 COMMENT 'Status: 0=off-shelf, 1=on-shelf',
    sort                INT             NOT NULL DEFAULT 0                 COMMENT 'Sort order',
    create_time         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    update_time         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    INDEX idx_category_id (category_id),
    INDEX idx_brand_id (brand_id),
    INDEX idx_status (status),
    INDEX idx_is_hot (is_hot),
    INDEX idx_is_new (is_new),
    INDEX idx_is_seckill (is_seckill),
    INDEX idx_sort (sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Product (SPU)';

-- ------------------------------------------------------------
-- 7. t_product_spec - Product spec group
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_product_spec;
CREATE TABLE t_product_spec (
    id              BIGINT          NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT 'Spec ID',
    product_id      BIGINT          NOT NULL DEFAULT 0                 COMMENT 'Product ID',
    name            VARCHAR(64)     NOT NULL DEFAULT ''                COMMENT 'Spec name (e.g. Color, Size, Flavor)',
    sort            INT             NOT NULL DEFAULT 0                 COMMENT 'Sort order',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Product spec group';

-- ------------------------------------------------------------
-- 8. t_product_spec_value - Product spec value
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_product_spec_value;
CREATE TABLE t_product_spec_value (
    id              BIGINT          NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT 'Spec value ID',
    spec_id         BIGINT          NOT NULL DEFAULT 0                 COMMENT 'Spec ID (t_product_spec.id)',
    value           VARCHAR(64)     NOT NULL DEFAULT ''                COMMENT 'Spec value (e.g. Red, XL, Chicken)',
    sort            INT             NOT NULL DEFAULT 0                 COMMENT 'Sort order',
    INDEX idx_spec_id (spec_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Product spec value';

-- ------------------------------------------------------------
-- 9. t_product_sku - Product SKU
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_product_sku;
CREATE TABLE t_product_sku (
    id              BIGINT          NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT 'SKU ID',
    product_id      BIGINT          NOT NULL DEFAULT 0                 COMMENT 'Product ID',
    spec_value_ids  VARCHAR(128)    NOT NULL DEFAULT ''                COMMENT 'Spec value IDs (comma-separated, e.g. "1,5")',
    spec_values     VARCHAR(255)    NOT NULL DEFAULT ''                COMMENT 'Spec display text (e.g. "Color: Red, Size: XL")',
    price           DECIMAL(10,2)   NOT NULL DEFAULT 0.00             COMMENT 'SKU price',
    vip_price       DECIMAL(10,2)   NOT NULL DEFAULT 0.00             COMMENT 'SKU VIP price',
    stock           INT             NOT NULL DEFAULT 0                 COMMENT 'SKU stock',
    sales           INT             NOT NULL DEFAULT 0                 COMMENT 'SKU sales volume',
    image           VARCHAR(512)    NOT NULL DEFAULT ''                COMMENT 'SKU image URL',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    INDEX idx_product_id (product_id),
    INDEX idx_spec_value_ids (spec_value_ids)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Product SKU';

-- ------------------------------------------------------------
-- 10. t_banner - Homepage banner
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_banner;
CREATE TABLE t_banner (
    id              BIGINT          NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT 'Banner ID',
    title           VARCHAR(128)    NOT NULL DEFAULT ''                COMMENT 'Banner title',
    image           VARCHAR(512)    NOT NULL DEFAULT ''                COMMENT 'Banner image URL',
    link_type       VARCHAR(32)     NOT NULL DEFAULT ''                COMMENT 'Link type: product, category, announcement, none',
    link_value      VARCHAR(256)    NOT NULL DEFAULT ''                COMMENT 'Link target value',
    sort            INT             NOT NULL DEFAULT 0                 COMMENT 'Sort order',
    is_show         TINYINT         NOT NULL DEFAULT 1                 COMMENT 'Is shown: 0=hidden, 1=shown',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    INDEX idx_sort (sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Homepage banner';

-- ------------------------------------------------------------
-- 11. t_announcement - Announcement / notice
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_announcement;
CREATE TABLE t_announcement (
    id              BIGINT          NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT 'Announcement ID',
    title           VARCHAR(128)    NOT NULL DEFAULT ''                COMMENT 'Title',
    content         TEXT            NULL                               COMMENT 'Content',
    type            VARCHAR(32)     NOT NULL DEFAULT 'general'         COMMENT 'Type: general, member, recharge, urgent',
    sort            INT             NOT NULL DEFAULT 0                 COMMENT 'Sort order',
    is_show         TINYINT         NOT NULL DEFAULT 1                 COMMENT 'Is shown: 0=hidden, 1=shown',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    INDEX idx_type (type),
    INDEX idx_sort (sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Announcement / notice';

-- ------------------------------------------------------------
-- 12. t_cart - Shopping cart
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_cart;
CREATE TABLE t_cart (
    id              BIGINT          NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT 'Cart ID',
    user_id         BIGINT          NOT NULL DEFAULT 0                 COMMENT 'User ID',
    product_id      BIGINT          NOT NULL DEFAULT 0                 COMMENT 'Product ID',
    sku_id          BIGINT          NOT NULL DEFAULT 0                 COMMENT 'SKU ID',
    quantity        INT             NOT NULL DEFAULT 1                 COMMENT 'Quantity',
    selected        TINYINT         NOT NULL DEFAULT 1                 COMMENT 'Is selected: 0=no, 1=yes',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    UNIQUE INDEX uk_user_sku (user_id, sku_id),
    INDEX idx_user_id (user_id),
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Shopping cart';

-- ------------------------------------------------------------
-- 13. t_order - Order master
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_order;
CREATE TABLE t_order (
    id                  BIGINT          NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT 'Order ID',
    order_no            VARCHAR(32)     NOT NULL DEFAULT ''                COMMENT 'Order number (unique)',
    user_id             BIGINT          NOT NULL DEFAULT 0                 COMMENT 'User ID',
    address_snapshot    TEXT            NULL                               COMMENT 'Shipping address snapshot (JSON)',
    total_amount        DECIMAL(10,2)   NOT NULL DEFAULT 0.00             COMMENT 'Total amount (items subtotal)',
    freight             DECIMAL(10,2)   NOT NULL DEFAULT 0.00             COMMENT 'Freight',
    discount_amount     DECIMAL(10,2)   NOT NULL DEFAULT 0.00             COMMENT 'Discount amount',
    balance_pay         DECIMAL(10,2)   NOT NULL DEFAULT 0.00             COMMENT 'Paid by balance',
    wechat_pay          DECIMAL(10,2)   NOT NULL DEFAULT 0.00             COMMENT 'Paid by WeChat',
    pay_amount          DECIMAL(10,2)   NOT NULL DEFAULT 0.00             COMMENT 'Actual pay amount',
    status              TINYINT         NOT NULL DEFAULT 1                 COMMENT 'Order status: 1=pending, 2=paid, 3=delivered, 4=received, 5=completed, 6=cancelled, 7=refunding, 8=refunded',
    pay_time            DATETIME        NULL     DEFAULT NULL              COMMENT 'Payment time',
    deliver_time        DATETIME        NULL     DEFAULT NULL              COMMENT 'Delivery time',
    receive_time        DATETIME        NULL     DEFAULT NULL              COMMENT 'Receive time',
    remark              VARCHAR(512)    NOT NULL DEFAULT ''                COMMENT 'User remark',
    create_time         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    update_time         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    UNIQUE INDEX uk_order_no (order_no),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Order master';

-- ------------------------------------------------------------
-- 14. t_order_item - Order item detail
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_order_item;
CREATE TABLE t_order_item (
    id              BIGINT          NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT 'Order item ID',
    order_id        BIGINT          NOT NULL DEFAULT 0                 COMMENT 'Order ID',
    product_id      BIGINT          NOT NULL DEFAULT 0                 COMMENT 'Product ID',
    sku_id          BIGINT          NOT NULL DEFAULT 0                 COMMENT 'SKU ID',
    product_name    VARCHAR(128)    NOT NULL DEFAULT ''                COMMENT 'Product name snapshot',
    product_image   VARCHAR(512)    NOT NULL DEFAULT ''                COMMENT 'Product image snapshot',
    sku_spec        VARCHAR(255)    NOT NULL DEFAULT ''                COMMENT 'SKU spec snapshot',
    price           DECIMAL(10,2)   NOT NULL DEFAULT 0.00             COMMENT 'Unit price at time of order',
    quantity        INT             NOT NULL DEFAULT 1                 COMMENT 'Quantity',
    total_price     DECIMAL(10,2)   NOT NULL DEFAULT 0.00             COMMENT 'Line total (price * quantity)',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    INDEX idx_order_id (order_id),
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Order item detail';

-- ------------------------------------------------------------
-- 15. t_order_log - Order status change log
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_order_log;
CREATE TABLE t_order_log (
    id              BIGINT          NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT 'Log ID',
    order_id        BIGINT          NOT NULL DEFAULT 0                 COMMENT 'Order ID',
    from_status     TINYINT         NOT NULL DEFAULT 0                 COMMENT 'Previous status',
    to_status       TINYINT         NOT NULL DEFAULT 0                 COMMENT 'New status',
    operator        VARCHAR(64)     NOT NULL DEFAULT 'system'          COMMENT 'Operator (user ID or system)',
    remark          VARCHAR(512)    NOT NULL DEFAULT ''                COMMENT 'Remark',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    INDEX idx_order_id (order_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Order status change log';

-- ------------------------------------------------------------
-- 16. t_payment - Payment record
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_payment;
CREATE TABLE t_payment (
    id              BIGINT          NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT 'Payment ID',
    payment_no      VARCHAR(32)     NOT NULL DEFAULT ''                COMMENT 'Payment number (unique)',
    order_id        BIGINT          NOT NULL DEFAULT 0                 COMMENT 'Order ID',
    user_id         BIGINT          NOT NULL DEFAULT 0                 COMMENT 'User ID',
    amount          DECIMAL(10,2)   NOT NULL DEFAULT 0.00             COMMENT 'Payment amount',
    pay_method      VARCHAR(32)     NOT NULL DEFAULT ''                COMMENT 'Payment method: wechat, balance',
    status          TINYINT         NOT NULL DEFAULT 0                 COMMENT 'Status: 0=pending, 1=success, 2=failed, 3=refunded',
    transaction_id  VARCHAR(64)     NOT NULL DEFAULT ''                COMMENT 'Third-party transaction ID (WeChat Pay)',
    pay_time        DATETIME        NULL     DEFAULT NULL              COMMENT 'Payment completion time',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    UNIQUE INDEX uk_payment_no (payment_no),
    INDEX idx_order_id (order_id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Payment record';

-- ------------------------------------------------------------
-- 17. t_recharge - Balance recharge record
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_recharge;
CREATE TABLE t_recharge (
    id              BIGINT          NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT 'Recharge ID',
    recharge_no     VARCHAR(32)     NOT NULL DEFAULT ''                COMMENT 'Recharge number (unique)',
    user_id         BIGINT          NOT NULL DEFAULT 0                 COMMENT 'User ID',
    amount          DECIMAL(10,2)   NOT NULL DEFAULT 0.00             COMMENT 'Recharge amount',
    bonus_points    INT             NOT NULL DEFAULT 0                 COMMENT 'Bonus points',
    status          TINYINT         NOT NULL DEFAULT 0                 COMMENT 'Status: 0=pending, 1=success, 2=failed',
    remark          VARCHAR(256)    NOT NULL DEFAULT ''                COMMENT 'Remark',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    UNIQUE INDEX uk_recharge_no (recharge_no),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Balance recharge record';

-- ------------------------------------------------------------
-- 18. t_points_record - Points transaction record
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_points_record;
CREATE TABLE t_points_record (
    id              BIGINT          NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT 'Record ID',
    user_id         BIGINT          NOT NULL DEFAULT 0                 COMMENT 'User ID',
    type            VARCHAR(32)     NOT NULL DEFAULT ''                COMMENT 'Type: earn (earn from purchase), recharge, checkin, exchange (spend on product), expire, admin',
    amount          INT             NOT NULL DEFAULT 0                 COMMENT 'Points change amount (+ earn, - spend)',
    balance         INT             NOT NULL DEFAULT 0                 COMMENT 'Balance after change',
    order_id        BIGINT          NOT NULL DEFAULT 0                 COMMENT 'Related order ID (0 if none)',
    remark          VARCHAR(256)    NOT NULL DEFAULT ''                COMMENT 'Remark',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    INDEX idx_user_id (user_id),
    INDEX idx_type (type),
    INDEX idx_order_id (order_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Points transaction record';

-- ------------------------------------------------------------
-- 19. t_points_product - Points exchange product
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_points_product;
CREATE TABLE t_points_product (
    id              BIGINT          NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    product_id      BIGINT          NOT NULL DEFAULT 0                 COMMENT 'Product ID',
    points_price    INT             NOT NULL DEFAULT 0                 COMMENT 'Points required',
    cash_price      DECIMAL(10,2)   NOT NULL DEFAULT 0.00             COMMENT 'Additional cash required (0=pure points exchange)',
    stock           INT             NOT NULL DEFAULT 0                 COMMENT 'Exchange stock',
    exchange_count  INT             NOT NULL DEFAULT 0                 COMMENT 'Total exchange count',
    sort            INT             NOT NULL DEFAULT 0                 COMMENT 'Sort order',
    is_show         TINYINT         NOT NULL DEFAULT 1                 COMMENT 'Is shown: 0=hidden, 1=shown',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    INDEX idx_product_id (product_id),
    INDEX idx_sort (sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Points exchange product';

-- ------------------------------------------------------------
-- 20. t_favorite - User favorites / wishlist
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_favorite;
CREATE TABLE t_favorite (
    id              BIGINT          NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT 'Favorite ID',
    user_id         BIGINT          NOT NULL DEFAULT 0                 COMMENT 'User ID',
    product_id      BIGINT          NOT NULL DEFAULT 0                 COMMENT 'Product ID',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    UNIQUE INDEX uk_user_product (user_id, product_id),
    INDEX idx_user_id (user_id),
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='User favorites / wishlist';

-- ------------------------------------------------------------
-- 21. t_footprint - User browsing footprint
-- ------------------------------------------------------------
DROP TABLE IF EXISTS t_footprint;
CREATE TABLE t_footprint (
    id              BIGINT          NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT 'Footprint ID',
    user_id         BIGINT          NOT NULL DEFAULT 0                 COMMENT 'User ID',
    product_id      BIGINT          NOT NULL DEFAULT 0                 COMMENT 'Product ID',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    INDEX idx_user_time (user_id, create_time),
    INDEX idx_user_id (user_id),
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='User browsing footprint';


-- ============================================================
-- SEED DATA (for dev testing)
-- ============================================================

-- ------------------------------------------------------------
-- Test user (openid='mock_openid_test')
-- ------------------------------------------------------------
INSERT INTO t_user (openid, nickname, avatar, balance, points, vip_level)
VALUES ('mock_openid_test', '测试铲屎官', '	https://6837eed9.r37.cpolar.top/uploads/default-avatar.png', 100.00, 500, 1);

-- ------------------------------------------------------------
-- Categories (matching the requirements doc)
-- ------------------------------------------------------------
INSERT INTO t_category (id, parent_id, name, icon, sort) VALUES
(1, 0, '猫主粮',       'http://172.92.9.252:8080/uploads/cat-logo.png', 1),
(2, 0, '猫零食集合',   'http://172.92.9.252:8080/uploads/cat-logo.png', 2),
(3, 0, '促销活动',     'http://172.92.9.252:8080/uploads/cat-logo.png', 3),
(4, 0, '犬主粮',       'http://172.92.9.252:8080/uploads/cat-logo.png', 4),
(5, 0, '犬零食',       'http://172.92.9.252:8080/uploads/cat-logo.png', 5),
(6, 0, '营养保健',     'http://172.92.9.252:8080/uploads/cat-logo.png', 6),
(7, 0, '洗护/猫砂/排毛','http://172.92.9.252:8080/uploads/cat-logo.png', 7),
(8, 0, '洗护专区',     'http://172.92.9.252:8080/uploads/cat-logo.png', 8),
(9, 0, 'SVIP专用',     'http://172.92.9.252:8080/uploads/cat-logo.png', 9);

-- ------------------------------------------------------------
-- Brands (matching the requirements doc)
-- ------------------------------------------------------------
INSERT INTO t_brand (name, logo, sort) VALUES
('鲜朗',         'http://172.92.9.252:8080/uploads/cat-logo.png',  1),
('弗列加特',     'http://172.92.9.252:8080/uploads/cat-logo.png',  2),
('尾巴生活',     'http://172.92.9.252:8080/uploads/cat-logo.png',  3),
('蓝氏',         'http://172.92.9.252:8080/uploads/cat-logo.png',  4),
('帕特',         'http://172.92.9.252:8080/uploads/cat-logo.png',  5),
('麦富迪',       'http://172.92.9.252:8080/uploads/cat-logo.png',  6),
('纯能',         'http://172.92.9.252:8080/uploads/cat-logo.png',  7),
('格吾安',       'http://172.92.9.252:8080/uploads/cat-logo.png',  8),
('东边',         'http://172.92.9.252:8080/uploads/cat-logo.png',  9),
('伯纳天纯',     'http://172.92.9.252:8080/uploads/cat-logo.png', 10),
('诚实一口',     'http://172.92.9.252:8080/uploads/cat-logo.png', 11),
('领先',         'http://172.92.9.252:8080/uploads/cat-logo.png', 12),
('倍内菲',       'http://172.92.9.252:8080/uploads/cat-logo.png', 13),
('布兰德',       'http://172.92.9.252:8080/uploads/cat-logo.png', 14),
('江小傲',       'http://172.92.9.252:8080/uploads/cat-logo.png', 15),
('高爷家',       'http://172.92.9.252:8080/uploads/cat-logo.png', 16),
('纯福',         'http://172.92.9.252:8080/uploads/cat-logo.png', 17),
('起源',         'http://172.92.9.252:8080/uploads/cat-logo.png', 18),
('猫爸爸的厨房', 'http://172.92.9.252:8080/uploads/cat-logo.png', 19),
('C3帕缇朵',     'http://172.92.9.252:8080/uploads/cat-logo.png', 20),
('添赐力',       'http://172.92.9.252:8080/uploads/cat-logo.png', 21),
('翡冷翠',       'http://172.92.9.252:8080/uploads/cat-logo.png', 22),
('鲜生纪',       'http://172.92.9.252:8080/uploads/cat-logo.png', 23),
('蓝刻',         'http://172.92.9.252:8080/uploads/cat-logo.png', 24),
('万物欢喜',     'http://172.92.9.252:8080/uploads/cat-logo.png', 25);

-- ------------------------------------------------------------
-- Sample products
-- ------------------------------------------------------------
INSERT INTO t_product (category_id, brand_id, name, subtitle, price, vip_price, stock, sales, freight, is_hot, is_new, status, main_image, detail) VALUES
(1,  1, '鲜朗全价猫主食罐 鸡肉味',  '高端肉源·全阶段适配·高动物蛋白',         15.90, 13.90, 500, 2340, 0.00, 1, 0, 1, 'http://172.92.9.252:8080/uploads/product-1.jpg',
    '<p>独立包装，高端肉源，全阶段适配</p><p>原料：鸡肉、鸡肝、鸡心</p><p>10%新西兰进口羊奶粉，3%红心木瓜</p>'),
(1,  2, '弗列加特 全价猫粮 三文鱼配方', '挪威进口三文鱼·美毛护肤',             89.00, 79.00, 300, 1560, 5.00, 1, 0, 1, 'http://172.92.9.252:8080/uploads/product-2.jpg',
    '<p>深海三文鱼，富含Omega-3</p><p>适合全阶段猫咪</p>'),
(2,  3, '尾巴生活 猫条 混合口味',      '流质零食·补水补营养',                 29.90, 25.90, 800, 5200, 0.00, 0, 1, 1, 'http://172.92.9.252:8080/uploads/product-3.jpg',
    '<p>4种口味：鸡肉/金枪鱼/三文鱼/牛肉</p><p>独立小包装，方便携带</p>'),
(2,  4, '蓝氏 猫餐盒罐头 6罐装',       '全价主食级·高肉含量',                 59.90, 49.90, 400,  890, 0.00, 1, 0, 1, 'http://172.92.9.252:8080/uploads/product-4.jpg',
    '<p>6种口味混装</p><p>肉含量≥95%</p>'),
(6,  5, '帕特 猫用营养膏 120g',        '复合维生素·增强免疫力',               68.00, 58.00, 200,  670, 0.00, 0, 0, 1, 'http://172.92.9.252:8080/uploads/product-5.jpg',
    '<p>含牛磺酸、赖氨酸</p><p>日常保健必备</p>'),
(7, 10, '伯纳天纯 豆腐猫砂 6L',        '天然豆腐·除臭抗菌',                   25.90, 22.90, 600, 3400, 8.00, 1, 0, 1, 'http://172.92.9.252:8080/uploads/product-6.jpg',
    '<p>天然豆腐渣制成</p><p>快速结团，轻松清理</p>');

-- ------------------------------------------------------------
-- Product specs and values for product 1 (鲜朗全价猫主食罐)
-- ------------------------------------------------------------
INSERT INTO t_product_spec (id, product_id, name, sort) VALUES
(1, 1, '口味', 1);

INSERT INTO t_product_spec_value (id, spec_id, value, sort) VALUES
(1, 1, '鸡肉',   1),
(2, 1, '金枪鱼', 2),
(3, 1, '三文鱼', 3),
(4, 1, '牛肉',   4);

-- SKUs for product 1
INSERT INTO t_product_sku (product_id, spec_value_ids, spec_values, price, vip_price, stock) VALUES
(1, '1', '口味:鸡肉',   15.90, 13.90, 120),
(1, '2', '口味:金枪鱼', 15.90, 13.90, 130),
(1, '3', '口味:三文鱼', 16.90, 14.90, 110),
(1, '4', '口味:牛肉',   17.90, 14.90, 140);

-- ------------------------------------------------------------
-- Product specs for product 3 (尾巴生活 猫条)
-- ------------------------------------------------------------
INSERT INTO t_product_spec (id, product_id, name, sort) VALUES
(2, 3, '口味', 1);

INSERT INTO t_product_spec_value (id, spec_id, value, sort) VALUES
(5, 2, '鸡肉',   1),
(6, 2, '金枪鱼', 2),
(7, 2, '三文鱼', 3),
(8, 2, '牛肉',   4);

INSERT INTO t_product_sku (product_id, spec_value_ids, spec_values, price, vip_price, stock) VALUES
(3, '5', '口味:鸡肉',   29.90, 25.90, 200),
(3, '6', '口味:金枪鱼', 29.90, 25.90, 200),
(3, '7', '口味:三文鱼', 29.90, 25.90, 200),
(3, '8', '口味:牛肉',   29.90, 25.90, 200);

-- ------------------------------------------------------------
-- Banners
-- ------------------------------------------------------------
INSERT INTO t_banner (title, image, link_type, link_value, sort) VALUES
('充值送积分活动', 'http://172.92.9.252:8080/uploads/banner-1.jpg', 'announcement', '1', 1),
('秒杀专区',       'http://172.92.9.252:8080/uploads/banner-2.jpg', 'category',     '3', 2),
('新品上市',       'http://172.92.9.252:8080/uploads/banner-3.jpg', 'product',      '1', 3);

-- ------------------------------------------------------------
-- Announcements
-- ------------------------------------------------------------
INSERT INTO t_announcement (title, content, type, sort) VALUES
('运费说明',   '全场满99元包邮，不满99元运费5元起。部分偏远地区运费另计。',                              'general',   1),
('会员规则',   '开通VIP享会员折扣价，消费积分可兑换商品。充值299元起，额外多送1倍积分。',              'member',    2),
('余额充值活动', '1元起充，余额无使用限制！299元起充额外多送1倍积分！',                                'recharge',  3),
('售后必读',   '商品签收后7天内可申请退换货，请保留完整包装。猫粮/罐头开封后不支持退货。',            'general',   4);

-- ------------------------------------------------------------
-- Points products (linking to products)
-- ------------------------------------------------------------
INSERT INTO t_points_product (product_id, points_price, cash_price, stock) VALUES
(1, 999, 9.90,  50),
(4, 500, 19.90, 100),
(5, 800, 8.00,  30);
