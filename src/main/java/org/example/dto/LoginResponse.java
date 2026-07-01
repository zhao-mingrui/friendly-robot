package org.example.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.io.Serializable;

/**
 * 用户登录响应 DTO
 * 
 * @author MyProject
 * @date 2026-06-23
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户 ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 用户昵称
     */
    private String nickname;

    /**
     * 用户 token（用于后续请求的身份验证）
     */
    private String token;

    /**
     * 是否必须修改密码（首次登录时需要修改）
     */
    private Boolean mustChangePassword;
}
