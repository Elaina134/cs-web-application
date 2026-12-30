网站访问地址：http://8.138.230.78

管理员账户：admin

管理员密码：admin@123456

姓名：丁露鑫

学号：202430450519



星槎商城是一个在线购物网站：后端使用 Spring Boot 3 + MyBatis + MySQL 8，前端使用 Vue 3 + Vite + Element Plus，Nginx 作为统一入口。

## 技术

- 后端：JDK 17+、Spring Boot 3、Maven、MyBatis
- 数据库：MySQL 8
- 前端：Vue 3、Vite、Element Plus、Vue Router
- 登录态：Session + Cookie + BCrypt
- 部署：Nginx、Docker Compose
- 站点入口：Linux 服务器，默认通过公网 IP 访问

## 目录结构

```text
xingcha-mall/
├─ backend/                  Spring Boot 3 + MyBatis 后端服务
│  ├─ pom.xml
│  ├─ Dockerfile
│  └─ src/main/java/com/xingcha/mall/
│     ├─ auth/               注册、登录、注销、当前用户
│     ├─ user/               个人资料、登录密码
│     ├─ wallet/             钱包余额、流水、支付密码
│     ├─ category/           一级/二级分类
│     ├─ product/            商品查询与详情
│     ├─ cart/               购物车
│     ├─ order/              订单
│     ├─ payment/            钱包支付
│     ├─ favorite/           商品收藏
│     ├─ review/             商品评价
│     ├─ file/               商品封面上传
│     ├─ mail/               邮件 Outbox 与发送
│     ├─ report/             销售统计报表
│     └─ admin/              管理后台商品、订单接口
├─ frontend/                 Vue 3 + Vite + Element Plus
│  ├─ public/seed/products/  385 张 SVG 商品矢量插画
│  ├─ nginx.conf
│  ├─ Dockerfile
│  └─ src/
├─ db/
│  ├─ schema.sql             表结构
│  └─ seed.sql               分类与商品数据
├─ deploy/
│  ├─ docker-compose.yml
│  ├─ .env.example
│  └─ backup.sh
└─ README.md
```

## 功能

- 用户注册、用户名/邮箱登录、注销；
- 个人资料修改、登录密码修改；
- 新用户注册时自动开通星槎钱包并发放 100000.00 初始余额，写入注册赠送流水；
- 钱包余额、钱包流水、6 位支付密码设置/修改；
- 购物车加购、修改数量、移除商品、金额合计；
- 结算下单、收货信息、库存校验、请求编号防重复提交；
- 星槎钱包支付、支付密码校验、余额扣减、支付流水、重复支付拦截；
- 订单列表、状态筛选、订单详情、取消未支付订单、确认收货；
- 管理员订单查询、按状态/关键字/下单日期筛选、发货、填写物流信息、取消未支付订单；
- 管理员销售看板：销售总额、有效订单数、销售件数、客单价、每日趋势、分类销售、热销商品 Top 10、日期筛选；
- 管理员商品管理：列表筛选、新增、修改、逻辑删除、上下架、封面上传；
- 商品评价：商品详情展示平均评分与评价列表，已完成订单的顾客可发表评价；
- 商品收藏：商品详情收藏/取消收藏，个人收藏列表；
- 支付成功与发货邮件 Outbox；
- 商品列表、关键字搜索、分类筛选、价格筛选、排序、分页；
- 商品详情、分类路径、库存状态、评价与收藏；
