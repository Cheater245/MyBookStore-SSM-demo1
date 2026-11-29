package org.csu.mybookstore.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体，对应 MyBookStore 数据库中的 user 表。
 * status：1=启用 0=禁用；isAdmin：1=管理员 0=普通用户。
 */
@Data
@TableName("user")
public class User {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 登录名（唯一） */
    private String username;

    /** BCrypt 散列，不保存明文密码 */
    private String password;

    /** 昵称 */
    private String displayName;

    /** 1=启用 0=禁用 */
    private Integer status;

    /** 1=管理员 0=普通用户 */
    private Integer isAdmin;

    private String phone;

    private String email;

    private LocalDateTime createAt;

    private LocalDateTime updateAt;
}