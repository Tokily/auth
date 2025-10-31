# 权限管理系统

## 项目简介

这是一个基于RBAC（Role-Based Access Control）模型的企业级权限管理系统框架。它提供了完整的用户认证和授权功能，支持多租户架构，能够灵活地适应不同业务场景下的权限控制需求。

## 功能特性

### 核心功能

1. **用户管理**
    - 用户注册、登录、注销
    - 用户信息维护与更新
    - 用户状态管理（启用/禁用）
    - 用户密码加密存储与验证

2. **角色管理**
    - 角色创建、修改、删除
    - 角色继承关系（树形结构）
    - 角色状态控制
    - 角色类型分类

3. **菜单管理**
    - 菜单资源定义与维护
    - RESTful API接口权限控制
    - 菜单层级结构管理
    - 菜单可见性与可用性设置

4. **权限分配**
    - 用户-角色关联管理
    - 角色-菜单权限分配
    - 细粒度权限控制
    - 权限继承机制

5. **认证机制**
    - JWT Token认证
    - Session会话管理
    - 多终端登录支持
    - 登录安全防护

### 技术特点

- **模块化设计**：采用接口编程，易于扩展和定制
- **多租户支持**：支持集团、组织等多层级结构
- **缓存机制**：集成Redis缓存提升性能
- **AOP切面**：基于注解的权限拦截
- **灵活配置**：支持多种部署模式和配置选项

## 应用场景

### 适用领域

1. **企业内部系统**
    - OA办公自动化系统
    - CRM客户关系管理
    - ERP企业资源规划
    - HR人力资源管理

2. **互联网平台**
    - SaaS服务平台
    - 多租户管理系统
    - 内容管理系统(CMS)
    - 后台管理平台

3. **政府及事业单位**
    - 政务审批系统
    - 公共服务平台
    - 数据管理系统

## 使用方法

### 快速开始

1. **引入依赖**

```java
@EnableAuth
@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```


2. **配置文件设置**

