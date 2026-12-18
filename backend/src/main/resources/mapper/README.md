# MyBatis XML 目录

后续业务模块的 Mapper XML 按模块放在此目录下，例如：

```text
mapper/
├─ auth/UserMapper.xml
├─ product/ProductMapper.xml
└─ order/OrderMapper.xml
```

当前已有用户、钱包、分类、商品等 Mapper。Mapper 接口使用 `@Mapper` 注解，
SQL 中使用 `#{}` 参数化，禁止用 `${}` 拼接用户输入。
