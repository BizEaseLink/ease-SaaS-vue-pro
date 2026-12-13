-- fruit 模块单元测试清理脚本
-- 测试使用 @MockBean mock 所有 Mapper，不访问真实数据库，此文件仅满足 BaseDbUnitTest 的 @Sql 要求
-- 添加一条无害的 SQL 以满足非空校验
SELECT 1;
