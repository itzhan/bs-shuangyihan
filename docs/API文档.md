# 环保志愿活动管理系统 API 文档

## 目录

- [概述](#概述)
- [基础信息](#基础信息)
- [认证说明](#认证说明)
- [响应格式](#响应格式)
- [API 端点](#api-端点)
  - [认证相关](#认证相关)
  - [用户管理](#用户管理)
  - [分类管理](#分类管理)
  - [活动管理](#活动管理)
  - [报名管理](#报名管理)
  - [签到管理](#签到管理)
  - [公告管理](#公告管理)
  - [反馈管理](#反馈管理)
  - [证书管理](#证书管理)
  - [数据统计](#数据统计)
  - [文件上传](#文件上传)
- [错误码说明](#错误码说明)

---

## 概述

本文档描述了环保志愿活动管理系统的 RESTful API 接口规范。系统提供完整的志愿活动管理功能，包括用户认证、活动管理、报名签到、反馈评价等功能。

## 基础信息

- **Base URL**: `http://localhost:8080`
- **API 前缀**: `/api`
- **Content-Type**: `application/json`
- **文件上传**: `multipart/form-data`

## 认证说明

大部分 API 接口需要 JWT 认证。认证方式如下：

1. 通过登录接口获取 `token`
2. 在后续请求的 `Authorization` 请求头中携带 token：
   ```
   Authorization: Bearer {token}
   ```

**注意**：标记为 `[Public]` 的接口无需认证即可访问。

## 响应格式

所有 API 响应统一使用以下 JSON 格式：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

- `code`: 状态码，200 表示成功，其他值表示错误
- `message`: 响应消息
- `data`: 响应数据，具体结构因接口而异

---

## API 端点

### 认证相关

#### 用户登录

**接口**: `POST /api/auth/login`

**描述**: 用户登录，获取访问令牌

**认证**: 无需认证

**请求体**:
```json
{
  "username": "string",
  "password": "string"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "userId": 1,
    "username": "admin",
    "nickname": "管理员",
    "avatar": "http://localhost:8080/uploads/avatar.jpg",
    "role": "ADMIN"
  }
}
```

**字段说明**:
- `token`: JWT 令牌，用于后续请求认证
- `userId`: 用户ID
- `username`: 用户名
- `nickname`: 昵称
- `avatar`: 头像URL
- `role`: 角色（ADMIN/ORGANIZER/VOLUNTEER）

---

#### 用户注册

**接口**: `POST /api/auth/register`

**描述**: 新用户注册

**认证**: 无需认证

**请求体**:
```json
{
  "username": "string",
  "password": "string",
  "nickname": "string",
  "phone": "string (可选)",
  "email": "string (可选)",
  "gender": "string (可选)"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "注册成功",
  "data": {
    "id": 10,
    "username": "newuser",
    "nickname": "新用户"
  }
}
```

---

### 用户管理

#### 获取用户列表

**接口**: `GET /api/users`

**描述**: 分页查询用户列表

**认证**: 需要认证（管理员）

**查询参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | integer | 是 | 页码，从1开始 |
| size | integer | 是 | 每页数量 |
| keyword | string | 否 | 搜索关键词（用户名/昵称） |
| role | string | 否 | 角色筛选（ADMIN/ORGANIZER/VOLUNTEER） |
| status | integer | 否 | 状态筛选（0=禁用，1=启用） |

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1,
        "username": "admin",
        "nickname": "管理员",
        "phone": "13800138000",
        "email": "admin@example.com",
        "gender": "MALE",
        "avatar": "http://localhost:8080/uploads/avatar.jpg",
        "role": "ADMIN",
        "status": 1,
        "createTime": "2024-01-01T10:00:00"
      }
    ],
    "total": 100,
    "size": 10,
    "current": 1,
    "pages": 10
  }
}
```

---

#### 获取用户详情

**接口**: `GET /api/users/{id}`

**描述**: 根据ID获取用户详细信息

**认证**: 需要认证（管理员）

**路径参数**:
- `id`: 用户ID

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 1,
    "username": "admin",
    "nickname": "管理员",
    "phone": "13800138000",
    "email": "admin@example.com",
    "gender": "MALE",
    "avatar": "http://localhost:8080/uploads/avatar.jpg",
    "role": "ADMIN",
    "status": 1,
    "createTime": "2024-01-01T10:00:00"
  }
}
```

---

#### 更新用户信息

**接口**: `PUT /api/users/{id}`

**描述**: 更新用户信息

**认证**: 需要认证（管理员）

**路径参数**:
- `id`: 用户ID

**请求体**:
```json
{
  "nickname": "string",
  "phone": "string",
  "email": "string",
  "gender": "string",
  "avatar": "string",
  "role": "string"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "更新成功",
  "data": null
}
```

---

#### 更新用户状态

**接口**: `PUT /api/users/{id}/status`

**描述**: 启用或禁用用户

**认证**: 需要认证（管理员）

**路径参数**:
- `id`: 用户ID

**查询参数**:
- `status`: 状态值（0=禁用，1=启用）

**响应示例**:
```json
{
  "code": 200,
  "message": "状态更新成功",
  "data": null
}
```

---

#### 获取当前用户信息

**接口**: `GET /api/users/profile`

**描述**: 获取当前登录用户的个人信息

**认证**: 需要认证

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 1,
    "username": "admin",
    "nickname": "管理员",
    "phone": "13800138000",
    "email": "admin@example.com",
    "gender": "MALE",
    "avatar": "http://localhost:8080/uploads/avatar.jpg",
    "role": "ADMIN",
    "status": 1,
    "createTime": "2024-01-01T10:00:00"
  }
}
```

---

#### 更新当前用户信息

**接口**: `PUT /api/users/profile`

**描述**: 更新当前登录用户的个人信息

**认证**: 需要认证

**请求体**:
```json
{
  "nickname": "string",
  "phone": "string",
  "email": "string",
  "gender": "string",
  "avatar": "string"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "更新成功",
  "data": null
}
```

---

#### 修改密码

**接口**: `PUT /api/users/password`

**描述**: 修改当前用户密码

**认证**: 需要认证

**请求体**:
```json
{
  "oldPassword": "string",
  "newPassword": "string"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "密码修改成功",
  "data": null
}
```

---

### 分类管理

#### 获取分类列表

**接口**: `GET /api/categories`

**描述**: 分页查询分类列表

**认证**: 需要认证（管理员/组织者）

**查询参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | integer | 是 | 页码 |
| size | integer | 是 | 每页数量 |
| keyword | string | 否 | 搜索关键词 |

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1,
        "name": "环保宣传",
        "description": "环保知识宣传活动",
        "status": 1,
        "createTime": "2024-01-01T10:00:00"
      }
    ],
    "total": 10,
    "size": 10,
    "current": 1,
    "pages": 1
  }
}
```

---

#### 获取所有公开分类

**接口**: `GET /api/categories/public/all`

**描述**: 获取所有启用的分类（公开接口）

**认证**: 无需认证 [Public]

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 1,
      "name": "环保宣传",
      "description": "环保知识宣传活动"
    },
    {
      "id": 2,
      "name": "植树造林",
      "description": "植树造林相关活动"
    }
  ]
}
```

---

#### 获取分类详情

**接口**: `GET /api/categories/{id}`

**描述**: 根据ID获取分类详情

**认证**: 需要认证

**路径参数**:
- `id`: 分类ID

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 1,
    "name": "环保宣传",
    "description": "环保知识宣传活动",
    "status": 1,
    "createTime": "2024-01-01T10:00:00"
  }
}
```

---

#### 创建分类

**接口**: `POST /api/categories`

**描述**: 创建新分类

**认证**: 需要认证（管理员/组织者）

**请求体**:
```json
{
  "name": "string",
  "description": "string"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 5,
    "name": "垃圾分类",
    "description": "垃圾分类相关活动"
  }
}
```

---

#### 更新分类

**接口**: `PUT /api/categories/{id}`

**描述**: 更新分类信息

**认证**: 需要认证（管理员/组织者）

**路径参数**:
- `id`: 分类ID

**请求体**:
```json
{
  "name": "string",
  "description": "string"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "更新成功",
  "data": null
}
```

---

#### 删除分类

**接口**: `DELETE /api/categories/{id}`

**描述**: 删除分类

**认证**: 需要认证（管理员）

**路径参数**:
- `id`: 分类ID

**响应示例**:
```json
{
  "code": 200,
  "message": "删除成功",
  "data": null
}
```

---

### 活动管理

#### 获取活动列表

**接口**: `GET /api/activities`

**描述**: 分页查询活动列表

**认证**: 需要认证

**查询参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | integer | 是 | 页码 |
| size | integer | 是 | 每页数量 |
| keyword | string | 否 | 搜索关键词 |
| categoryId | integer | 否 | 分类ID筛选 |
| status | integer | 否 | 状态筛选（0=草稿，1=招募中，2=进行中，3=已完成，4=已取消） |

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1,
        "title": "环保宣传活动",
        "description": "在社区开展环保知识宣传",
        "categoryId": 1,
        "categoryName": "环保宣传",
        "startTime": "2024-02-10T09:00:00",
        "endTime": "2024-02-10T17:00:00",
        "location": "社区广场",
        "maxParticipants": 50,
        "currentParticipants": 25,
        "status": 1,
        "coverImage": "http://localhost:8080/uploads/activity1.jpg",
        "organizerId": 2,
        "organizerName": "环保组织",
        "createTime": "2024-01-15T10:00:00"
      }
    ],
    "total": 50,
    "size": 10,
    "current": 1,
    "pages": 5
  }
}
```

---

#### 获取公开活动列表

**接口**: `GET /api/activities/public/list`

**描述**: 获取公开的活动列表（无需认证）

**认证**: 无需认证 [Public]

**查询参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | integer | 是 | 页码 |
| size | integer | 是 | 每页数量 |
| keyword | string | 否 | 搜索关键词 |
| categoryId | integer | 否 | 分类ID筛选 |

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1,
        "title": "环保宣传活动",
        "description": "在社区开展环保知识宣传",
        "categoryId": 1,
        "categoryName": "环保宣传",
        "startTime": "2024-02-10T09:00:00",
        "endTime": "2024-02-10T17:00:00",
        "location": "社区广场",
        "maxParticipants": 50,
        "currentParticipants": 25,
        "status": 1,
        "coverImage": "http://localhost:8080/uploads/activity1.jpg"
      }
    ],
    "total": 50,
    "size": 10,
    "current": 1,
    "pages": 5
  }
}
```

---

#### 获取公开活动详情

**接口**: `GET /api/activities/public/{id}`

**描述**: 获取活动详细信息（公开接口）

**认证**: 无需认证 [Public]

**路径参数**:
- `id`: 活动ID

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 1,
    "title": "环保宣传活动",
    "description": "在社区开展环保知识宣传，提高居民环保意识",
    "categoryId": 1,
    "categoryName": "环保宣传",
    "startTime": "2024-02-10T09:00:00",
    "endTime": "2024-02-10T17:00:00",
    "location": "社区广场",
    "maxParticipants": 50,
    "currentParticipants": 25,
    "status": 1,
    "coverImage": "http://localhost:8080/uploads/activity1.jpg",
    "organizerId": 2,
    "organizerName": "环保组织",
    "createTime": "2024-01-15T10:00:00"
  }
}
```

---

#### 获取活动详情

**接口**: `GET /api/activities/{id}`

**描述**: 获取活动详细信息（需要认证）

**认证**: 需要认证

**路径参数**:
- `id`: 活动ID

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 1,
    "title": "环保宣传活动",
    "description": "在社区开展环保知识宣传，提高居民环保意识",
    "categoryId": 1,
    "categoryName": "环保宣传",
    "startTime": "2024-02-10T09:00:00",
    "endTime": "2024-02-10T17:00:00",
    "location": "社区广场",
    "maxParticipants": 50,
    "currentParticipants": 25,
    "status": 1,
    "coverImage": "http://localhost:8080/uploads/activity1.jpg",
    "organizerId": 2,
    "organizerName": "环保组织",
    "createTime": "2024-01-15T10:00:00"
  }
}
```

---

#### 创建活动

**接口**: `POST /api/activities`

**描述**: 创建新活动

**认证**: 需要认证（组织者/管理员）

**请求体**:
```json
{
  "title": "string",
  "description": "string",
  "categoryId": 1,
  "startTime": "2024-02-10T09:00:00",
  "endTime": "2024-02-10T17:00:00",
  "location": "string",
  "maxParticipants": 50,
  "coverImage": "string"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 10,
    "title": "环保宣传活动",
    "status": 0
  }
}
```

---

#### 更新活动

**接口**: `PUT /api/activities/{id}`

**描述**: 更新活动信息

**认证**: 需要认证（组织者/管理员）

**路径参数**:
- `id`: 活动ID

**请求体**:
```json
{
  "title": "string",
  "description": "string",
  "categoryId": 1,
  "startTime": "2024-02-10T09:00:00",
  "endTime": "2024-02-10T17:00:00",
  "location": "string",
  "maxParticipants": 50,
  "coverImage": "string"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "更新成功",
  "data": null
}
```

---

#### 删除活动

**接口**: `DELETE /api/activities/{id}`

**描述**: 删除活动

**认证**: 需要认证（组织者/管理员）

**路径参数**:
- `id`: 活动ID

**响应示例**:
```json
{
  "code": 200,
  "message": "删除成功",
  "data": null
}
```

---

#### 更新活动状态

**接口**: `PUT /api/activities/{id}/status`

**描述**: 更新活动状态

**认证**: 需要认证（组织者/管理员）

**路径参数**:
- `id`: 活动ID

**查询参数**:
- `status`: 状态值
  - `0`: 草稿
  - `1`: 招募中
  - `2`: 进行中
  - `3`: 已完成
  - `4`: 已取消

**响应示例**:
```json
{
  "code": 200,
  "message": "状态更新成功",
  "data": null
}
```

---

### 报名管理

#### 获取报名列表

**接口**: `GET /api/registrations`

**描述**: 分页查询报名记录

**认证**: 需要认证

**查询参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | integer | 是 | 页码 |
| size | integer | 是 | 每页数量 |
| activityId | integer | 否 | 活动ID筛选 |
| userId | integer | 否 | 用户ID筛选 |
| status | integer | 否 | 状态筛选（0=待审核，1=已通过，2=已拒绝，3=已取消） |

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1,
        "activityId": 1,
        "activityTitle": "环保宣传活动",
        "userId": 3,
        "userName": "志愿者张三",
        "status": 1,
        "remark": "希望参加此次活动",
        "reviewRemark": "审核通过",
        "registerTime": "2024-01-20T10:00:00",
        "reviewTime": "2024-01-20T11:00:00"
      }
    ],
    "total": 100,
    "size": 10,
    "current": 1,
    "pages": 10
  }
}
```

---

#### 报名参加活动

**接口**: `POST /api/registrations`

**描述**: 报名参加活动

**认证**: 需要认证

**请求体**:
```json
{
  "activityId": 1,
  "remark": "string (可选)"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "报名成功",
  "data": {
    "id": 10,
    "activityId": 1,
    "status": 0,
    "registerTime": "2024-01-20T10:00:00"
  }
}
```

---

#### 审核报名

**接口**: `PUT /api/registrations/{id}/review`

**描述**: 审核报名申请（组织者/管理员）

**认证**: 需要认证（组织者/管理员）

**路径参数**:
- `id`: 报名ID

**请求体**:
```json
{
  "status": 1,
  "reviewRemark": "string (可选)"
}
```

**状态值说明**:
- `1`: 通过
- `2`: 拒绝

**响应示例**:
```json
{
  "code": 200,
  "message": "审核成功",
  "data": null
}
```

---

#### 取消报名

**接口**: `PUT /api/registrations/{id}/cancel`

**描述**: 取消报名

**认证**: 需要认证

**路径参数**:
- `id`: 报名ID

**响应示例**:
```json
{
  "code": 200,
  "message": "取消成功",
  "data": null
}
```

---

#### 获取我的报名

**接口**: `GET /api/registrations/my`

**描述**: 获取当前用户的报名记录

**认证**: 需要认证

**查询参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | integer | 是 | 页码 |
| size | integer | 是 | 每页数量 |
| status | integer | 否 | 状态筛选 |

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1,
        "activityId": 1,
        "activityTitle": "环保宣传活动",
        "status": 1,
        "remark": "希望参加此次活动",
        "registerTime": "2024-01-20T10:00:00"
      }
    ],
    "total": 5,
    "size": 10,
    "current": 1,
    "pages": 1
  }
}
```

