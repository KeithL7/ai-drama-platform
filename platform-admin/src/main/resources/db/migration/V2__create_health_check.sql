-- ============================================================
-- V2:健康检查表(切片 1)
-- ============================================================
-- 用于跑通"前端 → 后端 → 数据库"最短链路.
-- 每次 GET /api/health 会插入一条记录,返回数据库当前时间.
-- ============================================================

CREATE TABLE health_check (
    id          BIGSERIAL PRIMARY KEY,
    status      VARCHAR(20) NOT NULL,
    checked_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE health_check IS '健康检查记录(切片 1,验证 JDBC 通路)';
COMMENT ON COLUMN health_check.status IS '检查状态,目前固定为 OK';
COMMENT ON COLUMN health_check.checked_at IS '检查时间(由后端写入数据库 NOW())';
