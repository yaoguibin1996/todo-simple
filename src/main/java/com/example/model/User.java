package com.example.model;

import lombok.Data;

import java.util.Date;

/**
 * 用户实体类
 * 用于表示系统中的用户信息
 * @author ygb
 */
@Data
public class User {
    /**
     * 用户唯一标识符
     */
    private Long id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 用户密码的哈希值
     */
    private String passwordHash;

    /**
     * 用户所属部门ID
     */
    private Integer departmentId;

    /**
     * 用户邮箱地址
     */
    private String email;

    /**
     * 用户创建时间
     */
    private Date createdAt;
}

