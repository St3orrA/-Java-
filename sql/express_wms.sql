-- ============================================================
-- 快递物流仓库管理系统 数据库初始化脚本
-- 适用版本：MySQL 8.0 及以上（推荐 8.4 LTS）
--
-- 注意：本脚本会删除并重建 express_wms 中的业务表，
--       仅用于首次初始化或重置演示数据，已有数据会被清空。
-- ============================================================

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS express_wms
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_0900_ai_ci;

-- 本地演示账号：wms_user / wms123456（仅用于本地课程项目）
CREATE USER IF NOT EXISTS 'wms_user'@'localhost' IDENTIFIED BY 'wms123456';
GRANT ALL PRIVILEGES ON express_wms.* TO 'wms_user'@'localhost';
FLUSH PRIVILEGES;

USE express_wms;

DROP TABLE IF EXISTS outbound_record;
DROP TABLE IF EXISTS inbound_record;
DROP TABLE IF EXISTS inventory;
DROP TABLE IF EXISTS goods;

-- ------------------------------------------------------------
-- 货物信息
-- ------------------------------------------------------------
CREATE TABLE goods (
    id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    goods_no    VARCHAR(32)   NOT NULL COMMENT '货物编号',
    name        VARCHAR(100)  NOT NULL COMMENT '货物名称',
    category    VARCHAR(32)   NOT NULL COMMENT '货物类型',
    spec        VARCHAR(64)   NOT NULL DEFAULT '' COMMENT '规格',
    unit        VARCHAR(16)   NOT NULL COMMENT '计量单位',
    weight      DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '重量（kg）',
    owner       VARCHAR(64)   NOT NULL DEFAULT '' COMMENT '货主',
    remark      VARCHAR(255)  NOT NULL DEFAULT '' COMMENT '备注',
    created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_goods_no (goods_no),
    CONSTRAINT chk_goods_weight CHECK (weight >= 0)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '货物信息';

-- ------------------------------------------------------------
-- 库存：按“货物 + 库位”保存数量
-- ------------------------------------------------------------
CREATE TABLE inventory (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    goods_id    BIGINT      NOT NULL COMMENT '货物ID',
    location    VARCHAR(32) NOT NULL COMMENT '库位',
    quantity    INT         NOT NULL COMMENT '库存数量',
    updated_at  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_inventory_goods_location (goods_id, location),
    KEY idx_inventory_location (location),
    CONSTRAINT fk_inventory_goods FOREIGN KEY (goods_id) REFERENCES goods (id) ON DELETE RESTRICT,
    CONSTRAINT chk_inventory_quantity CHECK (quantity > 0)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '库存';

-- ------------------------------------------------------------
-- 入库记录：保存后不修改、不删除
-- ------------------------------------------------------------
CREATE TABLE inbound_record (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    inbound_no   VARCHAR(32)  NOT NULL COMMENT '入库单号',
    goods_id     BIGINT       NOT NULL COMMENT '货物ID',
    location     VARCHAR(32)  NOT NULL COMMENT '入库库位',
    quantity     INT          NOT NULL COMMENT '入库数量',
    source       VARCHAR(100) NOT NULL DEFAULT '' COMMENT '来源/快递公司',
    operator     VARCHAR(32)  NOT NULL COMMENT '操作人',
    inbound_time DATETIME     NOT NULL COMMENT '入库时间',
    remark       VARCHAR(255) NOT NULL DEFAULT '' COMMENT '备注',
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '记录创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_inbound_no (inbound_no),
    KEY idx_inbound_goods (goods_id),
    KEY idx_inbound_time (inbound_time),
    CONSTRAINT fk_inbound_goods FOREIGN KEY (goods_id) REFERENCES goods (id) ON DELETE RESTRICT,
    CONSTRAINT chk_inbound_quantity CHECK (quantity > 0)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '入库记录';

-- ------------------------------------------------------------
-- 出库记录：保存后不修改、不删除
-- ------------------------------------------------------------
CREATE TABLE outbound_record (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    outbound_no   VARCHAR(32)  NOT NULL COMMENT '出库单号',
    goods_id      BIGINT       NOT NULL COMMENT '货物ID',
    location      VARCHAR(32)  NOT NULL COMMENT '出库库位',
    quantity      INT          NOT NULL COMMENT '出库数量',
    target        VARCHAR(100) NOT NULL COMMENT '去向/客户',
    operator      VARCHAR(32)  NOT NULL COMMENT '操作人',
    outbound_time DATETIME     NOT NULL COMMENT '出库时间',
    remark        VARCHAR(255) NOT NULL DEFAULT '' COMMENT '备注',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '记录创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_outbound_no (outbound_no),
    KEY idx_outbound_goods (goods_id),
    KEY idx_outbound_time (outbound_time),
    CONSTRAINT fk_outbound_goods FOREIGN KEY (goods_id) REFERENCES goods (id) ON DELETE RESTRICT,
    CONSTRAINT chk_outbound_quantity CHECK (quantity > 0)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '出库记录';

-- ============================================================
-- 演示数据：6 种货物、8 个库位、8 条入库、5 条出库
-- ============================================================

INSERT INTO goods (id, goods_no, name, category, spec, unit, weight, owner, remark, created_at, updated_at) VALUES
(1, 'HW001', '文件档案', '文件', 'A4 标准档案盒', '件', 0.50, '顺丰速运', '轻拿轻放，注意防潮', '2026-12-18 09:00:00', '2026-12-18 09:00:00'),
(2, 'HW002', '日用百货', '日用品', '标准纸箱', '箱', 12.00, '中通云仓', '电商日用品批次', '2026-12-18 09:10:00', '2026-12-18 09:10:00'),
(3, 'HW003', '蓝牙耳机', '电子产品', '盒装', '盒', 0.30, '圆通速递', '防震防压', '2026-12-18 09:20:00', '2026-12-18 09:20:00'),
(4, 'HW004', '冬季外套', '服装', 'L/XL 混装', '件', 1.20, '韵达快递', '换季备货', '2026-12-18 09:30:00', '2026-12-18 09:30:00'),
(5, 'HW005', '坚果礼盒', '食品', '1kg/盒', '盒', 1.10, '京东物流', '注意保质期', '2026-12-18 09:40:00', '2026-12-18 09:40:00'),
(6, 'HW006', 'Java 程序设计教材', '图书', '16 开', '本', 0.80, '新华书店', '教材专送', '2026-12-18 09:50:00', '2026-12-18 09:50:00');

INSERT INTO inbound_record (inbound_no, goods_id, location, quantity, source, operator, inbound_time, remark) VALUES
('RK20261220-001', 1, 'A-01-01', 30, '顺丰速运', 'admin', '2026-12-20 09:10:00', '月度文件批次'),
('RK20261221-001', 2, 'A-01-02', 18, '中通快递', 'admin', '2026-12-21 10:30:00', '电商日用品到仓'),
('RK20261222-001', 3, 'B-01-01', 45, '圆通速递', 'admin', '2026-12-22 14:05:00', '电子产品到仓'),
('RK20261223-001', 4, 'B-01-02', 25, '韵达快递', 'admin', '2026-12-23 08:50:00', '冬季服装批次'),
('RK20261224-001', 5, 'A-02-01', 16, '京东物流', 'admin', '2026-12-24 11:20:00', '食品批次'),
('RK20261224-002', 1, 'A-02-02', 10, '顺丰速运', 'admin', '2026-12-24 15:00:00', '文件补货'),
('RK20261225-001', 6, 'B-02-01', 40, '中国邮政', 'admin', '2026-12-25 15:40:00', '教材到仓'),
('RK20261225-002', 4, 'B-02-02', 15, '韵达快递', 'admin', '2026-12-25 16:10:00', '服装补货');

INSERT INTO outbound_record (outbound_no, goods_id, location, quantity, target, operator, outbound_time, remark) VALUES
('CK20261226-001', 1, 'A-01-01', 8, '城东营业部', 'admin', '2026-12-26 10:00:00', '网点调拨'),
('CK20261227-001', 3, 'B-01-01', 12, '线上订单', 'admin', '2026-12-27 13:30:00', '电商发货'),
('CK20261228-001', 2, 'A-01-02', 5, '社区团购', 'admin', '2026-12-28 09:15:00', '团购配送'),
('CK20261229-001', 5, 'A-02-01', 4, '企业福利', 'admin', '2026-12-29 16:20:00', '企业采购'),
('CK20261230-001', 6, 'B-02-01', 6, '高校书店', 'admin', '2026-12-30 08:40:00', '教材配送');

INSERT INTO inventory (goods_id, location, quantity, updated_at) VALUES
(1, 'A-01-01', 22, '2026-12-26 10:00:00'),
(1, 'A-02-02', 10, '2026-12-24 15:00:00'),
(2, 'A-01-02', 13, '2026-12-28 09:15:00'),
(3, 'B-01-01', 33, '2026-12-27 13:30:00'),
(4, 'B-01-02', 25, '2026-12-23 08:50:00'),
(4, 'B-02-02', 15, '2026-12-25 16:10:00'),
(5, 'A-02-01', 12, '2026-12-29 16:20:00'),
(6, 'B-02-01', 34, '2026-12-30 08:40:00');
