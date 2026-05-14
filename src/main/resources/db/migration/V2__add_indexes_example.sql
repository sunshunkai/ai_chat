-- =============================================
-- 数据库迁移脚本 v2
-- 创建日期: 2026-05-14
-- 说明: 示例ALTER迁移脚本（添加索引示例）
-- 使用方式: 如需添加新字段，在下方添加ALTER语句
-- =============================================

-- 示例：给chat_sessions添加索引（仅执行一次）
-- ALTER TABLE chat_sessions ADD INDEX idx_user_updated (user_id, updated_at);

-- 示例：给chat_messages添加索引以提升按session_id查询性能
-- ALTER TABLE chat_messages ADD INDEX idx_session_created (session_id, created_at);

-- 示例：给orders添加索引
-- ALTER TABLE orders ADD INDEX idx_user_status (user_id, status);
