# 校园跑APP后台管理系统

一个基于 Spring Boot + Vue 3 的校园跑步管理系统，用于管理学生跑步任务、记录、成绩统计等功能。

## 项目简介

本系统是一个前后端分离的校园跑步管理平台，为学校体育部门提供便捷的跑步任务管理、学生跑步记录追踪、数据统计分析等功能。

### 主要功能

- 🔐 管理员登录认证（JWT）
- 👥 学生信息管理（支持批量导入）
- 🏃 跑步记录管理与审核
- 📊 数据统计与可视化
- 🎯 跑步任务配置
- 🏫 学院专业管理
- 📍 打卡点与路线管理
- 📢 公告通知发布
- 📋 问卷调查统计
- 🚨 异常记录检测

## 技术栈

### 后端
- Spring Boot 3.2.0
- Spring Security + JWT
- MyBatis-Plus 3.5.5
- MySQL 8.0+
- Maven

### 前端
- Vue 3
- Vite
- Arco Design Vue
- Axios
- Pinia
- Vue Router
- ECharts

## 项目结构

```
campus-running-admin/
├── src/main/java/com/campus/running/
│   ├── common/           # 通用类
│   ├── config/           # 配置类
│   ├── controller/       # 控制器
│   ├── dto/              # 数据传输对象
│   ├── entity/           # 实体类
│   ├── exception/        # 异常处理
│   ├── mapper/           # MyBatis Mapper
│   ├── security/         # 安全认证
│   └── service/          # 业务逻辑
├── src/main/resources/
│   ├── db/               # 数据库脚本
│   ├── mapper/           # MyBatis XML
│   └── application.yml   # 配置文件
├── frontend/             # 前端项目
│   ├── src/
│   │   ├── api/          # API 接口
│   │   ├── components/   # 组件
│   │   ├── router/       # 路由
│   │   ├── stores/       # 状态管理
│   │   └── views/        # 页面
│   └── package.json
└── pom.xml
```

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Node.js 16+

### 后端启动

1. 克隆项目
```bash
git clone https://github.com/huaiminqin/campus-running-admin.git
cd campus-running-admin
```

2. 创建数据库
```sql
CREATE DATABASE campus_running CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

3. 导入数据库脚本
```bash
# 在 MySQL 中依次执行
source src/main/resources/db/schema.sql
source src/main/resources/db/data.sql
```

4. 修改配置文件 `src/main/resources/application.yml`
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/campus_running
    username: root
    password: your_password  # 修改为你的数据库密码
```

5. 启动后端
```bash
mvn spring-boot:run
```

后端服务将在 `http://localhost:8081` 启动

### 前端启动

1. 进入前端目录
```bash
cd frontend
```

2. 安装依赖
```bash
npm install
```

3. 启动开发服务器
```bash
npm run dev
```

前端服务将在 `http://localhost:5173` 启动

### 默认账号

- 管理员账号：`admin`
- 默认密码：`admin123`

## API 文档

主要接口：

- `POST /api/auth/login` - 管理员登录
- `GET /api/dashboard/overview` - 仪表盘概览
- `GET /api/users` - 获取学生列表
- `GET /api/records` - 获取跑步记录
- `GET /api/achievements` - 获取成绩统计
- `POST /api/announcements` - 发布公告
- `GET /api/survey/stats` - 问卷统计

更多接口请查看各 Controller 文件。

## 数据库设计

主要数据表：

- `admins` - 管理员表
- `users` - 学生用户表
- `colleges` - 学院表
- `majors` - 专业表
- `semesters` - 学期表
- `running_tasks` - 跑步任务表
- `running_records` - 跑步记录表
- `student_achievements` - 学生成绩表
- `checkpoints` - 打卡点表
- `running_routes` - 跑步路线表
- `announcements` - 公告表
- `survey_results` - 问卷结果表

## 功能截图

（可添加系统截图）

## 开发计划

- [ ] 数据导出功能优化
- [ ] 移动端适配
- [ ] 实时消息推送
- [ ] 更多数据可视化图表
- [ ] 跑步轨迹地图展示

## 贡献

欢迎提交 Issue 和 Pull Request！

## 许可证

MIT License

## 联系方式

- GitHub: [@huaiminqin](https://github.com/huaiminqin)

---

⭐ 如果这个项目对你有帮助，欢迎 Star！
