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

- `DB/MyShop.sql` 是完整建表脚本
- `DB/customer.sql`、`DB/audit_log.sql` 是给已有库用的增量脚本
- 不要在已初始化库上重跑 `MyShop.sql`，否则会删表重建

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
│   ├── AdminController.java         # 员工管理
│   ├── RoleController.java          # 角色管理
│   ├── CustomerController.java      # 客户管理（客户信息/客户形象）
│   ├── IndexController.java         # 首页与菜单
│   └── ErrorPageController.java     # 错误页面
├── service/
│   ├── IAdminService.java / IRoleService.java / ICustomerService.java
│   ├── OperateLogService.java       # 操作日志
│   └── impl/                        # 业务实现
├── repository/
│   ├── AdminMapper.java / RoleMapper.java / CustomerMapper.java
│   ├── MenuMapper.java / OperateLogMapper.java
│   └── ...
├── po/                              # 数据库实体
│   ├── AdminPO.java / RolePO.java / CustomerPO.java
│   └── OperateLogPO.java ...
├── vo/                              # 表单/页面对象
│   ├── PageResult.java / AddAdminVo.java / AddRoleVo.java
│   ├── AddCustomerVo.java / PermissionVo.java / RoleVo.java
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
├── MyShop.sql                       # 完整建表 + 初始数据 + 权限
├── customer.sql                     # 客户模块增量脚本
├── audit_log.sql                    # 操作日志增量脚本
└── ...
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
- [ ] 产品管理模块
- [ ] 订单管理模块
- [ ] 站点管理模块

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
| `DB/MyShop.sql` | 新库完整建表 + 初始数据 + 权限/菜单/角色数据 |
| `DB/customer.sql` | 给已有库增量加入客户信息模块 |
| `DB/audit_log.sql` | 给已有库增量加入操作日志表 |
| `src/test/resources/h2-schema.sql` | 测试用 H2 内存库脚本，不参与生产 |

执行顺序（新库）：

```text
MyShop.sql → customer.sql（如需客户模块测试数据）→ audit_log.sql
```

已有库只需执行增量脚本，不要重跑 `MyShop.sql`，否则会删表重建。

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
