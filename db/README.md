# 数据库目录

- `schema.sql`：MySQL 8.0 表结构。
- `seed.sql`：18 个一级分类、77 个二级分类、385 个商品；不含账号和订单数据。

## 初始化

本地 MySQL 8：

```sql
SOURCE db/schema.sql;
```

Docker Compose 启动时，MySQL 会在首次初始化数据卷时执行
`/docker-entrypoint-initdb.d/` 下的 SQL（当前挂载 `schema.sql` 和 `seed.sql`）。

> 重置数据库需要删除 MySQL 数据卷；上线前请先备份。
