# 航空公司票务管理系统（Java大作业）

Java 框架编程课程设计：航空公司票务管理系统（含复杂事务管理）。

## 技术栈
- **后端**：Spring Boot 3.4 + MyBatis 3 + Spring `@Transactional`
- **数据库**：MySQL 8.0
- **前端**：Thymeleaf + Bootstrap 5（极简页面）
- **构建**：Maven + JDK 21

## 数据库表结构（4 张核心表）
1. `user`：旅客与管理员账号
2. `passenger`：旅客常用乘机人信息
3. `flight`：航班信息及经济舱/商务舱票价与余票
4. `ticket_order`：机票订单及状态流转（待支付 / 已出票 / 已退票）

## 快速启动
1. 执行 `sql/schema.sql` 初始化数据库与示例数据。
2. 修改 `src/main/resources/application.yml` 中的 MySQL 用户名与密码（或设置环境变量 `DB_PASSWORD`）。
3. 在 IDEA 中运行 `AirlineApplication`，浏览器访问 `http://localhost:8080`。
   - 测试管理员：`admin` / `123456`
   - 测试旅客：`alice` / `123456`