---

### 签到管理

#### 获取签到列表

**接口**: `GET /api/checkins`

**描述**: 分页查询签到记录

**认证**: 需要认证

**查询参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | integer | 是 | 页码 |
| size | integer | 是 | 每页数量 |
| activityId | integer | 否 | 活动ID筛选 |
| userId | integer | 否 | 用户ID筛选 |

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1,
        "activityId": 1,
        "activityTitle": "环保宣传活动",
        "userId": 3,
        "userName": "志愿者张三",
        "checkinTime": "2024-02-10T09:00:00",
        "checkoutTime": "2024-02-10T17:00:00",
        "checkinLocation": "社区广场",
        "checkoutLocation": "社区广场"
      }
    ],
    "total": 50,
    "size": 10,
    "current": 1,
    "pages": 5
  }
}
```

---

#### 签到

**接口**: `POST /api/checkins/{activityId}`

**描述**: 活动签到

**认证**: 需要认证

**路径参数**:
- `activityId`: 活动ID

**响应示例**:
```json
{
  "code": 200,
  "message": "签到成功",
  "data": {
    "id": 10,
    "activityId": 1,
    "checkinTime": "2024-02-10T09:00:00",
    "checkinLocation": "社区广场"
  }
}
```

---

#### 签退

**接口**: `PUT /api/checkins/{activityId}/checkout`

**描述**: 活动签退

**认证**: 需要认证

**路径参数**:
- `activityId`: 活动ID

**响应示例**:
```json
{
  "code": 200,
  "message": "签退成功",
  "data": {
    "id": 10,
    "checkoutTime": "2024-02-10T17:00:00",
    "checkoutLocation": "社区广场"
  }
}
```

---

#### 获取我的签到记录

**接口**: `GET /api/checkins/my`

**描述**: 获取当前用户的签到记录

**认证**: 需要认证

**查询参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | integer | 是 | 页码 |
| size | integer | 是 | 每页数量 |

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1,
        "activityId": 1,
        "activityTitle": "环保宣传活动",
        "checkinTime": "2024-02-10T09:00:00",
        "checkoutTime": "2024-02-10T17:00:00"
      }
    ],
    "total": 10,
    "size": 10,
    "current": 1,
    "pages": 1
  }
}
```

