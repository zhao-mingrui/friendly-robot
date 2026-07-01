package org.example.service.impl;

import org.example.dto.LoginRequest;
import org.example.dto.LoginResponse;
import org.example.dto.RegisterRequest;
import org.example.entity.User;
import org.example.mapper.UserMapper;
import org.example.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.util.Date;

/**
 * 用户 Service 实现类
 * 实现用户登录等核心业务逻辑
 * 
 * @author MyProject
 * @date 2026-06-23
 */
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    /**
     * BCrypt 密码加密器
     * Spring Security 提供的安全加密工具
     */
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 最大登录失败次数，超过此次数将锁定用户
     */
    @Value("${login.lock.max-fail-count:5}")
    private int maxFailCount;

    /**
     * 用户锁定时间（分钟），默认永久锁定直到管理员解锁
     * 如果设置为大于 0 的值，将在锁定时间后自动解锁
     */
    @Value("${login.lock.duration-minutes:0}")
    private int lockDurationMinutes;

    /**
     * 用户登录方法
     * 业务逻辑：
     * 1. 参数校验（用户名和密码非空）
     * 2. 根据用户名查询用户
     * 3. 校验用户是否存在
     * 4. 校验用户是否被锁定
     * 5. 校验用户状态是否正常
     * 6. 使用 BCrypt 校验密码是否正确
     * 7. 登录成功后重置失败次数
     * 8. 生成登录响应
     * 
     * @param loginRequest 登录请求参数
     * @return 登录成功响应
     * @throws RuntimeException 登录失败时抛出异常
     */
    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        // 1. 参数校验：用户名不能为空
        String username = loginRequest.getUsername();
        if (!StringUtils.hasText(username)) {
            throw new RuntimeException("用户名不能为空");
        }

        // 2. 参数校验：密码不能为空
        String password = loginRequest.getPassword();
        if (!StringUtils.hasText(password)) {
            throw new RuntimeException("密码不能为空");
        }

        // 3. 根据用户名查询用户信息
        User user = userMapper.selectByUsername(username);

        // 4. 校验用户是否存在
        if (user == null) {
            throw new RuntimeException("用户名不存在");
        }

        // 5. 校验用户是否被锁定
        if (user.getLocked() != null && user.getLocked() == 1) {
            throw new RuntimeException("用户已被锁定，请联系管理员");
        }

        // 6. 校验用户状态：0-禁用，1-正常
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new RuntimeException("用户已被禁用，请联系管理员");
        }

        // 7. 使用 BCrypt 校验密码是否正确
        // BCrypt 是单向加密，需要使用相同的原始密码进行匹配
        if (!passwordEncoder.matches(password, user.getPassword())) {
            // 密码错误，增加失败次数并检查是否需要锁定
            handleLoginFailure(user);
            throw new RuntimeException("密码错误");
        }

        // 8. 登录成功，重置失败次数
        handleLoginSuccess(user);

        // 9. 登录成功，构建响应数据
        LoginResponse response = new LoginResponse();
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        // 生成 token（实际项目中应使用 JWT 等安全方式生成）
        response.setToken(generateToken(user.getId(), user.getUsername()));
        // 判断是否是首次登录（需要修改密码）
        // isFirstLogin 为 1 表示首次登录，必须修改密码
        response.setMustChangePassword(user.getIsFirstLogin() != null && user.getIsFirstLogin() == 1);

        return response;
    }

    /**
     * 根据用户名查询用户
     * 
     * @param username 用户名
     * @return 用户实体
     */
    @Override
    public User getUserByUsername(String username) {
        return userMapper.selectByUsername(username);
    }

    /**
     * 用户注册方法
     * 业务逻辑：
     * 1. 参数校验
     * 2. 检查用户名是否已存在
     * 3. 对密码进行 BCrypt 加密
     * 4. 设置默认状态并保存用户
     * 
     * @param registerRequest 注册请求参数
     * @return 注册成功的用户信息
     * @throws RuntimeException 用户名已存在时抛出异常
     */
    @Override
    public User register(RegisterRequest registerRequest) {
        // 1. 检查用户名是否已存在
        User existingUser = userMapper.selectByUsername(registerRequest.getUsername());
        if (existingUser != null) {
            throw new RuntimeException("用户名已存在");
        }

        // 2. 创建新用户对象
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        // 3. 使用 BCrypt 对密码进行加密存储
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        // 设置昵称：如果提供了昵称则使用，否则默认使用用户名
        user.setNickname(registerRequest.getNickname() != null ? registerRequest.getNickname() : registerRequest.getUsername());
        // 设置邮箱地址
        user.setEmail(registerRequest.getEmail());
        // 设置手机号码
        user.setPhone(registerRequest.getPhone());
        // 设置默认状态：1-正常
        user.setStatus(1);

        // 4. 保存用户到数据库
        userMapper.insert(user);

        // 5. 清除密码后返回用户信息（安全考虑）
        user.setPassword(null);
        return user;
    }

    /**
     * 对用户密码进行 BCrypt 加密
     * 
     * @param rawPassword 原始密码
     * @return 加密后的密码
     */
    @Override
    public String encodePassword(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    /**
     * 校验密码是否正确
     * 
     * @param rawPassword 原始密码
     * @param encodedPassword 加密后的密码
     * @return true-密码正确，false-密码错误
     */
    @Override
    public boolean matchesPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    /**
     * 生成用户 Token
     * 注意：生产环境应使用 JWT 等标准方式生成安全的 Token
     * 
     * @param userId 用户 ID
     * @param username 用户名
     * @return 简单的 token 字符串
     */
    private String generateToken(Long userId, String username) {
        // 简单实现：实际项目应使用 JWT
        return "token_" + userId + "_" + System.currentTimeMillis();
    }

    /**
     * 处理登录失败逻辑
     * 增加失败次数，当失败次数超过阈值时锁定用户
     * 
     * @param user 用户实体
     */
    private void handleLoginFailure(User user) {
        Long userId = user.getId();
        // 获取当前失败次数，如果为 null 则初始化为 0
        int currentFailCount = user.getLoginFailCount() != null ? user.getLoginFailCount() : 0;
        // 失败次数加 1
        int newFailCount = currentFailCount + 1;
        
        // 更新数据库中的失败次数
        userMapper.updateLoginFailCount(userId, newFailCount);
        
        // 判断是否达到锁定阈值
        if (newFailCount >= maxFailCount) {
            // 锁定用户
            userMapper.lockUser(userId);
        }
    }

    /**
     * 处理登录成功逻辑
     * 重置登录失败次数
     * 
     * @param user 用户实体
     */
    private void handleLoginSuccess(User user) {
        Long userId = user.getId();
        // 重置登录失败次数为 0
        userMapper.resetLoginFailCount(userId);
    }

    /**
     * 修改密码
     * 业务逻辑：
     * 1. 参数校验（旧密码和新密码非空）
     * 2. 校验新密码是否符合要求（长度、复杂度）
     * 3. 根据用户 ID 查询用户
     * 4. 校验旧密码是否正确
     * 5. 更新密码并标记已修改（取消首次登录状态）
     * 
     * @param userId 用户 ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @throws RuntimeException 修改失败时抛出异常
     */
    @Override
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        // 1. 参数校验：旧密码不能为空
        if (!StringUtils.hasText(oldPassword)) {
            throw new RuntimeException("旧密码不能为空");
        }

        // 2. 参数校验：新密码不能为空
        if (!StringUtils.hasText(newPassword)) {
            throw new RuntimeException("新密码不能为空");
        }

        // 3. 校验新密码是否符合要求
        validatePasswordStrength(newPassword);

        // 4. 根据用户 ID 查询用户信息
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 5. 校验旧密码是否正确
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("旧密码错误");
        }

        // 6. 更新密码并标记已修改（取消首次登录状态）
        user.setPassword(passwordEncoder.encode(newPassword));
        // 设置 isFirstLogin 为 0，表示已经不是首次登录
        user.setIsFirstLogin(0);
        userMapper.update(user);
    }

    /**
     * 校验密码强度
     * 要求：
     * 1. 长度不小于 8 位
     * 2. 必须同时包含字母、数字、特殊字符
     * 
     * @param password 密码
     * @throws RuntimeException 密码不符合要求时抛出异常
     */
    private void validatePasswordStrength(String password) {
        // 校验长度
        if (password.length() < 8) {
            throw new RuntimeException("密码长度不能小于 8 位");
        }

        // 校验是否包含字母
        boolean hasLetter = false;
        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) {
                hasLetter = true;
                break;
            }
        }
        if (!hasLetter) {
            throw new RuntimeException("密码必须包含字母");
        }

        // 校验是否包含数字
        boolean hasDigit = false;
        for (char c : password.toCharArray()) {
            if (Character.isDigit(c)) {
                hasDigit = true;
                break;
            }
        }
        if (!hasDigit) {
            throw new RuntimeException("密码必须包含数字");
        }

        // 校验是否包含特殊字符
        boolean hasSpecialChar = false;
        String specialChars = "!@#$%^&*()_+-=[]{}|;:,.<>?";
        for (char c : password.toCharArray()) {
            if (specialChars.indexOf(c) >= 0) {
                hasSpecialChar = true;
                break;
            }
        }
        if (!hasSpecialChar) {
            throw new RuntimeException("密码必须包含特殊字符");
        }
    }
}
