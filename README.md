# 熙心健康 · 体检预约与报告管理平台

一个前后端分离的体检业务系统：用户端完成「选套餐 → 预约 → 查看报告」，管理端完成后台运营（套餐、预约、报告、用户）。

- **后端**：Java 8 + Spring Boot 2.6.4 + MyBatis + MySQL 8.0，JWT 登录态，11 张表
- **前端**：Vue 3 + Vite，用户端与管理端两套独立工程
- **数据**：`sql/tijian.sql` 含建表语句与演示数据，导入即可跑

## 一、仓库结构

```text
xixin-health/
├── tijianserver/        用户端后端（预约、报告、个人中心）
├── tijiancmsserver/     管理端后端（套餐、预约、报告、用户管理）
├── tijianfront/         用户端前端（Vue 3 + Vite）
├── tijiancmsfront/      管理端前端（Vue 3 + Vite）
└── sql/tijian.sql       建表 + 初始数据
```

## 二、功能范围

| 端 | 能力 |
| --- | --- |
| 用户端 | 注册登录、体检套餐浏览与筛选、在线预约与改期、预约记录、体检报告查询、个人信息维护 |
| 管理端 | 套餐维护（含套餐包含项目）、预约审核与状态流转、报告录入与导出、用户管理、数据概览 |

共 11 张业务表、13 个 Controller、36 个 HTTP 端点，覆盖「套餐-预约-报告」主链路与后台运营。

## 三、本地运行

```bash
# 1) 建库导数据
mysql -uroot -p -e "CREATE DATABASE tijian DEFAULT CHARSET utf8mb4;"
mysql -uroot -p tijian < sql/tijian.sql

# 2) 数据库口令走环境变量（仓库内不放真实口令）
export DB_PASSWORD=你的数据库密码

# 3) 起后端（用户端 8080 / 管理端 8081，端口见各自 application.yml）
cd tijianserver && mvn spring-boot:run
cd tijiancmsserver && mvn spring-boot:run

# 4) 起前端
cd tijianfront && npm install && npm run serve
cd tijiancmsfront && npm install && npm run serve
```

## 四、实现要点

- **分层清晰**：Controller 只做参数校验与视图组装，业务判断集中在 Service，Mapper 走 MyBatis XML，便于单测与替换。
- **登录态**：JWT 放在请求头，拦截器统一校验；用户端与管理端各自独立的过滤器链，避免越权访问后台接口。
- **预约状态机**：待确认 → 已确认 → 已完成 / 已取消，改期与取消都会回流套餐余量，状态流转在 Service 内做前置校验。
- **报告与套餐解耦**：报告项按套餐快照生成，套餐后续调整不会影响历史报告的可读性。
- **配置外置**：数据库地址、口令、JWT 密钥全部从配置文件 / 环境变量读取，仓库只保留占位符。

## 五、说明

本项目为小组实训成果，开源版已移除成员姓名、学校与课程信息，仅保留可运行的代码、SQL 与说明。