---

### 公告管理

#### 获取公告列表

**接口**: `GET /api/announcements`

**描述**: 分页查询公告列表

**认证**: 需要认证

**查询参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | integer | 是 | 页码 |
| size | integer | 是 | 每页数量 |
| keyword | string | 否 | 搜索关键词 |
| type | string | 否 | 类型筛选 |

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1,
        "title": "系统维护通知",
        "content": "系统将于今晚进行维护",
        "type": "SYSTEM",
        "status": 1,
        "createTime": "2024-01-15T10:00:00"
      }
    ],
    "total": 20,
    "size": 10,
    "current": 1,
    "pages": 2
  }
}
```

---

#### 获取公开公告列表

**接口**: `GET /api/announcements/public/list`

**描述**: 获取公开的公告列表（无需认证）

**认证**: 无需认证 [Public]

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 1,
      "title": "系统维护通知",
      "content": "系统将于今晚进行维护",
      "type": "SYSTEM",
      "createTime": "2024-01-15T10:00:00"
    }
  ]
}
```

---

#### 获取公开公告详情

**接口**: `GET /api/announcements/public/{id}`

**描述**: 获取公告详细信息（公开接口）

**认证**: 无需认证 [Public]

**路径参数**:
- `id`: 公告ID

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 1,
    "title": "系统维护通知",
    "content": "系统将于今晚进行维护，预计持续2小时",
    "type": "SYSTEM",
    "createTime": "2024-01-15T10:00:00"
  }
}
```

---

#### 获取公告详情

**接口**: `GET /api/announcements/{id}`

**描述**: 获取公告详细信息（需要认证）

**认证**: 需要认证

**路径参数**:
- `id`: 公告ID

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 1,
    "title": "系统维护通知",
    "content": "系统将于今晚进行维护，预计持续2小时",
    "type": "SYSTEM",
    "status": 1,
    "createTime": "2024-01-15T10:00:00"
  }
}
```

