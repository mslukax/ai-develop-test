-- 移除历史版本中的唯一键，避免软删除后重新添加同名楼栋/房间/用户名/字典时报唯一键错误。
-- 重复校验改由业务层完成：只拦截未删除的同名数据。

SET @drop_building_index = IF(
    EXISTS(SELECT 1 FROM information_schema.statistics
           WHERE table_schema = DATABASE() AND table_name = 'biz_building' AND index_name = 'uk_building_name'),
    'ALTER TABLE biz_building DROP INDEX uk_building_name',
    'SELECT 1'
);
PREPARE stmt_building FROM @drop_building_index;
EXECUTE stmt_building;
DEALLOCATE PREPARE stmt_building;

SET @drop_room_index = IF(
    EXISTS(SELECT 1 FROM information_schema.statistics
           WHERE table_schema = DATABASE() AND table_name = 'biz_room' AND index_name = 'uk_room_no_building'),
    'ALTER TABLE biz_room DROP INDEX uk_room_no_building',
    'SELECT 1'
);
PREPARE stmt_room FROM @drop_room_index;
EXECUTE stmt_room;
DEALLOCATE PREPARE stmt_room;

SET @drop_user_index = IF(
    EXISTS(SELECT 1 FROM information_schema.statistics
           WHERE table_schema = DATABASE() AND table_name = 'sys_user' AND index_name <> 'PRIMARY' AND non_unique = 0),
    (SELECT CONCAT('ALTER TABLE sys_user ', GROUP_CONCAT(CONCAT('DROP INDEX `', INDEX_NAME, '`') SEPARATOR ', '))
     FROM information_schema.statistics
     WHERE table_schema = DATABASE() AND table_name = 'sys_user' AND index_name <> 'PRIMARY' AND non_unique = 0),
    'SELECT 1'
);
PREPARE stmt_user FROM @drop_user_index;
EXECUTE stmt_user;
DEALLOCATE PREPARE stmt_user;

SET @drop_dict_type_index = IF(
    EXISTS(SELECT 1 FROM information_schema.statistics
           WHERE table_schema = DATABASE() AND table_name = 'sys_dict_type' AND index_name <> 'PRIMARY' AND non_unique = 0),
    (SELECT CONCAT('ALTER TABLE sys_dict_type ', GROUP_CONCAT(CONCAT('DROP INDEX `', INDEX_NAME, '`') SEPARATOR ', '))
     FROM information_schema.statistics
     WHERE table_schema = DATABASE() AND table_name = 'sys_dict_type' AND index_name <> 'PRIMARY' AND non_unique = 0),
    'SELECT 1'
);
PREPARE stmt_dict_type FROM @drop_dict_type_index;
EXECUTE stmt_dict_type;
DEALLOCATE PREPARE stmt_dict_type;

SET @drop_dict_data_index = IF(
    EXISTS(SELECT 1 FROM information_schema.statistics
           WHERE table_schema = DATABASE() AND table_name = 'sys_dict_data' AND index_name <> 'PRIMARY' AND non_unique = 0),
    (SELECT CONCAT('ALTER TABLE sys_dict_data ', GROUP_CONCAT(CONCAT('DROP INDEX `', INDEX_NAME, '`') SEPARATOR ', '))
     FROM information_schema.statistics
     WHERE table_schema = DATABASE() AND table_name = 'sys_dict_data' AND index_name <> 'PRIMARY' AND non_unique = 0),
    'SELECT 1'
);
PREPARE stmt_dict_data FROM @drop_dict_data_index;
EXECUTE stmt_dict_data;
DEALLOCATE PREPARE stmt_dict_data;

-- 菜单顺序：费用管理在收租与账单管理上面。
UPDATE sys_menu SET sort = 6 WHERE path = '/bill' AND deleted = 0;
UPDATE sys_menu SET sort = 5 WHERE path = '/fee' AND deleted = 0;

-- 抄表记录增加表阈值，用于水表/电表满量程归零后的用量计算。
SET @has_meter_threshold = IF(
    EXISTS(SELECT 1 FROM information_schema.columns
           WHERE table_schema = DATABASE() AND table_name = 'biz_meter_reading' AND column_name = 'meter_threshold'),
    'SELECT 1',
    'ALTER TABLE biz_meter_reading ADD COLUMN meter_threshold DECIMAL(12,2) DEFAULT NULL COMMENT ''meter rollover threshold'' AFTER current_reading'
);
PREPARE stmt_meter_threshold FROM @has_meter_threshold;
EXECUTE stmt_meter_threshold;
DEALLOCATE PREPARE stmt_meter_threshold;
