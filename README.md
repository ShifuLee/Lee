# 在线实时聊天室

基于前后端分离架构 + WebSocket 技术的在线实时聊天室项目。

## 技术栈

### 前端
- Vue 3 + Composition API
- Element Plus UI 框架
- Vite 构建工具

### 后端
- Spring Boot 2.7.x
- MyBatis 持久层框架
- WebSocket 实时通信
- BCrypt 密码加密

### 数据库
- MySQL 8.0+

## 功能特性

- **用户模块**：用户注册、账号密码登录、退出登录，密码加密存储，区分在线/离线状态
- **公共群聊**：所有在线用户进入统一群聊大厅，实时收发文字消息，消息全员可见
- **在线用户列表**：页面右侧展示当前所有在线用户，实时刷新上下线状态
- **一对一私聊**：支持点击在线用户发起私聊，独立聊天窗口，私聊内容仅双方可见
- **消息记录**：群聊、私聊消息持久化存储，重新登录可查看历史聊天记录
- **基础交互**：消息发送时间展示、区分自己/他人消息样式、禁止空消息发送

## 项目结构

```
chat_project/
├── backend/                    # Spring Boot 后端项目
│   ├── src/main/java/com/example/chat/
│   │   ├── controller/         # REST API 控制层
│   │   ├── service/            # 业务逻辑层
│   │   ├── mapper/             # MyBatis 数据访问层
│   │   ├── entity/             # 数据库实体
│   │   ├── dto/                # 数据传输对象
│   │   ├── config/             # 配置类
│   │   └── handler/            # WebSocket 处理器
│   ├── src/main/resources/
│   │   ├── mapper/             # MyBatis XML 映射文件
│   │   └── application.yml     # 应用配置文件
│   └── pom.xml                 # Maven 依赖管理
├── frontend/                   # Vue 前端项目
│   ├── src/
│   │   ├── components/         # Vue 组件
│   │   ├── utils/              # 工具函数
│   │   ├── App.vue             # 根组件
│   │   ├── main.js             # 入口文件
│   │   └── style.css           # 全局样式
│   ├── index.html              # HTML 模板
│   ├── package.json            # 依赖配置
│   └── vite.config.js          # Vite 配置
├── schema.sql                  # 数据库建表脚本
└── README.md                   # 项目说明文档
```

## 快速开始

### 环境要求

- JDK 1.8+
- Maven 3.6+
- MySQL 8.0+
- Node.js 16+

### 步骤

1. **创建数据库**

```sql
CREATE DATABASE chat_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. **执行建表脚本**

```bash
mysql -u root -p chat_db < schema.sql
```

3. **配置数据库连接**

修改 `backend/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/chat_db?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
```

4. **启动后端服务**

```bash
cd backend
mvn spring-boot:run
```

后端服务将在 http://localhost:8080 启动。

5. **安装前端依赖**

```bash
cd frontend
npm install
```

6. **启动前端开发服务器**

```bash
npm run dev
```

前端页面将在 http://localhost:5173 启动。

## API 接口

### 用户模块

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 用户注册 | POST | `/api/user/register` | 新用户注册 |
| 用户登录 | POST | `/api/user/login` | 账号密码登录 |
| 用户退出 | POST | `/api/user/logout` | 退出登录 |
| 获取在线用户 | GET | `/api/user/online` | 获取所有在线用户列表 |
| 获取用户信息 | GET | `/api/user/info` | 获取当前用户信息 |

### 消息模块

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 获取群聊历史 | GET | `/api/message/group` | 查询群聊历史消息 |
| 获取私聊历史 | GET | `/api/message/private/{userId}` | 查询与指定用户的私聊历史 |

## WebSocket 通信

### 连接地址

```
ws://localhost:8080/ws/chat?userId={userId}
```

### 消息协议格式

```json
{
  "type": "string",        // 消息类型：login/logout/group/private/online_list
  "fromUserId": "number",  // 发送者ID
  "fromUsername": "string",// 发送者用户名
  "fromNickname": "string",// 发送者昵称
  "toUserId": "number",    // 接收者ID（群聊为null）
  "content": "string",     // 消息内容
  "sendTime": "string",    // 发送时间(ISO格式)
  "messageId": "number"    // 消息ID(服务器生成)
}
```

### 消息类型说明

| 类型 | 说明 |
|------|------|
| `login` | 用户登录 |
| `logout` | 用户退出 |
| `group` | 群聊消息 |
| `private` | 私聊消息 |
| `online_list` | 在线列表更新 |

## 预置账号

```
用户名: admin
密码: admin
```

## 部署

### 后端打包

```bash
cd backend
mvn clean package
java -jar target/chat-1.0.0.jar
```

### 前端打包

```bash
cd frontend
npm run build
```

将 `dist` 目录部署到静态资源服务器即可。

## License

MIT License