---

#### 创建公告

**接口**: `POST /api/announcements`

**描述**: 创建新公告

**认证**: 需要认证（管理员/组织者）

**请求体**:
```json
{
  "title": "string",
  "content": "string",
  "type": "string"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 5,
    "title": "新公告",
    "type": "SYSTEM"
  }
}
```

---

#### 更新公告

**接口**: `PUT /api/announcements/{id}`

**描述**: 更新公告信息

**认证**: 需要认证（管理员/组织者）

**路径参数**:
- `id`: 公告ID

**请求体**:
```json
{
  "title": "string",
  "content": "string",
  "type": "string"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "更新成功",
  "data": null
}
```

---

#### 删除公告

**接口**: `DELETE /api/announcements/{id}`

**描述**: 删除公告

**认证**: 需要认证（管理员/组织者）

**路径参数**:
- `id`: 公告ID

**响应示例**:
```json
{
  "code": 200,
  "message": "删除成功",
  "data": null
}
```

---

### 反馈管理

#### 获取反馈列表

**接口**: `GET /api/feedbacks`

**描述**: 分页查询反馈列表

**认证**: 需要认证

**查询参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | integer | 是 | 页码 |
| size | integer | 是 | 每页数量 |
| activityId | integer | 否 | 活动ID筛选 |
| userId | integer | 否 | 用户ID筛选 |

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1,
        "activityId": 1,
        "activityTitle": "环保宣传活动",
        "userId": 3,
        "userName": "志愿者张三",
        "rating": 5,
        "content": "活动组织得很好，收获很大",
        "createTime": "2024-02-11T10:00:00"
      }
    ],
    "total": 50,
    "size": 10,
    "current": 1,
    "pages": 5
  }
}
```

---

#### 创建反馈

**接口**: `POST /api/feedbacks`

**描述**: 对活动进行评价反馈

**认证**: 需要认证

**请求体**:
```json
{
  "activityId": 1,
  "rating": 5,
  "content": "string (可选)"
}
```

**字段说明**:
- `rating`: 评分，1-5分

**响应示例**:
```json
{
  "code": 200,
  "message": "反馈提交成功",
  "data": {
    "id": 10,
    "activityId": 1,
    "rating": 5,
    "createTime": "2024-02-11T10:00:00"
  }
}
```

---

#### 获取活动反馈

**接口**: `GET /api/feedbacks/activity/{activityId}`

**描述**: 获取指定活动的所有反馈

**认证**: 需要认证

**路径参数**:
- `activityId`: 活动ID

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 1,
      "userId": 3,
      "userName": "志愿者张三",
      "rating": 5,
      "content": "活动组织得很好，收获很大",
      "createTime": "2024-02-11T10:00:00"
    },
    {
      "id": 2,
      "userId": 4,
      "userName": "志愿者李四",
      "rating": 4,
      "content": "活动很有意义",
      "createTime": "2024-02-11T11:00:00"
    }
  ]
}
```

