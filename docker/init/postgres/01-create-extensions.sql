-- 数据库首次启动时执行(由 docker-entrypoint-initdb.d 自动加载).
-- 注意:此脚本仅在 ./docker/data/postgres 为空的"首次初始化"时执行.
-- 后续启动若已有数据目录,此脚本会被跳过,因此 Flyway 的 V1 还会再次声明 IF NOT EXISTS 装一遍.

CREATE EXTENSION IF NOT EXISTS ltree;
CREATE EXTENSION IF NOT EXISTS vector;
CREATE EXTENSION IF NOT EXISTS pg_trgm;
