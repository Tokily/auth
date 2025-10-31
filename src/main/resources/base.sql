-- 用户表
CREATE TABLE `user` (
                        `id`          VARCHAR(255) NOT NULL     COMMENT '主键',
                        `account`     VARCHAR(255) NOT NULL     COMMENT '账号',
                        `password`    VARCHAR(255) NOT NULL     COMMENT '密码',
                        `enable`      TINYINT(1)   NOT NULL DEFAULT '1' COMMENT '是否启用: 0-禁用 1-启用',
                        `display`     TINYINT(1)   NOT NULL DEFAULT '1' COMMENT '是否显示: 0-隐藏 1-显示',
                        `remark`      VARCHAR(255) DEFAULT NULL COMMENT '备注',
                        `create_id`   VARCHAR(255) DEFAULT NULL COMMENT '创建人ID',
                        `create_time` BIGINT(20)   DEFAULT NULL COMMENT '创建时间',
                        `update_id`   VARCHAR(255) DEFAULT NULL COMMENT '更新人ID',
                        `update_time` BIGINT(20)   DEFAULT NULL COMMENT '更新时间',
                        PRIMARY KEY (`id`),
                        UNIQUE KEY `uk_account` (`account`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 菜单表
CREATE TABLE `menu` (
                        `id`           VARCHAR(255) NOT NULL     COMMENT '主键',
                        `parent_id`    VARCHAR(255) NOT NULL DEFAULT '0' COMMENT '父级菜单ID',
                        `name`         VARCHAR(255) NOT NULL     COMMENT '菜单名称',
                        `menu_type`    INT(11)      NOT NULL DEFAULT '1' COMMENT '菜单类型: 1-菜单 2-按钮',
                        `request_type` INT(11)      DEFAULT NULL COMMENT '请求类型: 1-GET 2-POST 3-PUT 4-DELETE',
                        `url`          VARCHAR(255) DEFAULT NULL COMMENT '请求地址',
                        `sort`         INT(11)      NOT NULL DEFAULT '0' COMMENT '排序',
                        `enable`       TINYINT(1)   NOT NULL DEFAULT '1' COMMENT '是否启用: 0-禁用 1-启用',
                        `display`      TINYINT(1)   NOT NULL DEFAULT '1' COMMENT '是否显示: 0-隐藏 1-显示',
                        `remark`       VARCHAR(255) DEFAULT NULL COMMENT '备注',
                        `extend`       VARCHAR(255) DEFAULT NULL COMMENT '扩展字段',
                        `create_id`    VARCHAR(255) DEFAULT NULL COMMENT '创建人ID',
                        `create_time`  BIGINT(20)   DEFAULT NULL COMMENT '创建时间',
                        `update_id`    VARCHAR(255) DEFAULT NULL COMMENT '更新人ID',
                        `update_time`  BIGINT(20)   DEFAULT NULL COMMENT '更新时间',
                        PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- 角色表
CREATE TABLE `role` (
                        `id`          VARCHAR(255) NOT NULL     COMMENT '主键',
                        `parent_id`   VARCHAR(255) NOT NULL DEFAULT '0' COMMENT '父级角色ID',
                        `name`        VARCHAR(255) NOT NULL     COMMENT '角色名称',
                        `enable`      TINYINT(1)   NOT NULL DEFAULT '1' COMMENT '是否启用: 0-禁用 1-启用',
                        `display`     TINYINT(1)   NOT NULL DEFAULT '1' COMMENT '是否显示: 0-隐藏 1-显示',
                        `role_type`   INT(11)      NOT NULL DEFAULT '1' COMMENT '角色类型: 1-系统角色 2-业务角色',
                        `remark`      VARCHAR(255) DEFAULT NULL COMMENT '备注',
                        `sort`        INT(11)      NOT NULL DEFAULT '0' COMMENT '排序',
                        `create_id`   VARCHAR(255) DEFAULT NULL COMMENT '创建人ID',
                        `create_time` BIGINT(20)   DEFAULT NULL COMMENT '创建时间',
                        `update_id`   VARCHAR(255) DEFAULT NULL COMMENT '更新人ID',
                        `update_time` BIGINT(20)   DEFAULT NULL COMMENT '更新时间',
                        PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 角色菜单关联表
CREATE TABLE `role_menu` (
                             `id`          VARCHAR(255) NOT NULL COMMENT '主键',
                             `role_id`     VARCHAR(255) NOT NULL COMMENT '角色ID',
                             `menu_id`     VARCHAR(255) NOT NULL COMMENT '菜单ID',
                             `create_id`   VARCHAR(255) DEFAULT NULL COMMENT '创建人ID',
                             `create_time` BIGINT(20)   DEFAULT NULL COMMENT '创建时间',
                             `update_id`   VARCHAR(255) DEFAULT NULL COMMENT '更新人ID',
                             `update_time` BIGINT(20)   DEFAULT NULL COMMENT '更新时间',
                             PRIMARY KEY (`id`),
                             UNIQUE KEY `uk_role_menu` (`role_id`, `menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- 用户角色关联表
CREATE TABLE `user_role` (
                             `id`          VARCHAR(255) NOT NULL COMMENT '主键',
                             `user_id`     VARCHAR(255) NOT NULL COMMENT '用户ID',
                             `role_id`     VARCHAR(255) NOT NULL COMMENT '角色ID',
                             `create_id`   VARCHAR(255) DEFAULT NULL COMMENT '创建人ID',
                             `create_time` BIGINT(20)   DEFAULT NULL COMMENT '创建时间',
                             `update_id`   VARCHAR(255) DEFAULT NULL COMMENT '更新人ID',
                             `update_time` BIGINT(20)   DEFAULT NULL COMMENT '更新时间',
                             PRIMARY KEY (`id`),
                             UNIQUE KEY `uk_user_role` (`user_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';