---

#### 删除反馈

**接口**: `DELETE /api/feedbacks/{id}`

**描述**: 删除反馈

**认证**: 需要认证（管理员/反馈创建者）

**路径参数**:
- `id`: 反馈ID

**响应示例**:
```json
{
  "code": 200,
  "message": "删除成功",
  "data": null
}
```

---

### 证书管理

#### 获取证书列表

**接口**: `GET /api/certificates`

**描述**: 分页查询证书列表

**认证**: 需要认证（管理员）

**查询参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | integer | 是 | 页码 |
| size | integer | 是 | 每页数量 |
| userId | integer | 否 | 用户ID筛选 |
| keyword | string | 否 | 搜索关键词 |

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1,
        "userId": 3,
        "userName": "志愿者张三",
        "title": "环保志愿活动参与证书",
        "description": "感谢您参与环保宣传活动",
        "certificateNo": "CERT2024001",
        "issueDate": "2024-02-11",
        "createTime": "2024-02-11T10:00:00"
      }
    ],
    "total": 100,
    "size": 10,
    "current": 1,
    "pages": 10
  }
}
```

---

#### 创建证书

**接口**: `POST /api/certificates`

**描述**: 创建证书

**认证**: 需要认证（管理员）

**请求体**:
```json
{
  "userId": 3,
  "title": "string",
  "description": "string (可选)",
  "certificateNo": "string",
  "issueDate": "2024-02-11"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 10,
    "userId": 3,
    "title": "环保志愿活动参与证书",
    "certificateNo": "CERT2024001"
  }
}
```

---

#### 获取证书详情

**接口**: `GET /api/certificates/{id}`

**描述**: 获取证书详细信息

**认证**: 需要认证

**路径参数**:
- `id`: 证书ID

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 1,
    "userId": 3,
    "userName": "志愿者张三",
    "title": "环保志愿活动参与证书",
    "description": "感谢您参与环保宣传活动",
    "certificateNo": "CERT2024001",
    "issueDate": "2024-02-11",
    "createTime": "2024-02-11T10:00:00"
  }
}
```

