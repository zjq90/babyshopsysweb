-- 创建数据库
CREATE DATABASE IF NOT EXISTS babyshop_sys DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE babyshop_sys;

-- 商品分类表
CREATE TABLE IF NOT EXISTS product_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '分类名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态：1启用，0禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- 商品表
CREATE TABLE IF NOT EXISTS product (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_code VARCHAR(50) NOT NULL UNIQUE COMMENT '商品编码',
    barcode VARCHAR(100) COMMENT '条形码',
    name VARCHAR(200) NOT NULL COMMENT '商品名称',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    unit VARCHAR(20) COMMENT '单位',
    brand VARCHAR(100) COMMENT '品牌',
    description TEXT COMMENT '描述',
    base_price DECIMAL(10,2) COMMENT '基础售价',
    cost_price DECIMAL(10,2) COMMENT '成本价',
    status TINYINT DEFAULT 1 COMMENT '状态：1启用，0禁用',
    has_spec TINYINT DEFAULT 0 COMMENT '是否有多规格：1是，0否',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_barcode (barcode),
    INDEX idx_category_id (category_id),
    INDEX idx_product_code (product_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 规格定义表
CREATE TABLE IF NOT EXISTS spec_definition (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL COMMENT '商品ID',
    spec_name VARCHAR(50) NOT NULL COMMENT '规格名称（如：段位、尺码、口味）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='规格定义表';

-- 规格值表
CREATE TABLE IF NOT EXISTS spec_value (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    spec_def_id BIGINT NOT NULL COMMENT '规格定义ID',
    value VARCHAR(100) NOT NULL COMMENT '规格值（如：1段、2段、L码、XL码）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_spec_def_id (spec_def_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='规格值表';

-- 商品规格组合表（SKU）
CREATE TABLE IF NOT EXISTS product_sku (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL COMMENT '商品ID',
    sku_code VARCHAR(50) NOT NULL UNIQUE COMMENT 'SKU编码',
    sku_barcode VARCHAR(100) COMMENT 'SKU条形码',
    spec_combination VARCHAR(500) COMMENT '规格组合（JSON格式）',
    spec_text VARCHAR(200) COMMENT '规格文本描述',
    sale_price DECIMAL(10,2) NOT NULL COMMENT '售价',
    cost_price DECIMAL(10,2) COMMENT '成本价',
    status TINYINT DEFAULT 1 COMMENT '状态：1启用，0禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_product_id (product_id),
    INDEX idx_sku_code (sku_code),
    INDEX idx_sku_barcode (sku_barcode)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品SKU表';

-- 商品批次表
CREATE TABLE IF NOT EXISTS product_batch (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_sku_id BIGINT NOT NULL COMMENT 'SKU ID',
    batch_no VARCHAR(100) NOT NULL COMMENT '批次号',
    production_date DATE COMMENT '生产日期',
    expiry_date DATE COMMENT '保质期截止日期',
    expiry_days INT COMMENT '保质期天数',
    supplier VARCHAR(200) COMMENT '供应商',
    purchase_price DECIMAL(10,2) COMMENT '进货价',
    purchase_time DATETIME COMMENT '进货时间',
    quantity INT DEFAULT 0 COMMENT '批次总数量',
    received_quantity INT DEFAULT 0 COMMENT '已入库数量',
    status TINYINT DEFAULT 1 COMMENT '状态：1正常，0作废',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_product_sku_id (product_sku_id),
    INDEX idx_batch_no (batch_no),
    INDEX idx_expiry_date (expiry_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品批次表';

-- 库存表
CREATE TABLE IF NOT EXISTS inventory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_sku_id BIGINT NOT NULL COMMENT 'SKU ID',
    batch_id BIGINT NOT NULL COMMENT '批次ID',
    warehouse_id BIGINT DEFAULT 1 COMMENT '仓库ID',
    quantity INT DEFAULT 0 COMMENT '可用库存数量',
    locked_quantity INT DEFAULT 0 COMMENT '锁定库存数量',
    min_quantity INT DEFAULT 0 COMMENT '最低库存预警线',
    max_quantity INT DEFAULT 0 COMMENT '最高库存',
    status TINYINT DEFAULT 1 COMMENT '状态：1正常，0禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_product_sku_id (product_sku_id),
    INDEX idx_batch_id (batch_id),
    INDEX idx_warehouse_id (warehouse_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存表';

-- 保质期预警表
CREATE TABLE IF NOT EXISTS expiry_alert (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    batch_id BIGINT NOT NULL COMMENT '批次ID',
    product_sku_id BIGINT NOT NULL COMMENT 'SKU ID',
    alert_level TINYINT COMMENT '预警级别：1即将过期，2已过期',
    days_remaining INT COMMENT '剩余天数',
    alert_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '预警时间',
    is_handled TINYINT DEFAULT 0 COMMENT '是否已处理：0否，1是',
    handle_time DATETIME COMMENT '处理时间',
    handle_note TEXT COMMENT '处理备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_batch_id (batch_id),
    INDEX idx_product_sku_id (product_sku_id),
    INDEX idx_is_handled (is_handled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='保质期预警表';

-- 会员表
CREATE TABLE IF NOT EXISTS member (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    member_no VARCHAR(50) NOT NULL UNIQUE COMMENT '会员编号',
    name VARCHAR(100) COMMENT '姓名',
    phone VARCHAR(20) COMMENT '手机号',
    gender TINYINT COMMENT '性别：1男，2女',
    birthday DATE COMMENT '生日',
    balance DECIMAL(10,2) DEFAULT 0.00 COMMENT '储值余额',
    points INT DEFAULT 0 COMMENT '积分',
    level TINYINT DEFAULT 1 COMMENT '会员等级：1普通，2银卡，3金卡，4钻石',
    status TINYINT DEFAULT 1 COMMENT '状态：1正常，0禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_member_no (member_no),
    INDEX idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员表';

-- 订单表
CREATE TABLE IF NOT EXISTS `order` (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单编号',
    member_id BIGINT COMMENT '会员ID',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    discount_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠金额',
    points_deduction DECIMAL(10,2) DEFAULT 0.00 COMMENT '积分抵扣金额',
    points_used INT DEFAULT 0 COMMENT '使用积分数',
    pay_amount DECIMAL(10,2) NOT NULL COMMENT '实付金额',
    order_status TINYINT DEFAULT 0 COMMENT '订单状态：0待付款，1已付款，2已完成，3已取消，4已挂起',
    payment_method TINYINT COMMENT '支付方式：1现金，2微信，3支付宝，4储值卡，5混合',
    payment_time DATETIME COMMENT '支付时间',
    is_suspended TINYINT DEFAULT 0 COMMENT '是否挂起：0否，1是',
    suspended_reason VARCHAR(200) COMMENT '挂起原因',
    suspended_time DATETIME COMMENT '挂起时间',
    operator_id BIGINT COMMENT '操作人ID',
    cashier_name VARCHAR(100) COMMENT '收银员姓名',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_order_no (order_no),
    INDEX idx_member_id (member_id),
    INDEX idx_order_status (order_status),
    INDEX idx_is_suspended (is_suspended),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 订单明细表
CREATE TABLE IF NOT EXISTS order_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL COMMENT '订单编号',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    product_sku_id BIGINT NOT NULL COMMENT 'SKU ID',
    product_name VARCHAR(200) COMMENT '商品名称',
    sku_spec VARCHAR(200) COMMENT '规格描述',
    barcode VARCHAR(100) COMMENT '条形码',
    batch_id BIGINT COMMENT '批次ID',
    batch_no VARCHAR(100) COMMENT '批次号',
    quantity INT NOT NULL COMMENT '数量',
    unit_price DECIMAL(10,2) NOT NULL COMMENT '单价',
    total_price DECIMAL(10,2) NOT NULL COMMENT '小计金额',
    discount_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠金额',
    is_returned TINYINT DEFAULT 0 COMMENT '是否退货：0否，1是',
    return_quantity INT DEFAULT 0 COMMENT '退货数量',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_order_id (order_id),
    INDEX idx_order_no (order_no),
    INDEX idx_product_id (product_id),
    INDEX idx_product_sku_id (product_sku_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

-- 支付记录表
CREATE TABLE IF NOT EXISTS payment_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL COMMENT '订单编号',
    payment_method TINYINT NOT NULL COMMENT '支付方式：1现金，2微信，3支付宝，4储值卡，5积分',
    payment_amount DECIMAL(10,2) NOT NULL COMMENT '支付金额',
    transaction_id VARCHAR(100) COMMENT '交易流水号',
    payment_status TINYINT DEFAULT 0 COMMENT '支付状态：0待支付，1已支付，2已退款',
    payment_time DATETIME COMMENT '支付时间',
    refund_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '退款金额',
    refund_time DATETIME COMMENT '退款时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_order_id (order_id),
    INDEX idx_order_no (order_no),
    INDEX idx_payment_method (payment_method)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付记录表';

-- 退货记录表
CREATE TABLE IF NOT EXISTS return_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    return_no VARCHAR(50) NOT NULL UNIQUE COMMENT '退货单号',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL COMMENT '订单编号',
    total_return_amount DECIMAL(10,2) NOT NULL COMMENT '退货总金额',
    return_reason VARCHAR(500) COMMENT '退货原因',
    return_status TINYINT DEFAULT 0 COMMENT '退货状态：0待处理，1已同意，2已完成，3已拒绝',
    operator_id BIGINT COMMENT '操作人ID',
    operator_name VARCHAR(100) COMMENT '操作人姓名',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_return_no (return_no),
    INDEX idx_order_id (order_id),
    INDEX idx_order_no (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='退货记录表';

-- 退货明细表
CREATE TABLE IF NOT EXISTS return_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    return_record_id BIGINT NOT NULL COMMENT '退货记录ID',
    order_item_id BIGINT NOT NULL COMMENT '订单明细ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    product_sku_id BIGINT NOT NULL COMMENT 'SKU ID',
    product_name VARCHAR(200) COMMENT '商品名称',
    sku_spec VARCHAR(200) COMMENT '规格描述',
    quantity INT NOT NULL COMMENT '退货数量',
    return_price DECIMAL(10,2) NOT NULL COMMENT '退货单价',
    return_amount DECIMAL(10,2) NOT NULL COMMENT '退货金额',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_return_record_id (return_record_id),
    INDEX idx_order_item_id (order_item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='退货明细表';

-- 系统配置表
CREATE TABLE IF NOT EXISTS system_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    config_key VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
    config_value TEXT COMMENT '配置值',
    config_name VARCHAR(200) COMMENT '配置名称',
    config_category VARCHAR(100) COMMENT '配置分类：payment-支付，hardware-硬件，system-系统',
    description VARCHAR(500) COMMENT '配置描述',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态：1启用，0禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_config_key (config_key),
    INDEX idx_config_category (config_category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 小票打印模板表
CREATE TABLE IF NOT EXISTS receipt_template (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    template_name VARCHAR(100) NOT NULL COMMENT '模板名称',
    template_type TINYINT DEFAULT 1 COMMENT '模板类型：1销售小票，2退货小票',
    header_text TEXT COMMENT '页眉文本',
    footer_text TEXT COMMENT '页脚文本',
    show_qrcode TINYINT DEFAULT 0 COMMENT '是否显示二维码：0否，1是',
    qrcode_url VARCHAR(500) COMMENT '二维码URL',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认模板：0否，1是',
    status TINYINT DEFAULT 1 COMMENT '状态：1启用，0禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小票打印模板表';

-- 操作日志表
CREATE TABLE IF NOT EXISTS operation_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    operator_id BIGINT COMMENT '操作人ID',
    operator_name VARCHAR(100) COMMENT '操作人姓名',
    operation_type VARCHAR(50) COMMENT '操作类型',
    operation_desc VARCHAR(500) COMMENT '操作描述',
    request_url VARCHAR(200) COMMENT '请求URL',
    request_method VARCHAR(20) COMMENT '请求方法',
    request_params TEXT COMMENT '请求参数',
    response_data TEXT COMMENT '响应数据',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_operator_id (operator_id),
    INDEX idx_operation_type (operation_type),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 用户表（收银员）
CREATE TABLE IF NOT EXISTS `user` (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    name VARCHAR(100) COMMENT '姓名',
    phone VARCHAR(20) COMMENT '手机号',
    role TINYINT DEFAULT 2 COMMENT '角色：1管理员，2收银员',
    status TINYINT DEFAULT 1 COMMENT '状态：1启用，0禁用',
    last_login_time DATETIME COMMENT '最后登录时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 插入初始数据
-- 插入管理员用户（密码：123456，使用BCrypt加密）
INSERT INTO `user` (username, password, name, phone, role, status) VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '系统管理员', '13800138000', 1, 1),
('cashier001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '收银员小王', '13800138001', 2, 1);

-- 插入商品分类
INSERT INTO product_category (name, parent_id, sort_order, status) VALUES 
('奶粉', 0, 1, 1),
('纸尿裤', 0, 2, 1),
('辅食', 0, 3, 1),
('玩具', 0, 4, 1),
('服装', 0, 5, 1),
('婴儿配方奶粉', 1, 1, 1),
('特殊配方奶粉', 1, 2, 1),
('纸尿裤', 2, 1, 1),
('拉拉裤', 2, 2, 1),
('米粉米糊', 3, 1, 1),
('果泥', 3, 2, 1);

-- 插入商品
INSERT INTO product (product_code, barcode, name, category_id, unit, brand, base_price, cost_price, status, has_spec) VALUES 
('NF001', '6901234567890', '爱他美卓萃婴儿配方奶粉', 6, '罐', '爱他美', 368.00, 280.00, 1, 1),
('NF002', '6901234567891', '飞鹤星飞帆婴儿配方奶粉', 6, '罐', '飞鹤', 308.00, 230.00, 1, 1),
('NK001', '6901234567892', '帮宝适绿帮纸尿裤', 8, '包', '帮宝适', 128.00, 90.00, 1, 1),
('NK002', '6901234567893', '花王妙而舒纸尿裤', 8, '包', '花王', 168.00, 120.00, 1, 1),
('FS001', '6901234567894', '亨氏营养米粉', 10, '盒', '亨氏', 58.00, 40.00, 1, 1),
('FS002', '6901234567895', '嘉宝果泥', 11, '瓶', '嘉宝', 25.00, 18.00, 1, 0);

-- 插入规格定义
INSERT INTO spec_definition (product_id, spec_name) VALUES 
(1, '段位'),
(2, '段位'),
(3, '尺码'),
(4, '尺码');

-- 插入规格值
INSERT INTO spec_value (spec_def_id, value) VALUES 
(1, '1段'), (1, '2段'), (1, '3段'),
(2, '1段'), (2, '2段'), (2, '3段'),
(3, 'S'), (3, 'M'), (3, 'L'), (3, 'XL'), (3, 'XXL'),
(4, 'S'), (4, 'M'), (4, 'L'), (4, 'XL'), (4, 'XXL');

-- 插入SKU
INSERT INTO product_sku (product_id, sku_code, sku_barcode, spec_combination, spec_text, sale_price, cost_price, status) VALUES 
(1, 'NF001-001', '6901234567801', '{"段位":"1段"}', '1段', 368.00, 280.00, 1),
(1, 'NF001-002', '6901234567802', '{"段位":"2段"}', '2段', 348.00, 265.00, 1),
(1, 'NF001-003', '6901234567803', '{"段位":"3段"}', '3段', 328.00, 250.00, 1),
(2, 'NF002-001', '6901234567811', '{"段位":"1段"}', '1段', 308.00, 230.00, 1),
(2, 'NF002-002', '6901234567812', '{"段位":"2段"}', '2段', 298.00, 220.00, 1),
(2, 'NF002-003', '6901234567813', '{"段位":"3段"}', '3段', 288.00, 210.00, 1),
(3, 'NK001-001', '6901234567821', '{"尺码":"S"}', 'S码', 128.00, 90.00, 1),
(3, 'NK001-002', '6901234567822', '{"尺码":"M"}', 'M码', 128.00, 90.00, 1),
(3, 'NK001-003', '6901234567823', '{"尺码":"L"}', 'L码', 138.00, 98.00, 1),
(3, 'NK001-004', '6901234567824', '{"尺码":"XL"}', 'XL码', 148.00, 105.00, 1),
(3, 'NK001-005', '6901234567825', '{"尺码":"XXL"}', 'XXL码', 158.00, 112.00, 1),
(4, 'NK002-001', '6901234567831', '{"尺码":"S"}', 'S码', 168.00, 120.00, 1),
(4, 'NK002-002', '6901234567832', '{"尺码":"M"}', 'M码', 168.00, 120.00, 1),
(4, 'NK002-003', '6901234567833', '{"尺码":"L"}', 'L码', 178.00, 128.00, 1),
(4, 'NK002-004', '6901234567834', '{"尺码":"XL"}', 'XL码', 188.00, 135.00, 1),
(4, 'NK002-005', '6901234567835', '{"尺码":"XXL"}', 'XXL码', 198.00, 142.00, 1),
(6, 'FS002-001', '6901234567895', '{}', '', 25.00, 18.00, 1);

-- 插入批次数据（部分设置临期）
INSERT INTO product_batch (product_sku_id, batch_no, production_date, expiry_date, expiry_days, supplier, purchase_price, purchase_time, quantity, received_quantity, status) VALUES 
(1, '20240101001', '2024-01-01', '2026-01-01', 730, '爱他美供应商A', 280.00, '2024-01-05 10:00:00', 100, 100, 1),
(2, '20240101002', '2024-01-01', '2026-01-01', 730, '爱他美供应商A', 265.00, '2024-01-05 10:00:00', 80, 80, 1),
(3, '20240101003', '2024-01-01', '2026-06-30', 910, '爱他美供应商A', 250.00, '2024-01-05 10:00:00', 60, 60, 1),
(4, '20240201001', '2024-02-01', '2026-02-01', 730, '飞鹤供应商B', 230.00, '2024-02-10 09:00:00', 50, 50, 1),
(5, '20240201002', '2024-02-01', '2026-02-01', 730, '飞鹤供应商B', 220.00, '2024-02-10 09:00:00', 45, 45, 1),
(6, '20240201003', '2024-02-01', '2026-02-01', 730, '飞鹤供应商B', 210.00, '2024-02-10 09:00:00', 40, 40, 1),
(7, '20240301001', '2024-03-01', '2027-03-01', 1095, '帮宝适供应商C', 90.00, '2024-03-15 14:00:00', 200, 200, 1),
(8, '20240301002', '2024-03-01', '2027-03-01', 1095, '帮宝适供应商C', 90.00, '2024-03-15 14:00:00', 180, 180, 1),
(9, '20240301003', '2024-03-01', '2027-03-01', 1095, '帮宝适供应商C', 98.00, '2024-03-15 14:00:00', 150, 150, 1),
(10, '20240301004', '2024-03-01', '2027-03-01', 1095, '帮宝适供应商C', 105.00, '2024-03-15 14:00:00', 120, 120, 1),
(11, '20240301005', '2024-03-01', '2027-03-01', 1095, '帮宝适供应商C', 112.00, '2024-03-15 14:00:00', 80, 80, 1),
(17, '20240501001', '2024-05-01', '2024-06-30', 60, '嘉宝供应商D', 18.00, '2024-05-10 16:00:00', 50, 50, 1),
(17, '20240501002', '2024-05-15', '2026-05-15', 730, '嘉宝供应商D', 18.00, '2024-05-20 11:00:00', 200, 200, 1);

-- 插入库存数据
INSERT INTO inventory (product_sku_id, batch_id, warehouse_id, quantity, locked_quantity, min_quantity, max_quantity, status) VALUES 
(1, 1, 1, 85, 0, 10, 200, 1),
(2, 2, 1, 65, 0, 10, 200, 1),
(3, 3, 1, 50, 0, 10, 200, 1),
(4, 4, 1, 40, 0, 10, 200, 1),
(5, 5, 1, 35, 0, 10, 200, 1),
(6, 6, 1, 30, 0, 10, 200, 1),
(7, 7, 1, 180, 0, 20, 300, 1),
(8, 8, 1, 160, 0, 20, 300, 1),
(9, 9, 1, 130, 0, 20, 300, 1),
(10, 10, 1, 100, 0, 20, 300, 1),
(11, 11, 1, 70, 0, 20, 300, 1),
(17, 12, 1, 30, 0, 10, 100, 1),
(17, 13, 1, 180, 0, 10, 100, 1);

-- 插入会员数据
INSERT INTO member (member_no, name, phone, gender, birthday, balance, points, level, status) VALUES 
('HY20240001', '张三', '13900139001', 1, '2019-05-15', 5000.00, 12580, 3, 1),
('HY20240002', '李四', '13900139002', 2, '2020-03-20', 2000.00, 5680, 2, 1),
('HY20240003', '王五', '13900139003', 1, '2018-11-10', 0.00, 1250, 1, 1),
('HY20240004', '赵六', '13900139004', 2, '2021-08-25', 10000.00, 28900, 4, 1);

-- 插入系统配置
INSERT INTO system_config (config_key, config_value, config_name, config_category, description, sort_order, status) VALUES 
('payment.cash.enabled', 'true', '现金支付启用', 'payment', '是否启用现金支付', 1, 1),
('payment.wechat.enabled', 'true', '微信支付启用', 'payment', '是否启用微信支付', 2, 1),
('payment.wechat.appId', 'wx1234567890abcdef', '微信AppID', 'payment', '微信支付应用ID', 3, 1),
('payment.wechat.mchId', '1234567890', '微信商户号', 'payment', '微信支付商户号', 4, 1),
('payment.wechat.apiKey', 'your_wechat_api_key_here', '微信API密钥', 'payment', '微信支付API密钥', 5, 1),
('payment.alipay.enabled', 'true', '支付宝支付启用', 'payment', '是否启用支付宝支付', 6, 1),
('payment.alipay.appId', '2021000000000000', '支付宝AppID', 'payment', '支付宝应用ID', 7, 1),
('payment.alipay.privateKey', 'your_alipay_private_key_here', '支付宝私钥', 'payment', '支付宝应用私钥', 8, 1),
('payment.alipay.publicKey', 'your_alipay_public_key_here', '支付宝公钥', 'payment', '支付宝应用公钥', 9, 1),
('payment.member.enabled', 'true', '储值卡支付启用', 'payment', '是否启用会员储值卡支付', 10, 1),
('payment.points.enabled', 'true', '积分抵扣启用', 'payment', '是否启用积分抵扣', 11, 1),
('payment.points.rate', '100', '积分兑换比例', 'payment', '每100积分抵扣1元', 12, 1),
('hardware.printer.type', 'ESC_POS', '小票打印机类型', 'hardware', 'ESC_POS:ESC/POS指令打印机', 1, 1),
('hardware.printer.port', 'LPT1', '打印机端口', 'hardware', '打印机连接端口，如LPT1、COM1', 2, 1),
('hardware.printer.enabled', 'true', '自动打印启用', 'hardware', '是否自动打印小票', 3, 1),
('hardware.scanner.enabled', 'true', '扫码枪启用', 'hardware', '是否启用扫码枪扫描', 4, 1),
('system.expiry.alert_days', '30', '保质期预警天数', 'system', '距离保质期多少天开始预警', 1, 1),
('system.expiry.critical_days', '7', '保质期危急天数', 'system', '距离保质期多少天标记为危急', 2, 1),
('system.order.prefix', 'SO', '订单号前缀', 'system', '销售订单号前缀', 3, 1),
('system.return.prefix', 'RT', '退货单号前缀', 'system', '退货单号前缀', 4, 1);

-- 插入小票模板
INSERT INTO receipt_template (template_name, template_type, header_text, footer_text, show_qrcode, qrcode_url, is_default, status) VALUES 
('默认销售小票', 1, '=== 宝宝乐园母婴生活馆 ===\n地址：北京市朝阳区建国路88号\n电话：010-88888888\n', '感谢您的光临！\n如有问题请联系我们\n关注公众号享更多优惠', 1, 'https://www.babyshop.com/wechat', 1, 1),
('默认退货小票', 2, '=== 宝宝乐园母婴生活馆 ===\n退货凭证\n地址：北京市朝阳区建国路88号\n电话：010-88888888\n', '如有问题请联系我们\n退货有效期：7天', 0, '', 1, 1);

-- 过期商品表
CREATE TABLE IF NOT EXISTS expired_product (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    batch_id BIGINT NOT NULL COMMENT '批次ID',
    product_sku_id BIGINT NOT NULL COMMENT 'SKU ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    product_name VARCHAR(200) COMMENT '商品名称',
    sku_spec VARCHAR(200) COMMENT '规格描述',
    batch_no VARCHAR(100) COMMENT '批次号',
    expiry_date DATE COMMENT '保质期截止日期',
    expired_date DATE COMMENT '实际过期日期（发现过期的日期）',
    supplier VARCHAR(200) COMMENT '供应商',
    quantity INT DEFAULT 0 COMMENT '过期总数量',
    remaining_quantity INT DEFAULT 0 COMMENT '剩余未处理数量',
    processed_quantity INT DEFAULT 0 COMMENT '已处理数量',
    cost_price DECIMAL(10,2) COMMENT '成本价',
    total_cost DECIMAL(10,2) COMMENT '总成本',
    status TINYINT DEFAULT 1 COMMENT '状态：1待处理，0已完成',
    is_processed TINYINT DEFAULT 0 COMMENT '是否已处理完成：0否，1是',
    inventory_id BIGINT COMMENT '库存ID',
    warehouse_id BIGINT COMMENT '仓库ID',
    note TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_batch_id (batch_id),
    INDEX idx_product_sku_id (product_sku_id),
    INDEX idx_is_processed (is_processed),
    INDEX idx_expired_date (expired_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='过期商品表';

-- 过期产品处理记录表
CREATE TABLE IF NOT EXISTS expired_product_process (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    process_no VARCHAR(50) NOT NULL UNIQUE COMMENT '处理单号',
    expired_product_id BIGINT COMMENT '过期商品ID',
    batch_id BIGINT COMMENT '批次ID',
    product_sku_id BIGINT COMMENT 'SKU ID',
    product_id BIGINT COMMENT '商品ID',
    product_name VARCHAR(200) COMMENT '商品名称',
    sku_spec VARCHAR(200) COMMENT '规格描述',
    batch_no VARCHAR(100) COMMENT '批次号',
    process_type TINYINT NOT NULL COMMENT '处理类型：1退回供应商，2销毁，3内部消耗，4捐赠，5其他',
    process_type_name VARCHAR(50) COMMENT '处理类型名称',
    quantity INT NOT NULL COMMENT '处理数量',
    cost_price DECIMAL(10,2) COMMENT '成本价',
    total_cost DECIMAL(10,2) COMMENT '总成本',
    refund_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '退款金额（退回供应商时）',
    supplier VARCHAR(200) COMMENT '供应商',
    supplier_contact VARCHAR(100) COMMENT '供应商联系方式',
    process_date DATE COMMENT '处理日期',
    operator_id BIGINT COMMENT '操作人ID',
    operator_name VARCHAR(100) COMMENT '操作人姓名',
    status TINYINT DEFAULT 1 COMMENT '状态：1有效，0作废',
    is_imported TINYINT DEFAULT 0 COMMENT '是否通过导入方式：0否，1是',
    import_batch_no VARCHAR(50) COMMENT '导入批次号',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_process_no (process_no),
    INDEX idx_expired_product_id (expired_product_id),
    INDEX idx_batch_id (batch_id),
    INDEX idx_process_type (process_type),
    INDEX idx_process_date (process_date),
    INDEX idx_import_batch_no (import_batch_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='过期产品处理记录表';

-- 插入测试数据：过期商品
INSERT INTO expired_product (batch_id, product_sku_id, product_id, product_name, sku_spec, batch_no, expiry_date, expired_date, supplier, quantity, remaining_quantity, processed_quantity, cost_price, total_cost, status, is_processed, inventory_id, warehouse_id) VALUES 
(12, 17, 6, '嘉宝果泥', '', '20240501001', '2024-06-30', '2024-07-01', '嘉宝供应商D', 30, 10, 20, 18.00, 540.00, 1, 0, 12, 1);

-- 插入测试数据：过期产品处理记录
INSERT INTO expired_product_process (process_no, expired_product_id, batch_id, product_sku_id, product_id, product_name, sku_spec, batch_no, process_type, process_type_name, quantity, cost_price, total_cost, refund_amount, supplier, supplier_contact, process_date, operator_id, operator_name, status, is_imported, import_batch_no, remark) VALUES 
('EP20240701000001', 1, 12, 17, 6, '嘉宝果泥', '', '20240501001', 1, '退回供应商', 10, 18.00, 180.00, 150.00, '嘉宝供应商D', '13800138001', '2024-07-02', 1, '管理员', 1, 0, NULL, '退回10瓶，退款150元'),
('EP20240701000002', 1, 12, 17, 6, '嘉宝果泥', '', '20240501001', 2, '销毁', 10, 18.00, 180.00, 0.00, '嘉宝供应商D', '', '2024-07-02', 1, '管理员', 1, 0, NULL, '销毁10瓶过期果泥');

-- 插入测试数据：保质期预警（已过期的批次）
INSERT INTO expiry_alert (batch_id, product_sku_id, alert_level, days_remaining, alert_time, is_handled, handle_time, handle_note) VALUES 
(12, 17, 2, 0, '2024-06-30 00:00:00', 1, '2024-07-01 10:00:00', '已过期，已生成过期商品记录');