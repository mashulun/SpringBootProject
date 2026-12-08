# MyShop - 后台管理系统

![License](https://img.shields.io/github/license/mashulun/SpringBootProject)
![CI](https://github.com/mashulun/SpringBootProject/actions/workflows/ci.yml/badge.svg)
![Issues](https://img.shields.io/github/issues/mashulun/SpringBootProject)
![Stars](https://img.shields.io/github/stars/mashulun/SpringBootProject?style=social)

基于 Spring Boot 2.1 + MyBatis + Spring Security + Thymeleaf 的后台管理系统，采用 RBAC（基于角色的访问控制）权限模型，实现了从菜单级别到操作级别的细粒度动态权限管理。

> 本文是项目的**唯一完整技术文档**，包含快速开始、Spring Security 体系、MyBatis、Druid、Log4j2、热部署、测试与排查说明。

## 目录

- [环境要求](#环境要求)
- [快速启动](#快速启动)
- [技术栈](#技术栈)
- [项目结构](#项目结构)
- [已实现功能](#已实现功能)
- [商品与订单模块规划](#商品与订单模块规划)
- [核心技术说明](#核心技术说明)
  - [1. Spring Security 体系](#1-spring-security-体系)
  - [2. MyBatis 配置](#2-mybatis-配置)
  - [3. Druid 连接池与监控页面](#3-druid-连接池与监控页面)
  - [4. Log4j2 日志](#4-log4j2-日志)
  - [5. Spring DevTools 热部署](#5-spring-devtools-热部署)
  - [6. 数据库脚本说明](#6-数据库脚本说明)
  - [7. 测试体系](#7-测试体系)
  - [8. 常见排查](#8-常见排查)
- [前端模板](#前端模板)
- [开发规范](#开发规范)
- [许可证](#许可证)

---

## 环境要求

- **JDK**: 8+
- **Maven**: 3.6+
- **MySQL**: 8.0+
- **IDE**: IntelliJ IDEA（推荐）或 Eclipse

## 快速启动

### 1. 初始化数据库

新库按顺序执行：

```bash
mysql -u root -p < DB/MyShop.sql
mysql -u root -p myshop < DB/customer.sql
mysql -u root -p myshop < DB/audit_log.sql
```

注意：

- `DB/MyShop.sql` 是完整建表脚本，包含项目全部初始数据、权限数据和业务测试数据
- `DB/customer.sql`、`DB/audit_log.sql` 是给已有库用的增量脚本
- 不要在已初始化库上重跑 `MyShop.sql`，否则会删表重建
- `DB/product.sql` 是商品与交易模块的独立增量备份；新库执行 `MyShop.sql` 后无需再执行

### 2. 配置数据库与环境变量

项目默认激活 `dev` profile，数据库配置在 `application-dev.properties`，支持环境变量覆盖：

```powershell
$env:DB_URL="jdbc:mysql://你的地址:3306/myshop?serverTimezone=Asia/Shanghai&characterEncoding=utf-8"
$env:DB_USER="root"
$env:DB_PASSWORD="你的密码"
```

Druid 监控页安全配置：

```powershell
$env:DRUID_USER="运维账号"
$env:DRUID_PASSWORD="强密码"
$env:DRUID_ALLOW="127.0.0.1,你的运维IP"
```

### 3. 启动项目

```bash
mvn spring-boot:run
```

### 4. 访问

```text
http://localhost:9527
```

默认账号：`admin`  
默认密码：`admin`

Druid 监控页：

```text
http://localhost:9527/druid/index.html
```

默认账号：`admin`  
默认密码：`MyShop@2026`

---

## 技术栈

| 技术 | 版本 / 位置 | 说明 |
|---|---|---|
| Spring Boot | `2.1.12.RELEASE` | 基础框架，父 POM 统一管理版本 |
| Spring Security | Boot 管理（5.1.x） | 认证 + 基于数据库的动态 URL 授权 |
| MyBatis | `mybatis-spring-boot-starter 2.1.3` | 持久层，XML 映射 SQL |
| MySQL Connector | `8.0.31` | MySQL 驱动 |
| Druid | `druid-spring-boot-starter 1.1.23` | 数据库连接池 + SQL/Web 监控页面 |
| Thymeleaf | Boot 管理（3.0.x） | 服务端模板，`spring.thymeleaf.cache=false` |
| Log4j2 | `2.17.1` | 日志框架，替代默认 Logback |
| JAnsi | `1.18` | Windows 控制台 ANSI 颜色支持 |
| Spring DevTools | Boot 管理 | 开发期热重启，生产自动失效 |
| Lombok | `1.18.28` | 省略 getter/setter/构造器 |
| H2 | `1.4.200`（test） | Mapper SQL 集成测试内存库 |
| Mockito / MockMvc | Boot starter-test | 服务层、控制器单元测试 |
| OGNL | `3.1.12`（test） | 独立模板渲染测试表达式支持 |

服务端口：`9527`，见 `application.properties`。

---

## 项目结构

```plaintext
src/main/java/com/study/myshop/
├── Application.java                 # 启动类
├── controller/
│   ├── AdminController.java / RoleController.java / CustomerController.java
│   ├── SpuController.java / BrandController.java / CategoryController.java
│   ├── SpuAttrKeyController.java / SpuAttrValueController.java
│   ├── OrderController.java / SpuOrderController.java / CategoryOrderController.java / BrandOrderController.java
│   ├── BannerController.java / OnlineServiceController.java / WebsiteController.java / SystemSettingController.java
│   └── IndexController.java / ErrorPageController.java
├── service/
│   ├── IAdminService.java / IRoleService.java / ICustomerService.java
│   ├── ISpuService.java / IOrderService.java / IReportService.java
│   ├── IBrandService.java / ICategoryService.java / ISpuAttrKeyService.java / ISpuAttrValueService.java
│   ├── IBannerService.java / IOnlineServiceService.java / IWebsiteService.java / ISystemSettingService.java
│   ├── OperateLogService.java       # 操作日志
│   └── impl/                        # 业务实现
├── repository/
│   ├── AdminMapper.java / RoleMapper.java / CustomerMapper.java
│   ├── SpuMapper.java / BrandMapper.java / CategoryMapper.java / OrderMapper.java / ReportMapper.java
│   ├── MenuMapper.java / OperateLogMapper.java
│   └── ...
├── po/                              # 数据库实体
│   ├── AdminPO.java / RolePO.java / CustomerPO.java
│   ├── SpuPO.java / SkuPO.java / OrderPO.java / OrderDetailPO.java / ReportPO.java
│   └── ...
├── vo/                              # 表单/页面对象
│   ├── PageResult.java / AddAdminVo.java / AddRoleVo.java
│   ├── AddCustomerVo.java / AddSpuVo.java / PermissionVo.java / RoleVo.java
│   └── ...
├── util/PageUtil.java               # 分页计算
├── exception/
│   ├── BusinessException.java       # 业务异常
│   ├── AddAdminException.java       # 历史异常兼容
│   └── ExceptionCenter.java         # 全局异常处理
└── security/
    ├── SecurityConfig.java          # 安全配置入口
    ├── PermissionInterceptor.java   # 动态权限元数据
    ├── PermissionValid.java         # 访问决策器
    └── handler/                     # 登录/退出/权限事件处理器

src/main/resources/
├── application.properties           # 主配置
├── application-dev.properties       # 开发环境 + DevTools 配置
├── application-prod.properties      # 生产环境数据库配置
├── application-manual.properties    # 手动热部署 profile
├── .restart-trigger                 # 手动热部署触发文件
├── log4j2.xml                       # 日志配置
├── mapper/                          # MyBatis XML
├── templates/
│   ├── admin/ role/ user/           # 业务页面
│   ├── index/                       # 公共头/侧边栏
│   ├── error/                       # 403/500 页面
│   └── layout.html                  # 公共布局 fragment
└── static/assets/                   # 前端静态资源

DB/
├── MyShop.sql                       # 完整建表 + 初始数据 + 权限 + 业务测试数据
├── customer.sql                     # 客户模块增量脚本
├── audit_log.sql                    # 操作日志增量脚本
└── product.sql                      # 商品与交易模块独立增量备份
```

---

## 已实现功能

- [x] 用户认证（Spring Security 表单登录 + BCrypt 密码加密）
- [x] 动态 URL 级别权限控制（基于数据库配置）
- [x] 员工管理 CRUD + 分页检索 + 角色分配
- [x] 角色管理 CRUD + 分页检索 + 权限分配
- [x] 客户管理 CRUD + 分页检索 + 客户形象
- [x] 基于角色的动态菜单系统（两级树形）
- [x] 登录/登出/权限不足事件处理
- [x] 全局异常处理 + 业务异常友好提示
- [x] Log4j2 彩色控制台日志 + 滚动文件日志
- [x] Druid SQL/Web 监控页面
- [x] DevTools 自动/手动热部署
- [x] 分层自动化测试
- [x] 产品管理：品牌管理、分类管理、属性键管理、属性值管理、产品管理（SPU + 默认 SKU）
- [x] 订单管理：订单列表、订单详情、订单状态修改
- [x] 销售报表：产品报表、分类报表、品牌报表
- [x] 站点管理：轮播管理、在线客服、站点信息
- [x] 系统管理：系统设置

---

## 商品与订单模块规划

> 本节说明商品与订单模块的业务概念、当前实现范围和后续可扩展点。

### 1. SPU / SKU 概念理解

#### 1.1 SPU：Standard Product Unit

SPU 即标准化产品单元，是商品信息聚合的最小单位。

可以把 SPU 理解成“一款产品”或“一个商品款式”。它描述的是一组可复用、容易检索的公共信息，例如：

- 商品名称
- 品牌
- 分类
- 图片
- 详情描述
- 参数属性
- 售后说明

SPU 本身通常不直接表示仓库里可发某一个具体货品，它更像商品档案。例如：

```text
Apple iPhone 15 Pro
Nike Air Force 1
海飞丝去屑洗发水 500ml
```

这些都更像 SPU。

#### 1.2 SKU：Stock Keeping Unit

SKU 即库存量单位，是库存管理和销售交易中的最小单位。

可以把 SKU 理解成“这款商品中一个具体到可以卖、可以发货、可以扣库存的规格”。例如：

```text
Apple iPhone 15 Pro 256G 钛金色 国行
Nike Air Force 1 白色 42码
海飞丝去屑洗发水 500ml 单瓶装
```

用户真正下单时，买的不是抽象的 SPU，而是某个具体的 SKU。

需要注意：用户原文中“件、条、盒、克”是**计量单位**，不是 SKU 本身。SKU 是库存对象的唯一标识，计量单位只是 SKU 的一个属性。例如：

```text
SKU：海飞丝去屑洗发水 500ml 单瓶装
计量单位：瓶
```

#### 1.3 一句话区别

> SPU 管“是什么产品”，SKU 管“具体卖哪一个规格”。<br>
> SPU 面向展示和聚合，SKU 面向价格、库存和订单。

| 对比项 | SPU | SKU |
|---|---|---|
| 中文理解 | 商品款式 / 产品档案 | 具体规格 / 库存单元 |
| 关注点 | 展示、检索、聚合 | 价格、库存、发货、订单 |
| 是否直接扣库存 | 否 | 是 |
| 是否有规格组合 | 由多个规格共同描述 | 对应一组确定规格 |
| 常见关系 | 一个 SPU | 一个 SPU 下多个 SKU |
| 示例 | iPhone 15 Pro | iPhone 15 Pro 256G 钛金色 国行 |

#### 1.4 举例理解

以“iPhone 15 Pro”为例：

```text
SPU：Apple iPhone 15 Pro
  公共信息：
  - 品牌：Apple
  - 分类：手机
  - 图片：产品展示图
  - 参数：屏幕、芯片、摄像头等
  - 详情：商品介绍

SKU 列表：
  - 256G / 钛金色 / 国行
  - 512G / 钛金色 / 国行
  - 1TB / 原色钛金属 / 国行
```

其中：

- “iPhone 15 Pro”这部分是 SPU；
- “256G / 钛金色 / 国行”这部分是 SKU；
- 不同 SKU 可以有不同的价格、库存、条码和状态；
- 下单、扣库存、发货都应该围绕 SKU 进行。

再以服装为例：

```text
SPU：某品牌纯棉 T 恤
SKU：
  - 白色 / S 码
  - 白色 / M 码
  - 黑色 / L 码
```

衣服的颜色和尺码组合不同，就会形成不同 SKU。

用课程中的手机例子再看一次：

```text
手机产品
SPU：小米Pro10
  SPU 公共属性：重量、产地、品牌
  SKU 规格属性：型号、颜色、配置

SKU 示例：小米Pro10 红色 64G
库存数量：50 台
```

这里要注意：

- “小米Pro10 红色 64G”才是 SKU；
- “50 台”是库存数量，不是 SKU 本身；
- 重量、产地、品牌通常是多个商品共有的描述，适合放在 SPU；
- 型号、颜色、配置会影响具体发货和库存，适合作为 SKU 规格；
- 字段归属不是绝对规则，需要按商品类型调整。

例如：

| 商品类型 | SPU 常见参数 | SKU 常见规格 |
|---|---|---|
| 手机 | 品牌、产地、重量、屏幕、芯片 | 型号、颜色、容量、网络版本 |
| 服装 | 品牌、材质、适用季节 | 颜色、尺码 |
| 食品 | 品牌、产地、保质期 | 净含量、包装规格、口味 |

#### 1.5 如何判断一个信息应该放在 SPU 还是 SKU

可以用下面几个问题判断：

1. 用户是在选“哪一款商品”吗？是，则通常是 SPU。
2. 用户是在选“颜色、容量、尺码、版本”吗？是，则通常是 SKU。
3. 这个值会影响仓库库存吗？是，则通常属于 SKU。
4. 这个值会影响销售价格吗？是，则通常属于 SKU。
5. 这个值主要用于商品详情页展示吗？是，则通常属于 SPU。
6. 商品没有多规格怎么办？仍然可以创建一个默认 SKU，方便后续统一订单和库存逻辑。

#### 1.6 在系统中的落地关系

推荐理解为：

```text
分类 / 品牌
    ↓
SPU 商品档案
    ↓
SKU 具体规格
    ↓
库存 / 价格 / 订单项
```

核心原则：

- SPU 保存商品公共信息；
- SKU 保存具体规格、价格、库存、条码、状态；
- 商品详情页主要展示 SPU + SKU 可选规格；
- 购物车和订单项必须关联 SKU；
- 订单项中应保存下单时的商品快照，不能因为后续商品改名或改价影响历史订单。

---

### 2. 产品管理模块

#### 2.1 模块定位

产品管理模块也可以称为商品管理模块，负责维护商城中的商品资料、规格、图片、价格和库存。

它的核心目标是：

1. 让运营人员能够完整维护商品信息；
2. 让用户能够按分类、品牌、关键词检索商品；
3. 为订单模块提供准确的 SKU、价格和库存数据；
4. 为库存预警、上下架、销售统计提供基础数据。

一句话概括：

> 产品管理模块负责“商品怎么创建、怎么展示、怎么维护库存和价格”。

#### 2.2 核心对象关系

```text
product_category 商品分类
product_brand 品牌
        ↓
product_spu 商品 SPU
        ↓
product_sku 商品 SKU
        ↓
product_sku_spec SKU 规格组合
        ↓
库存 / 价格 / 图片 / 订单项
```

推荐关系：

- 一个分类下可以有多个 SPU；
- 一个品牌下可以有多个 SPU；
- 一个 SPU 下至少有一个 SKU；
- 一个 SKU 属于一个 SPU；
- 一个 SKU 可以有多个规格值；
- 一个 SPU 可以有多张图片；
- 一个订单项只对应一个 SKU。

#### 2.3 建议功能清单

| 功能 | 说明 |
|---|---|
| 分类管理 | 维护商品分类树，支持新增、修改、排序、启用/停用 |
| 品牌管理 | 维护品牌名称、品牌图、品牌简介、启用状态 |
| SPU 管理 | 维护商品名称、分类、品牌、简介、详情、状态 |
| SKU 管理 | 维护规格组合、销售价、划线价、库存、条码、状态 |
| 规格管理 | 维护颜色、容量、尺码等规格名及规格值 |
| 图片管理 | 维护 SPU 主图、轮播图、详情图，SKU 可选规格图 |
| 商品上下架 | 控制商品是否在前台展示和购买 |
| 库存预警 | 库存低于阈值时提示运营补货 |
| 商品检索 | 按名称、分类、品牌、状态、SKU 编码查询 |
| 商品审计 | 记录商品创建、修改、上下架、价格调整等操作 |

#### 2.4 建议数据模型（概念层）

| 对象 / 表 | 作用 | 关键字段 |
|---|---|---|
| `product_category` | 商品分类 | 分类名、父级 ID、排序、状态 |
| `product_brand` | 品牌 | 品牌名、品牌图、简介、状态 |
| `product_spu` | 商品 SPU 主表 | SPU 编码、名称、分类、品牌、详情、状态 |
| `product_sku` | 商品 SKU 主表 | SKU 编码、SPU ID、价格、库存、条码、状态 |
| `product_attribute` | 规格名 | 规格名，如颜色、容量、尺码 |
| `product_attribute_value` | 规格值 | 规格值，如黑色、256G、42 码 |
| `product_sku_spec` | SKU 与规格值关系 | SKU ID、规格名 ID、规格值 ID |
| `product_spu_attribute` | SPU 参数 | SPU ID、参数名、参数值 |
| `product_image` | 商品图片 | SPU ID 或 SKU ID、图片地址、排序、类型 |

> 以上是概念设计，不等同于最终建表脚本。真正实现时可以根据业务复杂度决定是否拆表、是否使用 JSON 存规格、是否需要单独库存服务。

##### 2.4.1 按商品类型调整字段

商品数据库不能只套一套固定字段。不同品类的差异很大：

```text
手机：关注品牌、型号、颜色、容量、网络版本
服装：关注品牌、材质、颜色、尺码
食品：关注品牌、产地、保质期、净含量、包装规格
```

设计原则：

1. 所有商品都有的公共字段，放在 `product_spu`，例如名称、品牌、分类、状态；
2. 会影响价格、库存、发货的字段，放在 `product_sku`，例如颜色、容量、尺码；
3. 不同品类差异较大的参数，用规格名、规格值、SPU 参数表承载，避免频繁改主表结构；
4. 高频筛选字段可以单独冗余到主表并建立索引，例如品牌、分类、上下架状态；
5. 不要为了“通用”把所有属性都塞进一张表，否则查询复杂度和维护成本都会上升。

##### 2.4.2 注意笛卡尔积

课程中提到的“笛卡尔集”，在数据库里通常称为**笛卡尔积**。

当多张表关联查询时，如果没有写正确的关联条件，或者一对多、多对多关系没有分层处理，查询结果行数会相乘。

例如：

```text
A 表：a、b、c
B 表：x、y、z

没有关联条件时：3 × 3 = 9 行

ax、ay、az
bx、by、bz
cx、cy、cz
```

在商品模块中，笛卡尔积常见于：

```text
一个 SPU 有多张图片
一个 SPU 有多个 SKU
一个 SKU 又有多个规格值
```

如果直接把 SPU、SKU、规格值、图片四张表平铺关联，且没有限定关系，结果会快速膨胀。例如：

```text
1 个 SPU × 3 个 SKU × 3 个规格值 × 5 张图片 = 45 行
```

这会导致：

- 商品列表数量统计错误；
- 分页结果重复；
- 前端展示重复商品；
- MyBatis 返回结果集变大；
- 慢 SQL 和内存压力增加。

避免方式：

1. 多表查询必须写清楚 `JOIN ... ON` 关联条件；
2. SPU、SKU、规格、图片通过外键关系逐层关联；
3. 多对多关系必须通过中间表约束，不能直接交叉查询；
4. 商品列表先分页查 SPU 主表，再按需要批量补 SKU、图片等子数据；
5. 不要把 SKU 规格表和图片表无条件平铺在同一个结果集中；
6. 使用 MyBatis `collection` 映射一对多结果时，要确认父对象是否被重复创建；
7. 统计商品数量时，先确认基础查询没有因关联造成行数膨胀，不要盲目依赖 `DISTINCT`。

一句话总结：

> 笛卡尔积不是业务上真的有这么多商品，而是 SQL 关联条件不充分导致结果被乘出来了。

#### 2.5 关键规则

1. SPU 不直接售卖，订单必须选择 SKU；
2. SKU 编码需要唯一，便于库存、订单和售后追踪；
3. 价格和库存放在 SKU 上，不要放在 SPU 上；
4. 商品详情、公共参数放在 SPU 上；
5. 商品下架后，前台不可购买，但后台仍可查看历史数据；
6. 已生成订单不受商品后续改名、改价、下架影响；
7. SKU 删除要谨慎，已经产生订单的 SKU 建议只允许停用，不建议物理删除；
8. 规格组合要避免重复，例如同一 SPU 下不允许出现两个完全相同的 SKU 规格组合。

---

### 3. 订单管理模块

#### 3.1 模块定位

订单管理模块负责把用户选购的 SKU 转化成正式交易记录，并跟踪支付、发货、收货、完成和售后全过程。

一句话概括：

> 订单管理模块负责“买什么、买多少、多少钱、什么时候发货、当前处于什么状态”。

#### 3.2 订单状态流转

常规订单状态：

```text
待支付
  ↓
待发货
  ↓
待收货
  ↓
已完成
```

辅助状态：

```text
待支付 → 已取消
待发货 → 退款中 → 已退款
待收货 → 售后中
已完成 → 售后中
```

状态说明：

| 状态 | 含义 |
|---|---|
| 待支付 | 订单已创建，等待用户付款 |
| 待发货 | 用户已支付，商家尚未发货 |
| 待收货 | 商家已发货，用户尚未确认收货 |
| 已完成 | 用户确认收货，订单交易完成 |
| 已取消 | 用户主动取消或超时未支付 |
| 退款中 / 已退款 | 订单进入退款或售后流程 |
| 售后中 | 已完成订单发生退换货、维修等售后 |

#### 3.3 建议功能清单

| 功能 | 说明 |
|---|---|
| 订单列表 | 按订单号、用户、状态、时间范围查询 |
| 订单详情 | 查看商品、地址、金额、支付、物流、操作记录 |
| 创建订单 | 根据购物车或立即购买生成订单 |
| 支付管理 | 记录支付方式、支付流水、支付状态 |
| 发货管理 | 录入物流公司、运单号、发货时间 |
| 确认收货 | 用户确认后订单变为已完成 |
| 取消订单 | 未支付订单可取消并释放库存 |
| 售后管理 | 处理退款、退货、换货申请 |
| 订单统计 | 销售额、订单量、支付转化率、退款额 |
| 订单审计 | 记录订单状态变更和后台操作记录 |

#### 3.4 建议数据模型（概念层）

| 对象 / 表 | 作用 | 关键字段 |
|---|---|---|
| `order_info` | 订单主表 | 订单号、用户 ID、订单状态、总金额、支付金额、创建时间 |
| `order_item` | 订单明细 | 订单 ID、SKU ID、SKU 快照、数量、成交价、小计 |
| `order_address` | 收货地址快照 | 收货人、手机号、省市区、详细地址 |
| `order_payment` | 支付记录 | 订单号、支付方式、支付流水号、支付金额、支付状态 |
| `order_shipment` | 发货记录 | 物流公司、运单号、发货时间、收货时间 |
| `order_refund` | 退款 / 售后记录 | 售后类型、退款金额、原因、状态、处理时间 |
| `order_operation_log` | 订单操作日志 | 操作人、动作、前后状态、备注、操作时间 |

#### 3.5 关键业务规则

1. 创建订单时必须校验 SKU 状态、库存和价格；
2. 订单项中必须保存 SKU 快照，包括名称、规格、图片、单价；
3. 订单金额以订单创建时的 SKU 价格为准；
4. 收货地址必须做快照，后续用户修改地址不能影响历史订单；
5. 防止超卖：库存扣减必须放在事务中，并使用行锁或版本号控制；
6. 防止重复下单：创建订单接口需要幂等控制；
7. 防止重复支付回调：支付流水号需要唯一约束，回调处理必须幂等；
8. 待支付订单超时后应自动取消并释放库存；
9. 订单状态变更要有日志，方便追踪是谁在什么时候改了状态；
10. 已完成的订单不允许直接修改商品明细，只能通过售后流程处理。

#### 3.6 与现有权限体系的接入

项目使用基于数据库的动态 URL 权限控制。产品、订单、报表、站点和系统模块已经按以下方式接入：

1. 在 `menu` 中加入截图对应的菜单节点；
2. 在 `operate` 中注册新增、修改、删除、查询、报表等 URL；
3. 在 `permission` 中创建功能权限；
4. 在 `permission_operate` 中绑定权限与 URL；
5. 在 `role_permission` 中把权限分配给角色；
6. 新接口如果没有注册权限，会被系统默认拒绝访问。

这一点与现有客户管理模块的做法一致。

---

### 4. 当前实现范围与后续扩展

当前已实现：

1. 基础资料：品牌管理、分类管理、属性键管理、属性值管理；
2. 商品主体：SPU 管理，并在新增产品时自动创建默认 SKU；
3. 订单管理：订单分页检索、订单明细查看、订单状态修改；
4. 销售报表：产品报表、分类报表、品牌报表；
5. 站点管理：轮播管理、在线客服、站点信息；
6. 系统管理：系统设置。

后续可扩展：

- 完整多 SKU 规格组合维护；
- 商品图片和详情富文本管理；
- 支付、发货、售后、退款流程；
- 购物车和前台下单流程；
- 自动化任务和库存预警；
- 更完整的订单统计维度。

推荐原则：

- 先保证商品和库存模型正确，再做订单；
- 先保证订单主流程和状态流转正确，再做复杂售后；
- 每一步都同步接入菜单、URL 权限和角色授权；
- 所有会影响资金和库存的操作都必须考虑事务、幂等和日志。

---

## 核心技术说明

### 1. Spring Security 体系

#### 1.1 入口配置：`SecurityConfig`

文件：`src/main/java/com/study/myshop/security/SecurityConfig.java`

它继承 `WebSecurityConfigurerAdapter`，并开启方法级安全：

```java
@EnableGlobalMethodSecurity(prePostEnabled = true)
```

核心职责：

1. 配置 `UserDetailsService` 和 `BCryptPasswordEncoder`
2. 配置表单登录参数
3. 配置登录成功/失败、退出、权限拒绝处理器
4. 把自定义权限元数据源、访问决策器注入 `FilterSecurityInterceptor`
5. 放行静态资源、登录页、错误页、Druid 监控页

#### 1.2 认证流程（你是谁）

```text
用户提交 /admin/doLogin
    ↓ UsernamePasswordAuthenticationFilter 拦截
AdminDetailServiceImpl.loadUserByUsername(username)
    ↓ 调用 AdminMapper.getAdminByAdminName
AdminPO（实现 UserDetails）
    ↓ BCryptPasswordEncoder 比对密码
认证成功 → LoginSuccessHandler → 重定向 /
认证失败 → LoginErrorHandler → 回登录页并提示原因
```

关键类：

| 类 | 作用 |
|---|---|
| `AdminDetailServiceImpl` | 实现 `UserDetailsService`，按用户名查员工 |
| `AdminPO` | 实现 `UserDetails`，提供密码、账号状态、角色集合 |
| `RolePO` | 实现 `GrantedAuthority`，`getAuthority()` 返回 `roleName` |
| `BCryptPasswordEncoder` | 密码加密与比对 |
| `LoginSuccessHandler` | 记录登录日志，清理失败提示，跳首页 |
| `LoginErrorHandler` | 区分账号不存在/停用/密码错误，回显提示 |
| `LogOutSuccessHandler` | 记录退出日志，跳登录页 |

注意：**项目里角色名就是权限标识**。修改角色名称会同时改变所有持有该角色用户的权限标识。

首页 `IndexController` 在登录成功后根据用户名查询菜单和昵称，写入 `session.menuVo` 和 `session.adminInfo`，供侧边栏渲染。

#### 1.3 授权流程（你能访问什么）

数据库关系：

```text
admin（员工）
  └─ admin_role（员工-角色）
       └─ role（角色）
            └─ role_permission（角色-权限）
                 └─ permission（权限节点）
                      ├─ permission_menu → menu（菜单）
                      └─ permission_operate → operate（URL 操作）
```

请求流程：

```text
HTTP 请求
  ↓ FilterSecurityInterceptor
PermissionInterceptor（SecurityMetadataSource）
  ├─ 取 request.getRequestURI()，去掉 contextPath，不带 query string
  ├─ 白名单 URL → ROLE_LOGIN
  ├─ 查数据库该 URL 允许的角色
  │    └─ operate → permission_operate → permission → role_permission → role
  └─ 查不到 → ROLE_DENY
  ↓
PermissionValid（AccessDecisionManager）
  ├─ ROLE_LOGIN：非匿名即放行
  ├─ 用户角色与允许角色有交集 → 放行
  └─ 否则抛 AccessDeniedException
  ↓
PermissionErrorHandler → /error/403
```

关键类：

| 类 | 作用 |
|---|---|
| `PermissionInterceptor` | 根据 URL 从数据库查允许角色，生成 `ConfigAttribute` |
| `PermissionValid` | 拿用户角色和 URL 允许角色做匹配决策 |
| `PermissionErrorHandler` | 权限不足跳 `/error/403` 并记日志 |

#### 1.4 白名单与默认拒绝

`PermissionInterceptor` 中明确列出公共 URL：

```text
/、/index、/admin/doLogin、/admin/logout、/error
```

这些 URL 返回 `ROLE_LOGIN`，即“登录即可访问”。

其他 URL 如果没在数据库注册权限，返回 `ROLE_DENY`。该角色不会匹配任何用户，因此**新接口忘记注册权限会被默认拒绝**，而不是对登录用户意外开放。

> 历史问题：分页链接带 `?page=2` 时曾被误判为未注册 URL。现已改为只使用 `request.getRequestURI()` 做匹配，不包含查询字符串。

#### 1.5 新增业务模块如何注册权限

以客户管理（`/user/*`）为例，需要往以下表写入数据：

1. `operate`：注册 URL 和名称
2. `permission`：创建功能权限节点
3. `permission_operate`：绑定功能节点与 URL
4. `role_permission`：把权限分配给角色

项目已经提供：

- 新库：直接执行 `DB/MyShop.sql`
- 旧库：执行增量脚本 `DB/customer.sql`

#### 1.6 异常处理的衔接

| 异常来源 | 处理入口 |
|---|---|
| Security 过滤器内的 AccessDenied | `PermissionErrorHandler` → `/error/403` |
| Controller 方法上的权限注解异常 | `ExceptionCenter.handleAccessDeniedException` → `error/403` |
| 业务规则拒绝 | `BusinessException` → flash 提示并回跳 |
| 未知异常 | `ExceptionCenter.handleException` → `error/500`，堆栈写日志 |

`/error/**` 在 `WebSecurity.ignoring()` 中放行，避免“权限不足跳错误页又要求登录”的死循环。

---

### 2. MyBatis 配置

配置位置：`application.properties`

```properties
mybatis.mapper-locations=classpath:mapper/*Mapper.xml
mybatis.configuration.cache-enabled=false
mybatis.configuration.call-setters-on-nulls=true
mybatis.configuration.jdbc-type-for-null=null
mybatis.configuration.map-underscore-to-camel-case=false
```

说明：

| 配置 | 含义 |
|---|---|
| `mapper-locations` | Mapper XML 放在 `classpath:mapper/` |
| `cache-enabled=false` | 关闭二级缓存，避免权限/菜单修改后缓存不一致 |
| `call-setters-on-nulls=true` | 查询列为 null 时仍调用 setter，保证 VO 字段被显式置空 |
| `jdbc-type-for-null=null` | MyBatis 处理 null 参数时使用 `Types.NULL` |
| `map-underscore-to-camel-case=false` | 不自动转驼峰，SQL 用 `resultMap` 显式映射 |

项目约定：

- 所有查询**显式列出字段**，不用 `SELECT *`
- 员工列表 SQL 不查 `admin_pass`，避免密码 hash 进入内存
- 分页统一用 `PageResult<T>` 和 `PageUtil`，每页条数来自 `myshop.page.size`
- 模糊查询统一用 `CONCAT('%', #{keyWords}, '%')`，兼容 MySQL 与 H2
- 删除多为软删除（`admin_status=0`、`customer_status=0`）

自动化测试中，Mapper SQL 用 H2 内存库跑真实 SQL，见：

- `src/test/resources/h2-schema.sql`
- `RoleMapperIntegrationTest`
- `CustomerMapperIntegrationTest`
- `MapperXmlValidationTest`

---

### 3. Druid 连接池与监控页面

项目使用 `druid-spring-boot-starter`，因此 `spring.datasource.druid.*` 配置会被自动读取，并注册监控所需的 Servlet 和 Filter。

#### 3.1 访问监控页

```text
http://localhost:9527/druid/index.html
```

默认账号：

```text
admin
```

默认密码：

```text
MyShop@2026
```

**生产环境必须通过环境变量覆盖：**

```powershell
$env:DRUID_USER="你的账号"
$env:DRUID_PASSWORD="你的强密码"
$env:DRUID_ALLOW="127.0.0.1,运维机器IP"
```

#### 3.2 安全设计

- `/druid/**` 已加入 `SecurityConfig` 的 `WebSecurity.ignoring()`，只由 Druid 自己的登录页校验，避免双重登录
- `allow` 默认只允许本机 `127.0.0.1`
- `reset-enable=false`，防止任意访客清空监控统计
- 监控路径 `/druid/*` 已加入 `WebStatFilter.exclusions`，不会统计监控页自身的请求

#### 3.3 监控能力

| 页面 | 内容 |
|---|---|
| 首页 | Druid 版本、JDK、驱动、启动时间 |
| 数据源 | 活跃连接、空闲连接、最大连接、等待次数 |
| SQL 监控 | 执行次数、耗时、最慢 SQL、返回行数、错误次数 |
| SQL 防火墙 | `wall` 过滤器拦截的危险 SQL |
| Web 应用 | URI 请求次数、耗时、Session 统计 |

慢 SQL 阈值当前为 5000ms，配置在：

```properties
spring.datasource.druid.connection-properties=druid.stat.mergeSql=true;druid.stat.slowSqlMillis=5000
```

空闲连接回收配置：

```properties
spring.datasource.druid.keep-alive=true
spring.datasource.druid.time-between-eviction-runs-millis=60000
spring.datasource.druid.min-evictable-idle-time-millis=300000
```

Druid 回收空闲连接时会打印 `discard long time none received connection`，这是连接池正常维护，不是业务错误。`log4j2.xml` 中已将该类日志级别设为 `OFF`，避免刷屏：

```xml
<Logger name="com.alibaba.druid.pool.DruidAbstractDataSource" level="OFF"/>
```

---

### 4. Log4j2 日志

#### 4.1 依赖处理

`pom.xml` 中：

- 所有 Spring Boot starter 均排除 `spring-boot-starter-logging`
- 引入 `spring-boot-starter-log4j2`
- 引入 `log4j-web`
- 引入 JAnsi 支持 Windows 控制台颜色
- 通过属性固定安全版本：

```xml
<log4j2.version>2.17.1</log4j2.version>
```

#### 4.2 配置文件

文件：`src/main/resources/log4j2.xml`

`application.properties` 中启用：

```properties
logging.config=classpath:log4j2.xml
```

Appender：

| Appender | 输出 | 说明 |
|---|---|---|
| `Console` | 控制台 | 按日志级别着色 |
| `RollingFile` | `logs/myshop.log` | 业务滚动日志，按天 + 10MB 滚动，最多 10 个归档 |
| `ErrorFile` | `logs/error.log` | 只记录 ERROR，独立文件便于排查 |

控制台颜色映射：

- `ERROR`：红色
- `WARN`：黄色
- `INFO`：绿色
- `DEBUG`：青色
- `TRACE`：白色

**文件日志保持纯文本**，不会写入 ANSI 颜色码。

如需关闭颜色，启动参数加：

```powershell
-Dlog4j2.disable.ansi=true
```

如果使用 IDEA 且控制台看不到颜色，打开运行配置的 **Emulate terminal in output console**。

---

### 5. Spring DevTools 热部署

#### 5.1 开关设计

`application.properties`：

```properties
spring.devtools.restart.enabled=false
```

`application-dev.properties` 覆盖为：

```properties
spring.devtools.restart.enabled=true
```

这样生产的 `prod` profile 不会被 DevTools 干扰，开发的 `dev` profile 才开启。

#### 5.2 开发环境的优化配置

`application-dev.properties` 中：

```properties
spring.devtools.restart.enabled=true
spring.devtools.restart.additional-paths=src/main/resources
spring.devtools.restart.exclude=static/**,public/**,templates/**,META-INF/**
spring.devtools.restart.poll-interval=1s
spring.devtools.restart.quiet-period=500ms
spring.devtools.livereload.enabled=true
```

含义：

- `additional-paths`：监听 `src/main/resources`，解决 XML/配置改了不生效
- `exclude`：模板和静态资源不触发完整重启；配合 `spring.thymeleaf.cache=false`，刷新浏览器即可
- `poll-interval` / `quiet-period`：缩短检测延迟，改完代码更快重启
- `livereload`：配合浏览器 LiveReload 插件自动刷新

`pom.xml` 中 `spring-boot-maven-plugin` 保留：

```xml
<fork>true</fork>
```

这样 `mvn spring-boot:run` 时 DevTools 才能生效。同时已移除废弃的 `springloaded`。

#### 5.3 `application-manual.properties` 是否能合并到 `application.properties`

**技术上可以，但不推荐。**

原因：

1. `application.properties` 是全局配置，所有 profile 都会加载；
2. 手动触发文件 `.restart-trigger` 是开发期需求，不应污染 `prod`；
3. Spring Boot 的 `.properties` 没有“按条件自动切换”的语法，合并后只能靠启动参数覆盖，反而更难维护。

推荐做法：保持独立 profile，启动时同时激活：

```powershell
--spring.profiles.active=dev,manual
```

`application-manual.properties` 会覆盖 `application-dev.properties` 中的 DevTools 配置，加入：

```properties
spring.devtools.restart.trigger-file=.restart-trigger
```

如果你坚持合并到 `application.properties`，可以把上面这一行直接写进去，并删除 `application-manual.properties`。但这样所有环境都会带上触发文件配置，只是 `prod` 因 `restart.enabled=false` 不会实际触发，语义不清晰，不建议。

#### 5.4 `.restart-trigger` 使用步骤

文件位置：

```text
src/main/resources/.restart-trigger
```

它是隐藏文件，IDE 里如看不到，请开启“显示隐藏文件”。

使用步骤：

1. 以手动模式启动项目：

   ```powershell
   --spring.profiles.active=dev,manual
   ```

   或在 IDEA 的 Spring Boot 运行配置中把 `spring.profiles.active` 改为 `dev,manual`。

2. 正常修改 Java 代码或 Mapper XML。此时 DevTools **不会立即重启**。

3. 打开 `src/main/resources/.restart-trigger`，随便改一个字符（例如改注释里的数字），然后保存。

4. DevTools 检测到该文件变化，触发一次重启。

5. 只改 HTML/CSS/JS 时无需触发，直接刷新浏览器即可，因为：

   ```properties
   spring.thymeleaf.cache=false
   spring.devtools.restart.exclude=static/**,public/**,templates/**,META-INF/**
   ```

注意：某些 IDE 对“打开后未修改内容直接保存”不会触发文件系统变更事件，所以建议确实改动一下文件内容。

#### 5.5 两种模式对比

| 模式 | 激活方式 | 行为 |
|---|---|---|
| 自动热部署 | 默认 `dev` | 改 Java/XML 后自动重启 |
| 手动热部署 | `dev,manual` | 改完代码后保存 `.restart-trigger` 才重启 |
| 无热部署 | `prod` | `restart.enabled=false`，不重启 |

---

### 6. 数据库脚本说明

| 文件 | 用途 |
|---|---|
| `DB/MyShop.sql` | 新库完整建表 + 初始数据 + 权限/菜单/角色数据 + 全量业务测试数据 |
| `DB/customer.sql` | 给已有库增量加入客户信息模块 |
| `DB/audit_log.sql` | 给已有库增量加入操作日志表 |
| `DB/product.sql` | 商品与交易模块独立增量备份，通常无需再执行 |
| `src/test/resources/h2-schema.sql` | 测试用 H2 内存库脚本，不参与生产 |

执行顺序（新库）：

```text
MyShop.sql → customer.sql（如需客户模块测试数据）→ audit_log.sql
```

已有库只需执行增量脚本，不要重跑 `MyShop.sql`，否则会删表重建。

`DB/MyShop.sql` 包含完整的业务测试数据：

- 项目原有系统表与权限数据保持独立，例如 `admin` 表保留 `admin_status` 字段
- 业务测试数据覆盖商品、SKU、分类、品牌、用户、购物车、订单、地址、收藏、评论、轮播、地区等表
- 商品规格组合由 `sku.sku_spuattr` 保存 JSON，库存数量由 `sku.sku_quantity` 保存
- 在线客服、站点信息、系统设置三张表及对应权限也在初始化脚本中创建并写入初始数据
- 全量数据量较大，初始化时间会明显变长
- 业务表使用 `CREATE TABLE IF NOT EXISTS` 和 `INSERT IGNORE`，重复执行该段不会覆盖已有数据
- `DB/product.sql` 是同一批业务数据的独立增量备份；新库执行 `MyShop.sql` 后不需要再执行它

---

### 7. 测试体系

| 测试类 | 覆盖内容 |
|---|---|
| `AdminServiceTest` | 员工分页、清空角色回归、CRUD |
| `RoleServiceTest` | 角色分页、权限树、权限补父、删除保护 |
| `CustomerServiceTest` | 客户分页、状态默认值、CRUD |
| `AdminControllerTest` / `RoleControllerTest` / `CustomerControllerTest` | 路由、校验、flash 提示、操作日志 |
| `ExceptionCenterTest` | 业务异常、权限异常、未知异常脱敏 |
| `PermissionInterceptorTest` | 查询参数、contextPath、默认拒绝 |
| `TemplateRenderTest` | 业务页面 + 错误页 + 登录提示渲染 |
| `RoleMapperIntegrationTest` / `CustomerMapperIntegrationTest` | 真实 SQL 在 H2 上执行 |
| `MapperXmlValidationTest` | XML 格式与 Mapper 接口方法一致性 |

运行全部核心测试：

```powershell
mvn -B "-Dtest=AdminServiceTest,RoleServiceTest,CustomerServiceTest,AdminControllerTest,RoleControllerTest,CustomerControllerTest,TemplateRenderTest,RoleMapperIntegrationTest,CustomerMapperIntegrationTest,MapperXmlValidationTest,PermissionInterceptorTest,ExceptionCenterTest" test
```

---

### 8. 常见排查

#### 1. 新增页面 403

数据库未注册 URL 权限。检查 `operate`、`permission_operate`、`role_permission`。

#### 2. 翻页/检索被拒绝

确认 `PermissionInterceptor` 使用的是 `request.getRequestURI()`，不是 `FilterInvocation.getRequestUrl()`，后者会带查询参数。

#### 3. 改了 Java 代码没生效

- 默认 `dev` 模式：等 1 秒左右自动重启
- `dev,manual` 模式：保存 `.restart-trigger`
- 改了 pom 依赖或 JVM 参数：必须完全重启

#### 4. 改了 HTML 没生效

确认 `spring.thymeleaf.cache=false`；模板在 `restart.exclude` 中，不需要重启，刷新浏览器即可。

#### 5. 控制台没有颜色

- IDEA：开启 **Emulate terminal in output console**
- 老版 Windows 控制台：确认 JAnsi 依赖存在
- 主动关闭：`-Dlog4j2.disable.ansi=true`

#### 6. 日志在哪里

- 控制台
- `logs/myshop.log`
- `logs/error.log`

日志目录可通过 `-DLOG_HOME=路径` 覆盖。

#### 7. Druid 监控页打不开

- 确认已启动成功
- 确认访问 `/druid/index.html`
- 确认本机 `allow=127.0.0.1` 或已加入运维 IP
- 确认账号密码来自 `DRUID_USER` / `DRUID_PASSWORD` 或配置默认值

---

## 前端模板

项目使用 [Dashgum](https://bootdey.com/) 免费 Bootstrap 后台管理模板，包含响应式布局、Font Awesome 图标、数据表格样式等。

公共部分已抽取到：

```text
templates/layout.html
templates/index/header.html
templates/index/sidebar.html
templates/role/permission-tree.html
```

---

## 开发规范

### 提交规范

遵循 [Conventional Commits](https://www.conventionalcommits.org/) 规范：

```text
<type>(<scope>): <description>

[optional body]
```

#### 类型

| 类型 | 说明 | 示例 |
|------|------|------|
| `feat` | 新功能 | `feat(admin): add batch delete function` |
| `fix` | 修复缺陷 | `fix(mapper): correct role permission SQL join` |
| `docs` | 文档更新 | `docs: add RBAC model explanation` |
| `style` | 代码格式调整 | `style: format controller imports` |
| `refactor` | 重构（不改变功能） | `refactor(security): extract password encoder to bean` |
| `test` | 测试相关 | `test(service): add admin service unit tests` |
| `chore` | 构建/配置变更 | `chore: update druid connection pool config` |
| `perf` | 性能优化 | `perf(mapper): add index for admin_role query` |

#### 规则

1. 标题使用祈使句、首字母小写、不加句号，长度不超过 50 字符
2. 正文用 `-` 列出变更点，每行一个独立变更
3. 对特定模块的修改添加 scope 标识，如 `feat(security): ...`

### Git 分支工作流

#### 日常开发流程

```bash
# 1. 从主干切出功能分支
git checkout main
git pull
git checkout -b feat/模块名-功能描述

# 2. 开发并提交（可多次提交）
git add <修改的文件>
git commit -m "feat(admin): add export function"

# 3. 切回主干，快进合并（不产生额外 merge commit）
git checkout main
git merge --ff-only feat/模块名-功能描述

# 4. 删除已合并的分支
git branch -d feat/模块名-功能描述
```

#### 修复缺陷

```bash
# 切出修复分支
git checkout -b fix/问题描述

# 修复并提交
git add <修改的文件>
git commit -m "fix(security): disable CSRF for API endpoints"

# 合并到主干
git checkout main
git merge --ff-only fix/问题描述

# 删除分支
git branch -d fix/问题描述
```

#### 分支命名约定

| 前缀 | 用途 | 示例 |
|------|------|------|
| `feat/` | 新功能开发 | `feat/order-management` |
| `fix/` | 缺陷修复 | `fix/login-redirect-loop` |
| `refactor/` | 代码重构 | `refactor/menu-tree-builder` |
| `docs/` | 文档变更 | `docs/update-readme` |
| `test/` | 测试相关 | `test/admin-service-coverage` |

#### 注意事项

- 合并使用 `--ff-only` 快进模式，保持 git 历史线性整洁
- 功能分支完成后再合并，避免半成品代码进入主干
- 推送前确保本地主干已更新：`git pull --ff-only`

```bash
# 推送到远程
git push origin main

# 如果分支也需要推送到远程协作
git push -u origin feat/模块名-功能描述
```

---

## 许可证

MIT License
