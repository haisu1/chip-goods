# 校园二手物品交易平台

基于 Spring Boot 2.7.x + MyBatis-Plus + H2 数据库的校园二手物品交易平台，采用前后端不分离架构（Thymeleaf 模板引擎）。

## 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 2.7.18 | 核心框架 |
| MyBatis-Plus | 3.5.3.1 | ORM框架，简化数据库操作 |
| H2 Database | - | 嵌入式数据库，文件持久化模式 |
| Thymeleaf | - | 模板引擎 |
| Swagger (SpringFox) | 2.9.2 | API文档生成 |
| Lombok | - | 简化Java代码 |
| Hutool | 5.8.22 | Java工具类库 |
| MinIO | 8.5.7 | 对象存储（可选，默认使用本地文件系统） |

## 核心功能

### 用户端
- ✅ 用户实名注册/登录（学号验证）
- ✅ 闲置物品发布（支持多图上传、分类标签）
- ✅ 商品全局搜索与分类筛选
- ✅ 站内私信沟通
- ✅ 交易订单管理（待支付、已支付、已完成、已取消）
- ✅ 基于浏览历史的商品推荐
- ✅ 商品举报功能

### 管理端
- ✅ 违规商品审核
- ✅ 用户举报处理
- ✅ 平台交易数据统计看板
- ✅ 订单管理

## 项目结构

```
goods-market/
├── src/main/java/com/campus/goodsmarket/
│   ├── GoodsMarketApplication.java    # 启动类
│   ├── common/                         # 公共模块
│   │   ├── Result.java                 # 统一响应结果
│   │   ├── UserContext.java            # 用户上下文
│   │   └── GlobalExceptionHandler.java # 全局异常处理
│   ├── config/                         # 配置类
│   │   ├── SwaggerConfig.java
│   │   ├── MybatisPlusConfig.java
│   │   └── WebMvcConfig.java
│   ├── controller/                     # 控制层
│   │   ├── UserController.java
│   │   ├── GoodsController.java
│   │   ├── OrderController.java
│   │   ├── MessageController.java
│   │   ├── CategoryController.java
│   │   ├── ReportController.java
│   │   ├── FileController.java
│   │   ├── AdminController.java
│   │   └── PageController.java        # 页面跳转控制器
│   ├── dto/                            # 数据传输对象
│   │   ├── LoginDTO.java
│   │   └── RegisterDTO.java
│   ├── entity/                         # 实体类
│   │   ├── User.java
│   │   ├── Goods.java
│   │   ├── Order.java
│   │   ├── Message.java
│   │   ├── Category.java
│   │   ├── Report.java
│   │   └── BrowseHistory.java
│   ├── interceptor/                    # 拦截器
│   │   └── LoginInterceptor.java
│   ├── mapper/                         # 数据访问层
│   └── service/                        # 业务逻辑层
│       └── impl/
├── src/main/resources/
│   ├── templates/                      # Thymeleaf模板
│   │   ├── fragments/
│   │   ├── admin/
│   │   ├── index.html
│   │   ├── login.html
│   │   └── ...
│   ├── static/                         # 静态资源
│   │   └── css/style.css
│   ├── db/                             # 数据库脚本
│   │   ├── schema.sql
│   │   └── data.sql
│   └── application.yml                 # 应用配置
└── pom.xml
```

## 核心代码解析

### 1. 商品超卖与并发控制

**核心实现**：[OrderServiceImpl.java](src/main/java/com/campus/goodsmarket/service/impl/OrderServiceImpl.java)

```java
@Override
@Transactional(rollbackFor = Exception.class)
public Order createOrder(Long goodsId) {
    // 1. 校验商品状态
    Goods goods = goodsMapper.selectById(goodsId);
    if (goods.getStatus() != 1 || goods.getAuditStatus() != 1) {
        throw new RuntimeException("商品不可购买");
    }
    
    // 2. 修改商品状态（乐观锁保证原子性）
    goods.setStatus(2); // 标记为已售出
    int updateCount = goodsMapper.updateById(goods);
    if (updateCount == 0) {
        throw new RuntimeException("商品已被他人购买，请刷新后重试");
    }
    
    // 3. 创建订单
    Order order = new Order();
    order.setOrderNo(generateOrderNo());
    order.setGoodsId(goodsId);
    // ... 其他字段
    save(order);
    return order;
}
```

**关键技术点**：
- 使用 `@Transactional` 声明式事务保证操作原子性
- MyBatis-Plus 乐观锁插件（`@Version` 注解）防止重复更新
- 更新商品状态后判断影响行数，为0则表示并发冲突

### 2. 商品推荐机制

**核心实现**：[GoodsMapper.java](src/main/java/com/campus/goodsmarket/mapper/GoodsMapper.java)

```sql
SELECT DISTINCT g.* FROM goods g 
INNER JOIN browse_history bh 
    ON g.category_id = (
        SELECT category_id FROM goods 
        WHERE id = bh.goods_id 
        ORDER BY bh.create_time DESC LIMIT 1
    )
WHERE g.id NOT IN (
    SELECT goods_id FROM browse_history WHERE user_id = #{userId}
)
AND g.status = 1 AND g.audit_status = 1
ORDER BY g.view_count DESC LIMIT #{limit}
```

