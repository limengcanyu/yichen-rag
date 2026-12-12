-- F01 基线：只建 schema 与向量扩展。
-- 业务表由 F03 落地；脚本一经合入不可修改，后续一律新增版本。
create schema if not exists rag;

create extension if not exists vector;