---

#### 获取我的证书

**接口**: `GET /api/certificates/my`

**描述**: 获取当前用户的证书列表

**认证**: 需要认证

**查询参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | integer | 是 | 页码 |
| size | integer | 是 | 每页数量 |

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1,
        "title": "环保志愿活动参与证书",
        "description": "感谢您参与环保宣传活动",
        "certificateNo": "CERT2024001",
        "issueDate": "2024-02-11",
        "createTime": "2024-02-11T10:00:00"
      }
    ],
    "total": 5,
    "size": 10,
    "current": 1,
    "pages": 1
  }
}
```

---

#### 删除证书

**接口**: `DELETE /api/certificates/{id}`

**描述**: 删除证书

**认证**: 需要认证（管理员）

**路径参数**:
- `id`: 证书ID

**响应示例**:
```json
{
  "code": 200,
  "message": "删除成功",
  "data": null
}
```

---

### 数据统计

#### 获取仪表盘统计

**接口**: `GET /api/dashboard/stats`

**描述**: 获取仪表盘统计数据（需要认证）

**认证**: 需要认证

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "totalUsers": 1000,
    "totalActivities": 200,
    "totalRegistrations": 5000,
    "totalCheckins": 4500,
    "activeActivities": 15,
    "todayRegistrations": 50,
    "todayCheckins": 45
  }
}
```

