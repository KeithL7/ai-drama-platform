-- ============================================================
-- V1:启用 PostgreSQL 扩展
-- ============================================================
-- ltree    : 树形结构(course_node 层级路径)
-- vector   : 向量(AI 助教,本期预留)
-- pg_trgm  : 模糊搜索(节点标题模糊查询)
--
-- 容器首次启动时 docker/init/postgres/01-create-extensions.sql 已经装过,
-- 这里再声明 IF NOT EXISTS 是为了:
-- 1) 自带数据库环境(非首次 Docker 初始化)的开发者
-- 2) Flyway 历史记录里有这一行,后续追溯方便
-- ============================================================

CREATE EXTENSION IF NOT EXISTS ltree;
CREATE EXTENSION IF NOT EXISTS vector;
CREATE EXTENSION IF NOT EXISTS pg_trgm;