**推荐逻辑**：
1. 获取用户最近浏览商品的分类
2. 推荐同类目下用户未浏览过的商品
3. 按浏览量排序，优先展示热门商品

### 3. 乐观锁配置

**配置类**：[MybatisPlusConfig.java](src/main/java/com/campus/goodsmarket/config/MybatisPlusConfig.java)

```java
@Bean
public MybatisPlusInterceptor mybatisPlusInterceptor() {
    MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
    // 分页插件
    interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.H2));
    // 乐观锁插件
    interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());
    return interceptor;
}
```

**实体类使用**：[Goods.java](src/main/java/com/campus/goodsmarket/entity/Goods.java)

```java
@Version
@ApiModelProperty("乐观锁版本号")
private Integer version;
```

### 4. 文件存储

**接口定义**：[StorageService.java](src/main/java/com/campus/goodsmarket/service/StorageService.java)

**本地文件存储实现**：[LocalStorageServiceImpl.java](src/main/java/com/campus/goodsmarket/service/impl/LocalStorageServiceImpl.java)

支持两种存储方式（通过 `storage.type` 配置切换）：
- **本地文件系统**（默认）：文件存储在 `./uploads` 目录
- **MinIO对象存储**：需配置MinIO连接信息

### 5. 登录拦截器

**实现类**：[LoginInterceptor.java](src/main/java/com/campus/goodsmarket/interceptor/LoginInterceptor.java)

- 基于 Session 的用户认证
- ThreadLocal 存储当前登录用户信息
- 自动处理 API 请求与页面请求的未登录响应

## 快速开始

### 环境要求
- JDK 1.8+
- Maven 3.6+

### 启动方式

**方式一：Maven 启动**
```bash
mvn spring-boot:run
```

**方式二：打包后运行**
```bash
mvn clean package
java -jar target/goods-market-1.0.0.jar
```

### 访问地址

| 功能 | 地址 |
|------|------|
| 首页 | http://localhost:8080/ |
| 登录页 | http://localhost:8080/login |
| 注册页 | http://localhost:8080/register |
| 管理后台 | http://localhost:8080/admin |
| H2数据库控制台 | http://localhost:8080/h2-console |
| Swagger API文档 | http://localhost:8080/swagger-ui.html |

### 默认账号

| 账号 | 密码 | 角色 |
|------|------|------|
| admin | 123456 | 管理员 |
| zhangsan | 123456 | 普通用户 |
| lisi | 123456 | 普通用户 |
| wangwu | 123456 | 普通用户 |

### H2数据库连接信息

- JDBC URL: `jdbc:h2:./data/goods_market`
- 用户名: `sa`
- 密码: （空）

## API 接口列表

### 用户模块
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/user/login | 用户登录 |
| POST | /api/user/register | 用户注册 |
| POST | /api/user/logout | 用户登出 |
| GET | /api/user/current | 获取当前用户 |

### 商品模块
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/goods/list | 商品列表（支持搜索、分类筛选） |
| GET | /api/goods/{id} | 商品详情 |
| POST | /api/goods/publish | 发布商品 |
| GET | /api/goods/recommend | 推荐商品 |

### 订单模块
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/order/create | 创建订单 |
| POST | /api/order/pay/{id} | 支付订单 |
| POST | /api/order/complete/{id} | 确认收货 |
| POST | /api/order/cancel/{id} | 取消订单 |
| GET | /api/order/buyer | 我买到的 |
| GET | /api/order/seller | 我卖出的 |

### 消息模块
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/message/send | 发送消息 |
| GET | /api/message/conversation/{userId} | 获取会话消息 |
| GET | /api/message/contacts | 获取联系人列表 |
| GET | /api/message/unread-count | 未读消息数 |

### 管理模块
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/admin/stats | 统计数据 |
| GET | /api/admin/goods/list | 商品列表 |
| POST | /api/admin/goods/audit/{id} | 审核商品 |
| GET | /api/admin/reports | 举报列表 |
| POST | /api/admin/report/handle/{id} | 处理举报 |
| GET | /api/admin/orders | 订单列表 |

## 数据字典

### 商品状态 (goods.status)
| 值 | 说明 |
|----|------|
| 0 | 下架 |
| 1 | 上架（在售） |
| 2 | 已售出 |

### 审核状态 (goods.audit_status)
| 值 | 说明 |
|----|------|
| 0 | 待审核 |
| 1 | 审核通过 |
| 2 | 审核不通过 |

### 订单状态 (order.status)
| 值 | 说明 |
|----|------|
| 0 | 待支付 |
| 1 | 已支付 |
| 2 | 已完成 |
| 3 | 已取消 |

### 举报状态 (report.status)
| 值 | 说明 |
|----|------|
| 0 | 待处理 |
| 1 | 已处理 |
| 2 | 已驳回 |

## 扩展建议

1. **接入MinIO对象存储**：修改 `application.yml` 中 `storage.type=minio` 并配置MinIO连接信息
2. **添加Spring Security**：实现更完善的权限控制
3. **引入Redis**：缓存热点商品数据，提升访问速度
4. **接入WebSocket**：实现实时消息推送
5. **添加Elasticsearch**：提升商品搜索性能