---

#### 获取公开统计

**接口**: `GET /api/dashboard/public/stats`

**描述**: 获取公开的统计数据（无需认证）

**认证**: 无需认证 [Public]

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "totalUsers": 1000,
    "totalActivities": 200,
    "totalRegistrations": 5000,
    "activeActivities": 15
  }
}
```

---

### 文件上传

#### 上传文件

**接口**: `POST /api/file/upload`

**描述**: 上传文件（图片、文档等）

**认证**: 需要认证

**Content-Type**: `multipart/form-data`

**请求参数**:
- `file`: 文件（表单字段）

**响应示例**:
```json
{
  "code": 200,
  "message": "上传成功",
  "data": {
    "url": "http://localhost:8080/uploads/2024/02/11/abc123.jpg",
    "filename": "abc123.jpg",
    "size": 102400
  }
}
```

**cURL 示例**:
```bash
curl -X POST http://localhost:8080/api/file/upload \
  -H "Authorization: Bearer {token}" \
  -F "file=@/path/to/image.jpg"
```

---

## 错误码说明

| 错误码 | 说明 |
|--------|------|
| 200 | 操作成功 |
| 400 | 请求参数错误 |
| 401 | 未认证或token无效 |
| 403 | 无权限访问 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

**错误响应示例**:
```json
{
  "code": 401,
  "message": "未登录或token已过期",
  "data": null
}
```

---

## 注意事项

1. **时间格式**: 所有时间字段使用 ISO 8601 格式：`YYYY-MM-DDTHH:mm:ss`
2. **日期格式**: 日期字段使用格式：`YYYY-MM-DD`
3. **分页参数**: `page` 从 1 开始，`size` 建议设置为 10、20、50 等
4. **文件大小**: 建议单个文件不超过 10MB
5. **Token 过期**: Token 过期后需要重新登录获取新的 token
6. **角色权限**: 
   - `ADMIN`: 管理员，拥有所有权限
   - `ORGANIZER`: 组织者，可以创建和管理活动
   - `VOLUNTEER`: 志愿者，可以报名参加活动

---

## 更新日志

- **2024-02-07**: 初始版本 API 文档
