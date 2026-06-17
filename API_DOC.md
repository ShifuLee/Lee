# API 接口文档

## 基础信息

- 基础URL: `http://localhost:8080/api`
- 数据格式: JSON
- 字符编码: UTF-8

## 用户模块

### 1. 用户注册

**请求**
- 方法: `POST`
- 路径: `/user/register`

**请求体**
```json
{
  "username": "string",  // 必填，用户名，3-20个字符
  "password": "string",  // 必填，密码，6-20个字符
  "nickname": "string"   // 必填，昵称，2-20个字符
}
```

**成功响应** (200)
```json
{
  "code": 200,
  "message": "注册成功",
  "data": {
    "id": 2,
    "username": "user",
    "nickname": "用户",
    "avatar": null,
    "onlineStatus": 0
  }
}
```

**失败响应** (400)
```json
{
  "code": 400,
  "message": "用户名已存在",
  "data": null
}
```

### 2. 用户登录

**请求**
- 方法: `POST`
- 路径: `/user/login`

**请求体**
```json
{
  "username": "string",  // 必填
  "password": "string"   // 必填
}
```

**成功响应** (200)
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "username": "admin",
    "nickname": "管理员",
    "avatar": null,
    "onlineStatus": 1
  }
}
```

**失败响应** (401)
```json
{
  "code": 401,
  "message": "用户名或密码错误",
  "data": null
}
```

### 3. 用户退出

**请求**
- 方法: `POST`
- 路径: `/user/logout?userId={userId}`

**成功响应** (200)
```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

### 4. 获取在线用户列表

**请求**
- 方法: `GET`
- 路径: `/user/online`

**成功响应** (200)
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "username": "admin",
      "nickname": "管理员",
      "avatar": null,
      "onlineStatus": 1
    }
  ]
}
```

### 5. 获取用户信息

**请求**
- 方法: `GET`
- 路径: `/user/info?userId={userId}`

**成功响应** (200)
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "username": "admin",
    "nickname": "管理员",
    "avatar": null,
    "onlineStatus": 1
  }
}
```

**失败响应** (404)
```json
{
  "code": 404,
  "message": "用户不存在",
  "data": null
}
```

## 消息模块

### 1. 获取群聊历史消息

**请求**
- 方法: `GET`
- 路径: `/message/group`

**成功响应** (200)
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "fromUserId": 1,
      "fromUsername": "admin",
      "fromNickname": "管理员",
      "toUserId": null,
      "content": "大家好!",
      "messageType": 1,
      "sendTime": "2024-01-01T10:00:00"
    }
  ]
}
```

### 2. 获取私聊历史消息

**请求**
- 方法: `GET`
- 路径: `/message/private/{userId}?targetUserId={targetUserId}`

**成功响应** (200)
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 2,
      "fromUserId": 1,
      "fromUsername": "admin",
      "fromNickname": "管理员",
      "toUserId": 2,
      "content": "你好!",
      "messageType": 2,
      "sendTime": "2024-01-01T10:05:00"
    }
  ]
}
```

---

# WebSocket 通信文档

## 连接地址

```
ws://localhost:8080/ws/chat?userId={userId}
```

## 消息格式

### 客户端发送消息

#### 1. 登录消息（连接后自动发送）
```json
{
  "type": "login",
  "userId": 1
}
```

#### 2. 群聊消息
```json
{
  "type": "group",
  "userId": 1,
  "content": "Hello World"
}
```

#### 3. 私聊消息
```json
{
  "type": "private",
  "userId": 1,
  "toUserId": 2,
  "content": "私聊内容"
}
```

#### 4. 退出消息
```json
{
  "type": "logout",
  "userId": 1
}
```

### 服务端推送消息

#### 1. 群聊消息
```json
{
  "type": "group",
  "fromUserId": 1,
  "fromUsername": "admin",
  "fromNickname": "管理员",
  "content": "Hello World",
  "sendTime": "2024-01-01T10:00:00"
}
```

#### 2. 私聊消息
```json
{
  "type": "private",
  "fromUserId": 1,
  "fromUsername": "admin",
  "fromNickname": "管理员",
  "toUserId": 2,
  "content": "私聊内容",
  "sendTime": "2024-01-01T10:05:00"
}
```

#### 3. 在线用户列表更新
```json
{
  "type": "online_list",
  "content": "[{\"id\":1,\"username\":\"admin\",\"nickname\":\"管理员\",\"onlineStatus\":1}]"
}
```

## 错误处理

- 连接断开时自动重连（指数退避策略）
- 消息发送失败时缓存，重连后重发

## 数据模型

### User（用户）

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | Integer | 用户ID |
| username | String | 用户名 |
| nickname | String | 昵称 |
| avatar | String | 头像URL |
| onlineStatus | Integer | 在线状态(0离线,1在线) |

### Message（消息）

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | Integer | 消息ID |
| fromUserId | Integer | 发送者ID |
| toUserId | Integer | 接收者ID(群聊为null) |
| content | String | 消息内容 |
| messageType | Integer | 消息类型(1群聊,2私聊) |
| sendTime | DateTime | 发送时间 |
