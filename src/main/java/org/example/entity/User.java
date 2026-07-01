package org.example.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户实体类
 * 对应数据库表：t_user
 * 
 * @author MyProject
 * @date 2026-06-23
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户 ID（主键）
     */
    private Long id;

    /**
     * 用户名（登录账号）
     */
    private String username;

    /**
     * 密码（加密存储）
     */
    private String password;

    /**
     * 用户昵称
     */
    private String nickname;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 用户状态：0-禁用，1-正常
     */
    private Integer status;

    /**
     * 登录失败次数
     */
    private Integer loginFailCount;

    /**
     * 用户锁定标志：0-未锁定，1-锁定
     */
    private Integer locked;

    /**
     * 锁定时间
     */
    private Date lockTime;

    /**
     * 是否首次登录：0-否，1-是（首次登录需要修改密码）
     */
    private Integer isFirstLogin;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}
