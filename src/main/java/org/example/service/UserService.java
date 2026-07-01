package org.example.service;

import org.example.dto.LoginRequest;
import org.example.dto.LoginResponse;
import org.example.dto.RegisterRequest;
import org.example.entity.User;

/**
 * 用户 Service 接口
 * 定义用户相关的业务逻辑方法
 * 
 * @author MyProject
 * @date 2026-06-23
 */
public interface UserService {

    /**
     * 用户登录
     * 
     * @param loginRequest 登录请求参数（包含用户名和密码）
     * @return 登录响应（包含用户信息和 token）
     * @throws RuntimeException 登录失败时抛出异常（用户名不存在、密码错误、用户被禁用等）
     */
    LoginResponse login(LoginRequest loginRequest);

    /**
     * 根据用户名查询用户信息
     * 
     * @param username 用户名
     * @return 用户实体对象
     */
    User getUserByUsername(String username);

    /**
     * 对用户密码进行 BCrypt 加密
     * 
     * @param rawPassword 原始密码
     * @return 加密后的密码
     */
    String encodePassword(String rawPassword);

    /**
     * 校验密码是否正确
     * 
     * @param rawPassword 原始密码
     * @param encodedPassword 加密后的密码
     * @return true-密码正确，false-密码错误
     */
    boolean matchesPassword(String rawPassword, String encodedPassword);

    /**
     * 用户注册
     * 
     * @param registerRequest 注册请求参数
     * @return 注册成功的用户信息
     * @throws RuntimeException 注册失败时抛出异常（用户名已存在等）
     */
    User register(RegisterRequest registerRequest);

    /**
     * 修改密码
     * 
     * @param userId 用户 ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @throws RuntimeException 修改失败时抛出异常（旧密码错误、新密码不符合要求等）
     */
    void changePassword(Long userId, String oldPassword, String newPassword);
}
