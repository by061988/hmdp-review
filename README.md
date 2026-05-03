# 🍜 街巷点评 (Hmdp-Review)

> 基于 Spring Boot + Redis 的本地生活服务平台 —— 类似大众点评/黑马点评

---

## 📋 项目概述

**街巷点评** 是一个完整的本地生活服务后端项目，覆盖了 Java 后端开发中最核心的技术点。项目以"商户点评 + 秒杀优惠券"为核心业务，深度使用 Redis 解决高并发场景下的性能与一致性问题。

### 🎯 适合人群
- 准备 Java 实习/校招的在校生
- 想通过项目巩固 Spring Boot + Redis 的开发者
- 需要写简历项目的同学

---

## 🏗️ 技术栈

| 分类 | 技术 | 说明 |
|------|------|------|
| **核心框架** | Spring Boot 2.7.x | 快速构建、自动配置 |
| **ORM** | MyBatis-Plus 3.5.x | 通用 CRUD、分页插件 |
| **数据库** | MySQL 8.0 | 业务数据持久化 |
| **缓存** | Redis + Lettuce | 缓存、分布式锁、秒杀 |
| **工具库** | Hutool 5.x | 工具方法集合 |
| **认证** | JWT (java-jwt) | 无状态 Token 认证 |
| **构建** | Maven | 依赖管理 |
| **JDK** | Java 11 | LTS 版本 |

---

## 📐 系统架构

```
┌─────────────────────────────────────────────┐
│                  前端 (Nginx)                │
│         HTML/Vue + Axios 静态资源            │
└──────────────────┬──────────────────────────┘
                   │  HTTP
                   ▼
┌─────────────────────────────────────────────┐
│              Spring Boot 应用                │
│                                             │
│  ┌─────────┐  ┌──────────┐  ┌──────────┐   │
│  │Controller│→ │ Service  │→ │  Mapper  │   │
│  └────┬────┘  └────┬─────┘  └────┬─────┘   │
│       │            │             │          │
│  ┌────▼────────────▼────┐  ┌────▼─────┐   │
│  │    Redis 缓存层       │  │  MySQL   │   │
│  │  缓存 / 秒杀 / Token  │  │  业务库   │   │
│  └───────────────────────┘  └──────────┘   │
└─────────────────────────────────────────────┘
```

---

## 🚀 核心功能模块

### 1. 短信验证码登录
- 发送短信验证码 → 存入 Redis（2 分钟过期）
- 校验码登录 → 生成 JWT Token → 用户信息存入 Redis Hash
- 双层拦截器架构：`RefreshTokenInterceptor`（刷新 Token）+ `LoginInterceptor`（登录校验）

### 2. 商户查询 + Redis 缓存
- **缓存穿透防护**：缓存空值（`""`）防穿透，TTL 2 分钟
- **缓存更新策略**：先操作数据库，再删除缓存（Cache Aside Pattern）
- **缓存雪崩防护**：随机 TTL 偏移

### 3. 秒杀优惠券
- **Redis 预扣库存**：`DECR` 原子操作扣减库存
- **一人一单**：`SET` 记录已抢购用户
- **超卖防护**：原子性保证 + Set 去重

### 4. 探店笔记 & 点赞
- 发布探店笔记
- 点赞/取消点赞（Redis Sorted Set 记录点赞时间）
- 点赞排行榜（Top5）

### 5. 关注功能
- 关注/取关（Redis Set 记录关注关系）
- 判断是否已关注

---

## 📁 项目结构

```
hmdp-review/
├── pom.xml                          # Maven 依赖
├── sql/
│   └── schema.sql                   # 建表 SQL + 初始数据
├── src/main/
│   ├── java/com/hmdp/
│   │   ├── HmdpApplication.java     # 启动类
│   │   ├── config/
│   │   │   ├── MvcConfig.java       # MVC 拦截器配置
│   │   │   └── RedisConfig.java     # Redis 序列化配置
│   │   ├── controller/              # REST 接口
│   │   │   ├── UserController.java
│   │   │   ├── ShopController.java
│   │   │   ├── ShopTypeController.java
│   │   │   ├── BlogController.java
│   │   │   ├── VoucherController.java
│   │   │   └── FollowController.java
│   │   ├── dto/                     # 数据传输对象
│   │   │   ├── Result.java          # 统一返回格式
│   │   │   ├── LoginFormDTO.java
│   │   │   ├── UserDTO.java
│   │   │   └── ScrollResult.java
│   │   ├── entity/                  # 数据库实体
│   │   │   ├── User.java
│   │   │   ├── Shop.java
│   │   │   ├── ShopType.java
│   │   │   ├── Blog.java
│   │   │   ├── Voucher.java
│   │   │   ├── VoucherStock.java
│   │   │   ├── VoucherOrder.java
│   │   │   └── Follow.java
│   │   ├── interceptor/             # 拦截器
│   │   │   ├── LoginInterceptor.java
│   │   │   └── RefreshTokenInterceptor.java
│   │   ├── mapper/                  # MyBatis Mapper
│   │   │   ├── UserMapper.java
│   │   │   ├── ShopMapper.java
│   │   │   ├── ShopTypeMapper.java
│   │   │   ├── BlogMapper.java
│   │   │   ├── VoucherMapper.java
│   │   │   ├── VoucherStockMapper.java
│   │   │   ├── VoucherOrderMapper.java
│   │   │   └── FollowMapper.java
│   │   ├── service/                 # 业务接口
│   │   │   ├── IUserService.java
│   │   │   ├── IShopService.java
│   │   │   ├── IShopTypeService.java
│   │   │   ├── IBlogService.java
│   │   │   ├── IVoucherService.java
│   │   │   └── IFollowService.java
│   │   ├── service/impl/            # 业务实现
│   │   │   ├── UserServiceImpl.java
│   │   │   ├── ShopServiceImpl.java
│   │   │   ├── ShopTypeServiceImpl.java
│   │   │   ├── BlogServiceImpl.java
│   │   │   ├── VoucherServiceImpl.java
│   │   │   └── FollowServiceImpl.java
│   │   └── utils/                   # 工具类
│   │       ├── RedisConstants.java
│   │       ├── UserHolder.java
│   │       └── JwtUtils.java
│   └── resources/
│       └── application.yml
└── README.md
```

