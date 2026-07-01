package org.example.controller;

import org.example.dto.LoginRequest;
import org.example.dto.LoginResponse;
import org.example.dto.RegisterRequest;
import org.example.dto.Result;
import org.example.entity.User;
import org.example.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.ConstraintViolationException;
import javax.validation.ValidationException;

/**
 * 用户 Controller
 * 处理用户登录相关的 HTTP 请求
 * 
 * @author MyProject
 * @date 2026-06-23
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 用户登录接口
     * 请求方式：POST
     * 请求路径：/api/user/login
     * 请求体：JSON 格式 {"username": "用户名", "password": "密码"}
     * 
     * @param loginRequest 登录请求参数（使用@Validated 进行参数校验）
     * @return 统一响应结果，成功时包含用户信息和 token
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody @Validated LoginRequest loginRequest) {
        // 调用 Service 层进行登录业务处理
        LoginResponse response = userService.login(loginRequest);
        // 返回成功响应
        return Result.success("登录成功", response);
    }

    /**
     * 用户注册接口
     * 请求方式：POST
     * 请求路径：/api/user/register
     * 请求体：JSON 格式 {"username": "用户名", "password": "密码", "nickname": "昵称", ...}
     * 
     * @param registerRequest 注册请求参数（使用@Validated 进行参数校验）
     * @return 统一响应结果，成功时包含注册用户信息
     */
    @PostMapping("/register")
    public Result<User> register(@RequestBody @Validated RegisterRequest registerRequest) {
        // 调用 Service 层进行注册业务处理
        User user = userService.register(registerRequest);
        // 返回成功响应
        return Result.success("注册成功", user);
    }

    /**
     * 全局异常处理（可选：也可以放在单独的异常处理器类中）
     * 处理参数校验失败的异常
     * 
     * @param e 校验异常
     * @return 错误响应
     */
    @org.springframework.web.bind.annotation.ExceptionHandler(ConstraintViolationException.class)
    @org.springframework.web.bind.annotation.ResponseBody
    public Result<Void> handleValidationException(ConstraintViolationException e) {
        return Result.error(400, e.getMessage());
    }

    /**
     * 处理其他业务异常
     * 
     * @param e 运行时异常
     * @return 错误响应
     */
    @org.springframework.web.bind.annotation.ExceptionHandler(RuntimeException.class)
    @org.springframework.web.bind.annotation.ResponseBody
    public Result<Void> handleRuntimeException(RuntimeException e) {
        return Result.error(400, e.getMessage());
    }
}
