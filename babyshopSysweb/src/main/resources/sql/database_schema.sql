-- 创建数据库
CREATE DATABASE IF NOT EXISTS babyshop_cashier DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE babyshop_cashier;

-- 1. 会员等级表
DROP TABLE IF EXISTS member_level;
CREATE TABLE member_level (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    level_name VARCHAR(50) NOT NULL COMMENT '等级名称',
    level_code VARCHAR(20) NOT NULL COMMENT '等级编码',
    min_points INT DEFAULT 0 COMMENT '最低积分要求',
    discount_rate DECIMAL(3,2) DEFAULT 1.00 COMMENT '折扣率(1.00表示不折扣)',
    description VARCHAR(200) COMMENT '等级描述',
    status TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除:0-未删除,1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员等级表';

-- 2. 会员表
DROP TABLE IF EXISTS member;
CREATE TABLE member (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    member_no VARCHAR(32) NOT NULL UNIQUE COMMENT '会员编号',
    member_name VARCHAR(50) NOT NULL COMMENT '会员姓名',
    phone VARCHAR(20) NOT NULL UNIQUE COMMENT '手机号码',
    gender TINYINT COMMENT '性别:0-女,1-男',
    birthday DATE COMMENT '会员生日',
    id_card VARCHAR(18) COMMENT '身份证号',
    email VARCHAR(100) COMMENT '邮箱',
    address VARCHAR(200) COMMENT '联系地址',
    level_id BIGINT COMMENT '会员等级ID',
    total_points INT DEFAULT 0 COMMENT '累计积分',
    available_points INT DEFAULT 0 COMMENT '可用积分',
    total_balance DECIMAL(12,2) DEFAULT 0.00 COMMENT '储值账户余额',
    total_recharge DECIMAL(12,2) DEFAULT 0.00 COMMENT '累计充值金额',
    total_consume DECIMAL(12,2) DEFAULT 0.00 COMMENT '累计消费金额',
    consume_count INT DEFAULT 0 COMMENT '消费次数',
    source VARCHAR(50) COMMENT '会员来源',
    remark TEXT COMMENT '备注',
    status TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除:0-未删除,1-已删除',
    INDEX idx_phone (phone),
    INDEX idx_member_no (member_no),
    INDEX idx_level_id (level_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员表';

-- 3. 宝宝档案表
DROP TABLE IF EXISTS baby_info;
CREATE TABLE baby_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    baby_name VARCHAR(50) COMMENT '宝宝姓名',
    baby_gender TINYINT COMMENT '性别:0-女,1-男',
    baby_birthday DATE COMMENT '宝宝生日',
    expected_birthday DATE COMMENT '预产期(未出生)',
    is_born TINYINT DEFAULT 1 COMMENT '是否已出生:0-未出生,1-已出生',
    weight DECIMAL(5,2) COMMENT '出生体重(kg)',
    height DECIMAL(5,2) COMMENT '出生身高(cm)',
    blood_type VARCHAR(10) COMMENT '血型',
    allergy_history TEXT COMMENT '过敏史',
    consume_preference TEXT COMMENT '消费偏好',
    health_status VARCHAR(200) COMMENT '健康状况',
    remark TEXT COMMENT '备注',
    status TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除:0-未删除,1-已删除',
    INDEX idx_member_id (member_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宝宝档案表';

-- 4. 储值赠额配置表
DROP TABLE IF EXISTS recharge_bonus;
CREATE TABLE recharge_bonus (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    recharge_amount DECIMAL(12,2) NOT NULL COMMENT '充值金额',
    bonus_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '赠送金额',
    bonus_points INT DEFAULT 0 COMMENT '赠送积分',
    description VARCHAR(200) COMMENT '活动描述',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    status TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除:0-未删除,1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='储值赠额配置表';

-- 5. 储值记录表
DROP TABLE IF EXISTS recharge_record;
CREATE TABLE recharge_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    recharge_no VARCHAR(32) NOT NULL UNIQUE COMMENT '充值单号',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    recharge_amount DECIMAL(12,2) NOT NULL COMMENT '充值金额',
    bonus_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '赠送金额',
    bonus_points INT DEFAULT 0 COMMENT '赠送积分',
    total_amount DECIMAL(12,2) COMMENT '到账总金额',
    payment_method VARCHAR(20) COMMENT '支付方式',
    operator VARCHAR(50) COMMENT '操作人员',
    remark VARCHAR(200) COMMENT '备注',
    status TINYINT DEFAULT 1 COMMENT '状态:0-失败,1-成功',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除:0-未删除,1-已删除',
    INDEX idx_member_id (member_id),
    INDEX idx_recharge_no (recharge_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='储值记录表';

-- 6. 积分记录表
DROP TABLE IF EXISTS point_record;
CREATE TABLE point_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    record_no VARCHAR(32) NOT NULL UNIQUE COMMENT '记录编号',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    type TINYINT NOT NULL COMMENT '类型:1-获得,2-消费',
    points INT NOT NULL COMMENT '积分数量',
    balance_points INT COMMENT '变动后积分余额',
    source_type VARCHAR(20) COMMENT '来源类型',
    source_id BIGINT COMMENT '来源ID(订单ID/活动ID等)',
    description VARCHAR(200) COMMENT '描述',
    expire_time DATETIME COMMENT '过期时间',
    operator VARCHAR(50) COMMENT '操作人员',
    remark VARCHAR(200) COMMENT '备注',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除:0-未删除,1-已删除',
    INDEX idx_member_id (member_id),
    INDEX idx_record_no (record_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分记录表';

-- 7. 优惠券模板表
DROP TABLE IF EXISTS coupon_template;
CREATE TABLE coupon_template (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    template_no VARCHAR(32) NOT NULL UNIQUE COMMENT '模板编号',
    coupon_name VARCHAR(100) NOT NULL COMMENT '优惠券名称',
    coupon_type TINYINT NOT NULL COMMENT '类型:1-满减券,2-折扣券,3-现金券',
    discount_value DECIMAL(10,2) NOT NULL COMMENT '优惠值(满减金额/折扣率/现金金额)',
    threshold_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '使用门槛(满多少)',
    max_discount DECIMAL(10,2) COMMENT '最大优惠金额(折扣券专用)',
    total_count INT NOT NULL COMMENT '发放总量',
    received_count INT DEFAULT 0 COMMENT '已领取数量',
    used_count INT DEFAULT 0 COMMENT '已使用数量',
    per_limit INT DEFAULT 1 COMMENT '每人限领数量',
    valid_days INT COMMENT '有效天数(领取后N天有效)',
    valid_start_time DATETIME COMMENT '有效开始时间',
    valid_end_time DATETIME COMMENT '有效结束时间',
    use_scope VARCHAR(20) COMMENT '使用范围:ALL-全场,CATEGORY-分类,PRODUCT-指定商品',
    scope_value VARCHAR(500) COMMENT '范围值(分类ID/商品ID,多个逗号分隔)',
    description TEXT COMMENT '使用说明',
    status TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除:0-未删除,1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券模板表';

-- 8. 会员优惠券表
DROP TABLE IF EXISTS member_coupon;
CREATE TABLE member_coupon (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    coupon_no VARCHAR(32) NOT NULL UNIQUE COMMENT '优惠券编号',
    template_id BIGINT NOT NULL COMMENT '模板ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    coupon_name VARCHAR(100) NOT NULL COMMENT '优惠券名称',
    coupon_type TINYINT NOT NULL COMMENT '类型:1-满减券,2-折扣券,3-现金券',
    discount_value DECIMAL(10,2) NOT NULL COMMENT '优惠值',
    threshold_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '使用门槛',
    valid_start_time DATETIME COMMENT '有效开始时间',
    valid_end_time DATETIME COMMENT '有效结束时间',
    order_id BIGINT COMMENT '使用的订单ID',
    use_time DATETIME COMMENT '使用时间',
    status TINYINT DEFAULT 1 COMMENT '状态:1-未使用,2-已使用,3-已过期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除:0-未删除,1-已删除',
    INDEX idx_member_id (member_id),
    INDEX idx_template_id (template_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员优惠券表';

-- 9. 商品分类表
DROP TABLE IF EXISTS product_category;
CREATE TABLE product_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    category_name VARCHAR(50) NOT NULL COMMENT '分类名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父级ID',
    level TINYINT DEFAULT 1 COMMENT '层级',
    sort INT DEFAULT 0 COMMENT '排序',
    icon VARCHAR(200) COMMENT '分类图标',
    description VARCHAR(200) COMMENT '描述',
    status TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除:0-未删除,1-已删除',
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- 10. 商品表
DROP TABLE IF EXISTS product;
CREATE TABLE product (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    product_no VARCHAR(32) NOT NULL UNIQUE COMMENT '商品编号',
    product_name VARCHAR(100) NOT NULL COMMENT '商品名称',
    bar_code VARCHAR(50) COMMENT '条形码',
    category_id BIGINT COMMENT '分类ID',
    brand VARCHAR(50) COMMENT '品牌',
    spec VARCHAR(100) COMMENT '规格',
    unit VARCHAR(20) DEFAULT '件' COMMENT '单位',
    cost_price DECIMAL(12,2) COMMENT '成本价',
    sale_price DECIMAL(12,2) NOT NULL COMMENT '售价',
    vip_price DECIMAL(12,2) COMMENT '会员价',
    stock INT DEFAULT 0 COMMENT '库存数量',
    min_stock INT DEFAULT 0 COMMENT '库存预警值',
    max_stock INT COMMENT '库存上限',
    image VARCHAR(200) COMMENT '商品图片',
    description TEXT COMMENT '商品描述',
    suitable_age VARCHAR(50) COMMENT '适用月龄(如0-6个月)',
    points_exchange INT COMMENT '积分兑换所需积分',
    is_hot TINYINT DEFAULT 0 COMMENT '是否热销:0-否,1-是',
    is_new TINYINT DEFAULT 0 COMMENT '是否新品:0-否,1-是',
    is_recommend TINYINT DEFAULT 0 COMMENT '是否推荐:0-否,1-是',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态:0-下架,1-上架',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除:0-未删除,1-已删除',
    INDEX idx_category_id (category_id),
    INDEX idx_product_no (product_no),
    INDEX idx_bar_code (bar_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 11. 支付方式表
DROP TABLE IF EXISTS payment_method;
CREATE TABLE payment_method (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    method_code VARCHAR(20) NOT NULL UNIQUE COMMENT '支付方式编码',
    method_name VARCHAR(50) NOT NULL COMMENT '支付方式名称',
    method_type VARCHAR(20) COMMENT '类型:CASH-现金,CARD-银行卡,WECHAT-微信,ALIPAY-支付宝,MEMBER-会员储值,OTHER-其他',
    config_params TEXT COMMENT '配置参数(JSON格式)',
    description VARCHAR(200) COMMENT '描述',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除:0-未删除,1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付方式表';

-- 12. 订单主表
DROP TABLE IF EXISTS order_info;
CREATE TABLE order_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    order_no VARCHAR(32) NOT NULL UNIQUE COMMENT '订单编号',
    member_id BIGINT COMMENT '会员ID',
    member_name VARCHAR(50) COMMENT '会员姓名',
    member_phone VARCHAR(20) COMMENT '会员电话',
    total_amount DECIMAL(12,2) NOT NULL COMMENT '商品总金额',
    discount_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '优惠金额',
    points_discount DECIMAL(12,2) DEFAULT 0.00 COMMENT '积分抵扣金额',
    coupon_discount DECIMAL(12,2) DEFAULT 0.00 COMMENT '优惠券抵扣金额',
    pay_amount DECIMAL(12,2) NOT NULL COMMENT '实付金额',
    payment_method VARCHAR(20) COMMENT '支付方式编码',
    payment_method_name VARCHAR(50) COMMENT '支付方式名称',
    use_points INT DEFAULT 0 COMMENT '使用积分',
    use_coupon_id BIGINT COMMENT '使用优惠券ID',
    give_points INT DEFAULT 0 COMMENT '赠送积分',
    order_type TINYINT DEFAULT 1 COMMENT '订单类型:1-正常订单,2-退货订单',
    source_order_id BIGINT COMMENT '原订单ID(退货单关联)',
    operator VARCHAR(50) COMMENT '操作人员',
    remark VARCHAR(200) COMMENT '备注',
    status TINYINT DEFAULT 1 COMMENT '状态:1-待支付,2-已支付,3-已完成,4-已取消,5-已退款',
    pay_time DATETIME COMMENT '支付时间',
    finish_time DATETIME COMMENT '完成时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除:0-未删除,1-已删除',
    INDEX idx_member_id (member_id),
    INDEX idx_order_no (order_no),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单主表';

-- 13. 订单明细表
DROP TABLE IF EXISTS order_item;
CREATE TABLE order_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    order_no VARCHAR(32) NOT NULL COMMENT '订单编号',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    product_no VARCHAR(32) COMMENT '商品编号',
    product_name VARCHAR(100) NOT NULL COMMENT '商品名称',
    bar_code VARCHAR(50) COMMENT '条形码',
    spec VARCHAR(100) COMMENT '规格',
    unit VARCHAR(20) COMMENT '单位',
    quantity INT NOT NULL COMMENT '数量',
    sale_price DECIMAL(12,2) NOT NULL COMMENT '售价',
    cost_price DECIMAL(12,2) COMMENT '成本价',
    total_amount DECIMAL(12,2) NOT NULL COMMENT '小计金额',
    discount_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '优惠金额',
    pay_amount DECIMAL(12,2) NOT NULL COMMENT '实付金额',
    give_points INT DEFAULT 0 COMMENT '赠送积分',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除:0-未删除,1-已删除',
    INDEX idx_order_id (order_id),
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

-- 14. 系统配置表
DROP TABLE IF EXISTS system_config;
CREATE TABLE system_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    config_key VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
    config_value TEXT COMMENT '配置值',
    config_name VARCHAR(100) NOT NULL COMMENT '配置名称',
    config_group VARCHAR(50) COMMENT '配置分组',
    config_type VARCHAR(20) DEFAULT 'TEXT' COMMENT '类型:TEXT-文本,NUMBER-数字,JSON-JSON,SELECT-下拉',
    option_values TEXT COMMENT '可选值(下拉类型使用,JSON格式)',
    description VARCHAR(200) COMMENT '描述',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除:0-未删除,1-已删除',
    INDEX idx_config_group (config_group),
    INDEX idx_config_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 15. 育儿知识库表
DROP TABLE IF EXISTS parenting_knowledge;
CREATE TABLE parenting_knowledge (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    category VARCHAR(50) COMMENT '分类',
    suitable_start_age INT COMMENT '适用起始月龄',
    suitable_end_age INT COMMENT '适用结束月龄',
    content TEXT COMMENT '内容',
    summary VARCHAR(500) COMMENT '摘要',
    image VARCHAR(200) COMMENT '封面图片',
    source VARCHAR(100) COMMENT '来源',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除:0-未删除,1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='育儿知识库表';

-- 16. 关怀提醒记录表
DROP TABLE IF EXISTS care_reminder;
CREATE TABLE care_reminder (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    baby_id BIGINT COMMENT '宝宝ID',
    reminder_type VARCHAR(20) NOT NULL COMMENT '提醒类型:BIRTHDAY-生日祝福,AGE_MATCH-月龄推荐,KNOWLEDGE-育儿知识,REVIEW-回访提醒',
    reminder_title VARCHAR(200) COMMENT '提醒标题',
    reminder_content TEXT COMMENT '提醒内容',
    recommend_products VARCHAR(500) COMMENT '推荐商品ID列表',
    knowledge_id BIGINT COMMENT '关联育儿知识ID',
    plan_remind_time DATETIME COMMENT '计划提醒时间',
    actual_remind_time DATETIME COMMENT '实际提醒时间',
    operator VARCHAR(50) COMMENT '提醒操作人',
    contact_result VARCHAR(200) COMMENT '联系结果',
    remark VARCHAR(200) COMMENT '备注',
    status TINYINT DEFAULT 0 COMMENT '状态:0-待提醒,1-已提醒,2-已忽略',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除:0-未删除,1-已删除',
    INDEX idx_member_id (member_id),
    INDEX idx_reminder_type (reminder_type),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='关怀提醒记录表';

-- 17. 硬件配置表
DROP TABLE IF EXISTS hardware_config;
CREATE TABLE hardware_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    hardware_type VARCHAR(50) NOT NULL COMMENT '硬件类型:PRINTER-打印机,SCANNER-扫描枪,CASH_DRAWER-钱箱,WEIGHING-秤,PINPAD-密码键盘',
    hardware_name VARCHAR(100) COMMENT '硬件名称',
    config_params TEXT COMMENT '配置参数(JSON格式)',
    port VARCHAR(50) COMMENT '端口',
    baud_rate INT COMMENT '波特率',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认:0-否,1-是',
    description VARCHAR(200) COMMENT '描述',
    status TINYINT DEFAULT 1 COMMENT '状态:0-禁用,1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除:0-未删除,1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='硬件配置表';

-- 18. 操作日志表
DROP TABLE IF EXISTS operation_log;
CREATE TABLE operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    log_no VARCHAR(32) NOT NULL UNIQUE COMMENT '日志编号',
    operator VARCHAR(50) COMMENT '操作人',
    module VARCHAR(50) COMMENT '操作模块',
    operation VARCHAR(50) COMMENT '操作类型',
    content TEXT COMMENT '操作内容',
    request_url VARCHAR(200) COMMENT '请求URL',
    request_method VARCHAR(10) COMMENT '请求方式',
    request_params TEXT COMMENT '请求参数',
    response_data TEXT COMMENT '响应数据',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    user_agent VARCHAR(200) COMMENT '用户代理',
    status TINYINT COMMENT '状态:0-失败,1-成功',
    error_msg TEXT COMMENT '错误信息',
    execute_time BIGINT COMMENT '执行时间(毫秒)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_operator (operator),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';
