-- ============================================================
-- 叉车调度与维保记录系统 - 数据库初始化脚本
-- 数据库: forklift_dispatch
-- ============================================================

CREATE DATABASE IF NOT EXISTS forklift_dispatch DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE forklift_dispatch;

-- ============================================================
-- 1. 叉车档案表
-- 存储每台叉车的基础信息、实时状态及维保里程阈值
-- ============================================================
DROP TABLE IF EXISTS `forklift`;
CREATE TABLE `forklift` (
    `id`                        BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `vehicle_code`              VARCHAR(32)  NOT NULL                COMMENT '车辆编号，如 FC-001，唯一标识',
    `model`                     VARCHAR(64)  NOT NULL                COMMENT '车型，如 杭叉CPCD50、合力H2000',
    `manufacturer`              VARCHAR(64)  DEFAULT NULL            COMMENT '制造商/品牌',
    `load_capacity_kg`          INT          NOT NULL                COMMENT '额定载重(kg)，决定可搬运货物上限',
    `fuel_type`                 VARCHAR(16)  NOT NULL                COMMENT '动力类型: ELECTRIC-电动 / FUEL-燃油 / HYBRID-混合',
    `purchase_date`             DATE         DEFAULT NULL            COMMENT '购入日期，用于计算折旧与使用年限',
    `current_location`          VARCHAR(128) DEFAULT NULL            COMMENT '当前位置(库区/月台)，由外部GPS系统回填',
    `current_location_x`        DECIMAL(10,6) DEFAULT NULL           COMMENT '当前经度坐标，由外部GPS系统回填',
    `current_location_y`        DECIMAL(10,6) DEFAULT NULL           COMMENT '当前纬度坐标，由外部GPS系统回填',
    `work_status`               VARCHAR(16)  NOT NULL DEFAULT 'IDLE' COMMENT '工作状态: IDLE-空闲 / WORKING-作业中 / MAINTENANCE-维修中',
    `battery_level`             INT          DEFAULT NULL            COMMENT '电量剩余(%)，电动叉车适用，范围0-100',
    `fuel_level`                INT          DEFAULT NULL            COMMENT '油量剩余(%)，燃油叉车适用，范围0-100',
    `total_mileage_km`          DECIMAL(10,2) DEFAULT 0.00           COMMENT '累计行驶里程(km)，用于触发保养提醒',
    `total_runtime_hours`       DECIMAL(10,2) DEFAULT 0.00           COMMENT '累计运行时长(h)，用于触发保养提醒',
    `next_maintenance_mileage_km` DECIMAL(10,2) DEFAULT NULL         COMMENT '下次保养里程(km)，达到此里程自动触发保养工单',
    `next_maintenance_hours`    DECIMAL(10,2) DEFAULT NULL            COMMENT '下次保养运行时长(h)，达到此时长自动触发保养工单',
    `maintenance_interval_km`   DECIMAL(10,2) DEFAULT 500.00         COMMENT '保养间隔里程(km)，默认500km',
    `maintenance_interval_hours` DECIMAL(10,2) DEFAULT 200.00        COMMENT '保养间隔运行时长(h)，默认200h',
    `last_maintenance_date`     DATE         DEFAULT NULL            COMMENT '上次保养完成日期',
    `qr_code`                   VARCHAR(128) DEFAULT NULL            COMMENT '二维码唯一标识，用于扫码快速查看车辆详情',
    `deleted`                   TINYINT      DEFAULT 0               COMMENT '逻辑删除: 0-未删除 / 1-已删除',
    `create_time`               DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`               DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_vehicle_code` (`vehicle_code`),
    UNIQUE KEY `uk_qr_code` (`qr_code`),
    KEY `idx_work_status` (`work_status`),
    KEY `idx_fuel_type` (`fuel_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='叉车档案表 - 记录每台叉车的设备信息与实时状态';

-- ============================================================
-- 2. 驾驶员信息表
-- 管理叉车驾驶员资质、在岗状态与当前驾驶车辆
-- ============================================================
DROP TABLE IF EXISTS `driver`;
CREATE TABLE `driver` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `employee_code`     VARCHAR(32)  NOT NULL                COMMENT '工号，如 D-1001，唯一标识',
    `name`              VARCHAR(32)  NOT NULL                COMMENT '姓名',
    `phone`             VARCHAR(20)  DEFAULT NULL            COMMENT '联系电话',
    `license_type`      VARCHAR(32)  DEFAULT NULL            COMMENT '准驾类型，如 叉车证N1、N2',
    `license_expire_date` DATE       DEFAULT NULL            COMMENT '证件有效期，到期前自动提醒',
    `status`            VARCHAR(16)  NOT NULL DEFAULT 'ON_DUTY' COMMENT '状态: ON_DUTY-在岗 / OFF_DUTY-休息 / LEAVE-请假',
    `current_forklift_id` BIGINT     DEFAULT NULL            COMMENT '当前驾驶叉车ID，关联forklift.id',
    `deleted`           TINYINT      DEFAULT 0               COMMENT '逻辑删除: 0-未删除 / 1-已删除',
    `create_time`       DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`       DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_employee_code` (`employee_code`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='驾驶员信息表 - 管理驾驶员资质与在岗状态';

-- ============================================================
-- 3. 调度记录表
-- 记录搬运任务的创建、推荐、接单及完成全过程
-- ============================================================
DROP TABLE IF EXISTS `dispatch_task`;
CREATE TABLE `dispatch_task` (
    `id`                    BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `task_code`             VARCHAR(32)  NOT NULL                COMMENT '任务编号，如 TASK-20260622-001',
    `forklift_id`           BIGINT       DEFAULT NULL            COMMENT '分配的叉车ID，关联forklift.id',
    `driver_id`             BIGINT       DEFAULT NULL            COMMENT '接单驾驶员ID，关联driver.id',
    `from_location`         VARCHAR(128) NOT NULL                COMMENT '起始位置(库区/月台编号)',
    `to_location`           VARCHAR(128) NOT NULL                COMMENT '目标位置(库区/月台编号)',
    `cargo_description`     VARCHAR(256) DEFAULT NULL            COMMENT '货物描述，如 钢材、电子元件',
    `cargo_weight_kg`       INT          DEFAULT NULL            COMMENT '货物重量(kg)，用于匹配合适载重叉车',
    `priority`              VARCHAR(16)  NOT NULL DEFAULT 'NORMAL' COMMENT '优先级: NORMAL-普通 / URGENT-紧急',
    `status`                VARCHAR(16)  NOT NULL DEFAULT 'PENDING' COMMENT '任务状态: PENDING-待接单 / ACCEPTED-已接单 / IN_PROGRESS-进行中 / COMPLETED-已完成 / CANCELLED-已取消',
    `recommended_forklifts` TEXT         DEFAULT NULL            COMMENT '系统推荐叉车列表(JSON)，含推荐理由及评分',
    `remark`                VARCHAR(512) DEFAULT NULL            COMMENT '备注',
    `create_by`             VARCHAR(32)  DEFAULT NULL            COMMENT '创建人(管理员工号)',
    `accept_time`           DATETIME     DEFAULT NULL            COMMENT '驾驶员接单时间',
    `start_time`            DATETIME     DEFAULT NULL            COMMENT '任务开始执行时间',
    `complete_time`         DATETIME     DEFAULT NULL            COMMENT '任务完成时间',
    `deleted`               TINYINT      DEFAULT 0               COMMENT '逻辑删除: 0-未删除 / 1-已删除',
    `create_time`           DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`           DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_task_code` (`task_code`),
    KEY `idx_forklift_id` (`forklift_id`),
    KEY `idx_driver_id` (`driver_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='调度记录表 - 记录搬运任务全生命周期';

-- ============================================================
-- 4. 维保工单表
-- 管理保养/维修工单，强制上传维修前后照片及更换配件清单
-- ============================================================
DROP TABLE IF EXISTS `maintenance_order`;
CREATE TABLE `maintenance_order` (
    `id`                        BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_code`                VARCHAR(32)  NOT NULL                COMMENT '工单编号，如 WO-20260622-001',
    `forklift_id`               BIGINT       NOT NULL               COMMENT '叉车ID，关联forklift.id',
    `maintenance_type`          VARCHAR(16)  NOT NULL               COMMENT '保养类型: SCHEDULED-定期保养 / REPAIR-临时维修 / EMERGENCY-紧急抢修',
    `trigger_reason`            VARCHAR(32)  NOT NULL               COMMENT '触发原因: MILEAGE-里程触发 / RUNTIME-运行时长触发 / MANUAL-人工上报 / EMERGENCY-紧急故障',
    `trigger_mileage_km`        DECIMAL(10,2) DEFAULT NULL           COMMENT '触发时里程(km)，记录触发保养时的里程读数',
    `trigger_runtime_hours`     DECIMAL(10,2) DEFAULT NULL           COMMENT '触发时运行时长(h)，记录触发保养时的运行时长',
    `description`               VARCHAR(512) DEFAULT NULL            COMMENT '问题描述/保养内容说明',
    `status`                    VARCHAR(16)  NOT NULL DEFAULT 'PENDING' COMMENT '工单状态: PENDING-待处理 / IN_PROGRESS-进行中 / PENDING_REVIEW-待审核 / COMPLETED-已完成 / CANCELLED-已取消',
    `before_photos`             TEXT         DEFAULT NULL            COMMENT '维修前照片(JSON数组)，必填，格式: [{"url":"...","name":"..."}]',
    `after_photos`              TEXT         DEFAULT NULL            COMMENT '维修后照片(JSON数组)，结单必填，格式同上',
    `replaced_parts`            TEXT         DEFAULT NULL            COMMENT '更换配件清单(JSON数组)，结单必填，格式: [{"name":"机油滤芯","quantity":1,"spec":"XXX型号"}]',
    `maintenance_date`          DATE         DEFAULT NULL            COMMENT '维保执行日期',
    `maintenance_person`        VARCHAR(32)  DEFAULT NULL            COMMENT '维保人员姓名',
    `cost`                      DECIMAL(10,2) DEFAULT NULL            COMMENT '维保费用(元)',
    `next_maintenance_mileage_km` DECIMAL(10,2) DEFAULT NULL         COMMENT '下次保养里程(km)，结单时根据间隔自动计算',
    `next_maintenance_hours`    DECIMAL(10,2) DEFAULT NULL            COMMENT '下次保养运行时长(h)，结单时根据间隔自动计算',
    `complete_time`             DATETIME     DEFAULT NULL            COMMENT '工单完成时间',
    `deleted`                   TINYINT      DEFAULT 0               COMMENT '逻辑删除: 0-未删除 / 1-已删除',
    `create_time`               DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`               DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_code` (`order_code`),
    KEY `idx_forklift_id` (`forklift_id`),
    KEY `idx_status` (`status`),
    KEY `idx_maintenance_type` (`maintenance_type`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维保工单表 - 管理叉车保养维修记录，强制上传照片和配件清单';

-- ============================================================
-- 初始示例数据
-- ============================================================

INSERT INTO `forklift` (`vehicle_code`, `model`, `manufacturer`, `load_capacity_kg`, `fuel_type`, `purchase_date`, `current_location`, `current_location_x`, `current_location_y`, `work_status`, `battery_level`, `fuel_level`, `total_mileage_km`, `total_runtime_hours`, `next_maintenance_mileage_km`, `next_maintenance_hours`, `maintenance_interval_km`, `maintenance_interval_hours`, `last_maintenance_date`, `qr_code`) VALUES
('FC-001', 'CPCD50', '杭叉', 5000, 'FUEL',  '2023-03-15', 'A区-1号月台', 121.473700, 31.230400, 'IDLE',       NULL, 75, 1250.50, 480.00, 1500.00, 600.00, 500.00, 200.00, '2026-05-10', 'QR-FC-001'),
('FC-002', 'H2000',  '合力', 3000, 'ELECTRIC','2024-01-20', 'B区-3号库',   121.474100, 31.230800, 'IDLE',       85,  NULL, 680.20,  310.50, 1000.00, 500.00, 500.00, 200.00, '2026-04-22', 'QR-FC-002'),
('FC-003', 'CPD30',  '林德', 3000, 'ELECTRIC','2023-08-10', 'C区-5号月台', 121.474500, 31.231200, 'WORKING',    42,  NULL, 1480.00, 590.00, 1500.00, 600.00, 500.00, 200.00, '2026-03-18', 'QR-FC-003'),
('FC-004', 'CPCD70', '大连', 7000, 'FUEL',  '2022-11-05', 'D区-2号库',   121.473300, 31.229900, 'MAINTENANCE', NULL, 30, 2100.80, 820.00, 2100.00, 800.00, 500.00, 200.00, '2026-06-01', 'QR-FC-004'),
('FC-005', 'R70',    '永恒力', 7000, 'FUEL',  '2024-06-18', 'A区-3号月台', 121.473900, 31.230600, 'IDLE',       NULL, 90, 320.00,  150.00, 800.00,  350.00, 500.00, 200.00, '2026-05-28', 'QR-FC-005');

INSERT INTO `driver` (`employee_code`, `name`, `phone`, `license_type`, `license_expire_date`, `status`, `current_forklift_id`) VALUES
('D-1001', '张伟', '13800001001', 'N1', '2027-06-30', 'ON_DUTY',  NULL),
('D-1002', '李强', '13800001002', 'N1', '2027-09-15', 'ON_DUTY',  3),
('D-1003', '王磊', '13800001003', 'N2', '2026-12-20', 'ON_DUTY',  NULL),
('D-1004', '赵刚', '13800001004', 'N1', '2027-03-10', 'OFF_DUTY', NULL),
('D-1005', '陈明', '13800001005', 'N2', '2027-08-01', 'ON_DUTY',  NULL);

INSERT INTO `dispatch_task` (`task_code`, `forklift_id`, `driver_id`, `from_location`, `to_location`, `cargo_description`, `cargo_weight_kg`, `priority`, `status`, `recommended_forklifts`, `create_by`, `accept_time`, `start_time`, `complete_time`) VALUES
('TASK-20260620-001', 1, 1, 'A区-1号月台', 'B区-3号库', '钢材卷板', 4500, 'NORMAL', 'COMPLETED', '[{"forkliftId":1,"score":95,"reason":"载重满足且距离最近"},{"forkliftId":5,"score":82,"reason":"载重满足但距离较远"}]', 'ADMIN', '2026-06-20 08:15:00', '2026-06-20 08:20:00', '2026-06-20 09:30:00'),
('TASK-20260621-001', 2, 3, 'B区-3号库', 'C区-5号月台', '电子元件', 1500, 'NORMAL', 'COMPLETED', '[{"forkliftId":2,"score":96,"reason":"电动叉车适合精密货物"},{"forkliftId":3,"score":78,"reason":"载重满足但电量偏低"}]', 'ADMIN', '2026-06-21 09:00:00', '2026-06-21 09:10:00', '2026-06-21 10:00:00'),
('TASK-20260622-001', NULL, NULL, 'A区-3号月台', 'D区-2号库', '重型机械配件', 6000, 'URGENT', 'PENDING', '[{"forkliftId":5,"score":93,"reason":"载重7t满足且距离近"},{"forkliftId":1,"score":70,"reason":"载重5t不满足6t货物"}]', 'ADMIN', NULL, NULL, NULL);

INSERT INTO `maintenance_order` (`order_code`, `forklift_id`, `maintenance_type`, `trigger_reason`, `trigger_mileage_km`, `trigger_runtime_hours`, `description`, `status`, `before_photos`, `after_photos`, `replaced_parts`, `maintenance_date`, `maintenance_person`, `cost`, `next_maintenance_mileage_km`, `next_maintenance_hours`, `complete_time`) VALUES
('WO-20260601-001', 4, 'SCHEDULED', 'MILEAGE', 2100.00, 800.00, '达到保养里程，常规保养', 'IN_PROGRESS', '[{"url":"/uploads/wo/before/1.jpg","name":"发动机舱正面"},{"url":"/uploads/wo/before/2.jpg","name":"液压系统"}]', NULL, NULL, '2026-06-01', '刘师傅', NULL, NULL, NULL, NULL),
('WO-20260510-001', 1, 'SCHEDULED', 'MILEAGE', 1000.00, 400.00, '定期保养：更换机油、滤芯，检查液压系统', 'COMPLETED', '[{"url":"/uploads/wo/before/3.jpg","name":"整车外观"}]', '[{"url":"/uploads/wo/after/1.jpg","name":"保养后发动机舱"},{"url":"/uploads/wo/after/2.jpg","name":"新滤芯安装"}]', '[{"name":"机油","quantity":1,"spec":"5W-30 4L"},{"name":"机油滤芯","quantity":1,"spec":"OC-510型号"},{"name":"液压油滤芯","quantity":1,"spec":"HF-202型号"}]', '2026-05-10', '刘师傅', 1280.00, 1500.00, 600.00, '2026-05-10 16:30:00');
