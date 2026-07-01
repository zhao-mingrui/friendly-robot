package org.example.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 用户登录请求 DTO
 * 
 * @author MyProject
 * @date 2026-06-23
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户名（不能为空）
     */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /**
     * 密码（不能为空）
     */
    @NotBlank(message = "密码不能为空")
    private String password;
}