---

## 🛠️ 快速开始

### 环境要求
- JDK 11+
- Maven 3.6+
- MySQL 8.0+
- Redis 6.0+

### 1. 初始化数据库
```bash
mysql -u root -p < sql/schema.sql
```

### 2. 修改配置
编辑 `src/main/resources/application.yml`：
```yaml
spring:
  datasource:
    url: jdbc:mysql://你的MySQL地址:3306/hmdp
    username: 你的用户名
    password: 你的密码
  redis:
    host: 你的Redis地址
    port: 6379
```

### 3. 启动项目
```bash
mvn clean package -DskipTests
java -jar target/hmdp-1.0.0.jar
```

### 4. 接口测试
```bash
# 发送验证码
curl -X POST http://localhost:8081/user/code?phone=13800138000

# 登录
curl -X POST http://localhost:8081/user/login \
  -H "Content-Type: application/json" \
  -d '{"phone":"13800138000","code":"123456"}'

# 查询商户（带缓存）
curl http://localhost:8081/shop/1

# 秒杀优惠券（需先登录获取 Token）
curl -X POST http://localhost:8081/voucher/seckill/1 \
  -H "Authorization: Bearer 你的Token"
```

---

## 🔑 关键技术点详解

### Redis 在本项目中的应用

| 场景 | Redis 数据结构 | Key 格式 | 说明 |
|------|---------------|----------|------|
| 验证码 | String | `login:code:{phone}` | 2 分钟 TTL |
| 用户 Token | Hash | `login:token:{token}` | 30 分钟 TTL，含用户信息 |
| 商户缓存 | String | `cache:shop:{id}` | JSON 序列化，30 分钟 |
| 秒杀库存 | String | `seckill:stock:{id}` | 预减库存，原子 DECR |
| 已购用户 | Set | `seckill:order:{id}` | 一人一单校验 |
| 点赞记录 | ZSet | `blog:liked:{id}` | score=时间戳，支持排行 |
| 关注关系 | Set | `follow:user:{id}` | 关注用户 ID 集合 |

### 双层拦截器设计

```
请求 → RefreshTokenInterceptor（拦截 /**）
         │ 有 Token → 解析 → 存 ThreadLocal → 刷新 TTL
         │ 无 Token → 放行
         ▼
      LoginInterceptor（拦截需登录路径）
         │ ThreadLocal 有用户 → 放行
         │ 无用户 → 401
```

### 秒杀流程

```
1. 查优惠券 → 校验时间
2. Redis DECR 预扣库存（原子操作，防超卖）
3. SADD 记录用户（一人一单）
4. 异步/同步写入订单表
```

---

## 📊 API 接口文档

### 用户模块
| 方法 | 路径 | 说明 | 登录 |
|------|------|------|------|
| POST | `/user/code` | 发送验证码 | ❌ |
| POST | `/user/login` | 短信登录 | ❌ |
| POST | `/user/login/password` | 密码登录 | ❌ |
| GET | `/user/me` | 获取当前用户 | ✅ |
| GET | `/user/{id}` | 查询用户 | ❌ |

### 商户模块
| 方法 | 路径 | 说明 | 登录 |
|------|------|------|------|
| GET | `/shop/{id}` | 查询商户（带缓存） | ❌ |
| PUT | `/shop` | 更新商户 | ✅ |

### 笔记模块
| 方法 | 路径 | 说明 | 登录 |
|------|------|------|------|
| POST | `/blog` | 发布笔记 | ✅ |
| PUT | `/blog/like/{id}` | 点赞/取消 | ✅ |
| GET | `/blog/likes/{id}` | 点赞排行 | ❌ |
| GET | `/blog/of/me` | 滚动分页 | ✅ |

### 优惠券模块
| 方法 | 路径 | 说明 | 登录 |
|------|------|------|------|
| GET | `/voucher/list/{shopId}` | 查询优惠券 | ❌ |
| POST | `/voucher/seckill` | 新增秒杀券 | ✅ |
| POST | `/voucher/seckill/{id}` | 秒杀抢购 | ✅ |

### 关注模块
| 方法 | 路径 | 说明 | 登录 |
|------|------|------|------|
| PUT | `/follow/{id}/{isFollow}` | 关注/取关 | ✅ |
| GET | `/follow/or/not/{id}` | 是否关注 | ✅ |

---

## 🎓 简历怎么写

> **项目名称**：街巷点评 - 本地生活服务平台
>
> **技术栈**：Spring Boot、MyBatis-Plus、MySQL、Redis、JWT
>
> **项目描述**：
> - 实现了商户查询、探店笔记、秒杀优惠券、关注等功能模块
> - 使用 Redis 缓存热点商户数据，QPS 提升约 10 倍
> - 设计双层拦截器实现 JWT 无状态认证 + Token 自动刷新
> - 基于 Redis 原子操作（DECR + SET）实现秒杀抢购，解决超卖问题
> - 使用 ZSet 实现点赞排行榜，Set 实现关注关系存储
> - 采用缓存空值 + Cache Aside 策略解决缓存穿透与一致性问题

---

## 📄 License

MIT License. 仅供学习使用。
