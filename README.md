# 农文旅基地信息服务平台

Spring Boot 3.2 + Thymeleaf + JDBC Template + MySQL 全栈 Web 系统，面向农文旅基地的数字化运营管理平台。

## 功能模块

| 模块 | 说明 |
|------|------|
| 农技服务 | 种植/养殖/病虫害/水肥/农事日历/气象预警知识分类展示 |
| 智能导览 | 景点/农产品/研学活动分类浏览与详情 |
| 在线预约 | 门票/采摘/民宿/研学 4 类预约，类型→项目联动筛选 + 动态费用计算 |
| 农技问答 | 用户提问 → 管理员回复，状态追踪 |
| 用户反馈 | 投诉建议提交 → 管理员处理回复 |
| 管理员后台 | 仪表盘统计、用户管理、内容 CRUD、订单/问答/反馈管理 |

## 技术栈

- **后端**：Java 21 / Spring Boot 3.2 / JDBC Template
- **前端**：Thymeleaf / Bootstrap 5 / Chart.js
- **数据库**：MySQL 8.0
- **权限**：LoginInterceptor + AdminInterceptor 双层拦截器
- **构建**：Maven

## 项目结构

```
src/main/java/com/example/agritourism/
├── entity/        # 7 个实体类
├── dao/           # 7 个数据访问类
├── service/       # 7 个业务逻辑类
├── controller/    # 8 个控制器
└── config/        # WebConfig + 拦截器
src/main/resources/
├── templates/     # 24 个 Thymeleaf 模板
├── static/        # CSS/JS 静态资源
└── application.properties
sql/               # 初始化脚本 + 迁移脚本
```

## 快速启动

```bash
# 1. 创建数据库
mysql -u root -p -e "CREATE DATABASE agri_tourism DEFAULT CHARSET utf8mb4;"

# 2. 导入初始数据
mysql -u root -p agri_tourism < sql/init.sql

# 3. 修改 application.properties 中的数据库连接信息

# 4. 启动
mvn spring-boot:run

# 5. 访问 http://localhost:8080
```