在 [application.yaml](file://D:\tmp\auth\src\main\resources\application.yaml) 中添加必要配置：

```yaml
auth:
  general:
    use-default-redis: true
  jwt:
    secret: your-jwt-secret
    expiration: 3600000
```


3. **实现核心接口**

根据业务需求实现以下关键接口：
- `AuthUserService`: 用户服务接口
- `AuthRoleService`: 角色服务接口
- `AuthMenuService`: 菜单服务接口
- `AuthUserRoleService`: 用户角色关联服务接口
- `AuthRoleMenuService`: 角色菜单关联服务接口

### 核心组件说明

#### 1. 认证流程

```java
// 用户登录认证示例
@PostMapping("/login")
public ResponseResult login(@RequestBody UserLoginParam param) {
    // 验证用户名密码
    User user = userService.getUserByAccount(param.getAccount());
    if (!userService.verifyPassword(param.getPassword(), user.getPassword())) {
        return ResponseResult.error("用户名或密码错误");
    }
    
    // 构建用户会话
    UserSession session = userService.buildSession(user, request.getRemoteHost(), new Date());
    
    // 生成Token
    String token = JwtUtil.generateToken(session);
    
    return ResponseResult.success(new UserLoginResult(token, session));
}
```


#### 2. 权限控制

通过注解方式进行接口权限控制：

```java
@GetMapping("/admin/users")
@RequiresPermissions("user:view")
public ResponseResult getUsers() {
    // 只有拥有"user:view"权限的用户才能访问此接口
    return ResponseResult.success(userService.getAllUsers());
}
```


或者通过拦截器自动处理URL级别的权限验证。

#### 3. 数据模型

主要实体类包括：

- [User](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\User.java#L10-L62): 用户基本信息
- [Role](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Role.java#L9-L84): 角色信息，支持树形结构
- [Menu](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Menu.java#L13-L105): 菜单/接口资源信息
- [UserRole](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\UserRole.java#L9-L22): 用户与角色关联关系
- [RoleMenu](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\RoleMenu.java#L9-L26): 角色与菜单关联关系

## 扩展开发

### 自定义实现

系统采用模板方法模式，可通过继承默认实现类来自定义业务逻辑：

```java
@Service
public class CustomUserService extends AuthDefaultUserService {
    @Override
    public <T extends User, P extends UserAccount> T getUserByAccount(P account) {
        // 自定义用户查询逻辑
        return customUserMapper.selectUserByAccount(account);
    }
}
```


### 类型策略

系统支持不同类型的操作策略：

- [GeneralType](file://D:\tmp\auth\src\main\java\com\xxl\auth\service\type\GeneralType.java#L10-L25): 通用类型处理
- [RestrictType](file://D:\tmp\auth\src\main\java\com\xxl\auth\service\type\RestrictType.java#L10-L25): 限制类型处理
- [UniqueType](file://D:\tmp\auth\src\main\java\com\xxl\auth\service\type\UniqueType.java#L13-L33): 唯一类型处理

可根据具体业务需求选择合适的类型策略或自定义新的策略。

## 部署要求

- Java 8+
- Spring Boot 2.x
- MySQL 5.7+ 或其他关系型数据库
- Redis（可选，用于缓存）
- Maven 3.x

## 安全建议

1. 使用HTTPS协议保护传输安全
2. 定期更换JWT密钥
3. 实施适当的密码复杂度策略
4. 设置合理的会话超时时间
5. 对敏感操作实施二次验证

---

本系统提供了一个完整且灵活的权限管理解决方案，适用于各种规模的企业应用开发。通过简单的配置和少量的代码实现，即可快速构建出符合业务需求的权限控制系统。


-- 用户表
CREATE TABLE [user](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\result\CertResult.java#L22-L22) (
[id](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Role.java#L18-L18) varchar(255) NOT NULL COMMENT '主键',
[account](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\User.java#L21-L21) varchar(255) NOT NULL COMMENT '账号',
[password](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\User.java#L26-L26) varchar(255) NOT NULL COMMENT '密码',
[enable](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Role.java#L33-L33) tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否启用: 0-禁用 1-启用',
[display](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Role.java#L38-L38) tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否显示: 0-隐藏 1-显示',
[remark](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Role.java#L48-L48) varchar(255) DEFAULT NULL COMMENT '备注',
`create_id` varchar(255) DEFAULT NULL COMMENT '创建人ID',
`create_time` bigint(20) DEFAULT NULL COMMENT '创建时间',
`update_id` varchar(255) DEFAULT NULL COMMENT '更新人ID',
`update_time` bigint(20) DEFAULT NULL COMMENT '更新时间',
PRIMARY KEY ([id](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Role.java#L18-L18)),
UNIQUE KEY `uk_account` ([account](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\User.java#L21-L21))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 菜单表
CREATE TABLE [menu](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\detail\UserDetail.java#L26-L26) (
[id](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Role.java#L18-L18) varchar(255) NOT NULL COMMENT '主键',
`parent_id` varchar(255) NOT NULL DEFAULT '0' COMMENT '父级菜单ID',
[name](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Role.java#L28-L28) varchar(255) NOT NULL COMMENT '菜单名称',
`menu_type` int(11) NOT NULL DEFAULT '1' COMMENT '菜单类型: 1-菜单 2-按钮',
`request_type` int(11) DEFAULT NULL COMMENT '请求类型: 1-GET 2-POST 3-PUT 4-DELETE',
[url](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Menu.java#L44-L44) varchar(255) DEFAULT NULL COMMENT '请求地址',
[sort](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Role.java#L53-L53) int(11) NOT NULL DEFAULT '0' COMMENT '排序',
[enable](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Role.java#L33-L33) tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否启用: 0-禁用 1-启用',
[display](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Role.java#L38-L38) tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否显示: 0-隐藏 1-显示',
[remark](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Role.java#L48-L48) varchar(255) DEFAULT NULL COMMENT '备注',
[extend](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Menu.java#L69-L69) varchar(255) DEFAULT NULL COMMENT '扩展字段',
`create_id` varchar(255) DEFAULT NULL COMMENT '创建人ID',
`create_time` bigint(20) DEFAULT NULL COMMENT '创建时间',
`update_id` varchar(255) DEFAULT NULL COMMENT '更新人ID',
`update_time` bigint(20) DEFAULT NULL COMMENT '更新时间',
PRIMARY KEY ([id](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Role.java#L18-L18))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- 角色表
CREATE TABLE [role](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\detail\UserDetail.java#L31-L31) (
[id](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Role.java#L18-L18) varchar(255) NOT NULL COMMENT '主键',
`parent_id` varchar(255) NOT NULL DEFAULT '0' COMMENT '父级角色ID',
[name](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Role.java#L28-L28) varchar(255) NOT NULL COMMENT '角色名称',
[enable](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Role.java#L33-L33) tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否启用: 0-禁用 1-启用',
[display](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Role.java#L38-L38) tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否显示: 0-隐藏 1-显示',
`role_type` int(11) NOT NULL DEFAULT '1' COMMENT '角色类型: 1-系统角色 2-业务角色',
[remark](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Role.java#L48-L48) varchar(255) DEFAULT NULL COMMENT '备注',
[sort](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Role.java#L53-L53) int(11) NOT NULL DEFAULT '0' COMMENT '排序',
`create_id` varchar(255) DEFAULT NULL COMMENT '创建人ID',
`create_time` bigint(20) DEFAULT NULL COMMENT '创建时间',
`update_id` varchar(255) DEFAULT NULL COMMENT '更新人ID',
`update_time` bigint(20) DEFAULT NULL COMMENT '更新时间',
PRIMARY KEY ([id](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Role.java#L18-L18))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 角色菜单关联表
CREATE TABLE `role_menu` (
[id](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Role.java#L18-L18) varchar(255) NOT NULL COMMENT '主键',
`role_id` varchar(255) NOT NULL COMMENT '角色ID',
`menu_id` varchar(255) NOT NULL COMMENT '菜单ID',
`create_id` varchar(255) DEFAULT NULL COMMENT '创建人ID',
`create_time` bigint(20) DEFAULT NULL COMMENT '创建时间',
`update_id` varchar(255) DEFAULT NULL COMMENT '更新人ID',
`update_time` bigint(20) DEFAULT NULL COMMENT '更新时间',
PRIMARY KEY ([id](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Role.java#L18-L18)),
UNIQUE KEY `uk_role_menu` (`role_id`,`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- 用户角色关联表
CREATE TABLE `user_role` (
[id](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Role.java#L18-L18) varchar(255) NOT NULL COMMENT '主键',
`user_id` varchar(255) NOT NULL COMMENT '用户ID',
`role_id` varchar(255) NOT NULL COMMENT '角色ID',
`create_id` varchar(255) DEFAULT NULL COMMENT '创建人ID',
`create_time` bigint(20) DEFAULT NULL COMMENT '创建时间',
`update_id` varchar(255) DEFAULT NULL COMMENT '更新人ID',
`update_time` bigint(20) DEFAULT NULL COMMENT '更新时间',
PRIMARY KEY ([id](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Role.java#L18-L18)),
UNIQUE KEY `uk_user_role` (`user_id`,`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 用户账户表
CREATE TABLE `user_account` (
[id](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Role.java#L18-L18) varchar(255) NOT NULL COMMENT '主键',
`user_id` varchar(255) NOT NULL COMMENT '用户ID',
`account_type` int(11) NOT NULL COMMENT '账户类型',
[account](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\User.java#L21-L21) varchar(255) NOT NULL COMMENT '账户标识',
`credential` varchar(255) NOT NULL COMMENT '凭证',
[enable](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Role.java#L33-L33) tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否启用: 0-禁用 1-启用',
`create_id` varchar(255) DEFAULT NULL COMMENT '创建人ID',
`create_time` bigint(20) DEFAULT NULL COMMENT '创建时间',
`update_id` varchar(255) DEFAULT NULL COMMENT '更新人ID',
`update_time` bigint(20) DEFAULT NULL COMMENT '更新时间',
PRIMARY KEY ([id](file://D:\tmp\auth\src\main\java\com\xxl\auth\bean\base\Role.java#L18-L18)),
UNIQUE KEY `uk_user_account` (`user_id`,`account_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户账户表';
