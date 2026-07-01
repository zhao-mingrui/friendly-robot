package org.example.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.entity.User;

/**
 * 用户 Mapper 接口
 * 用于数据库操作
 * 
 * @author MyProject
 * @date 2026-06-23
 */
@Mapper
public interface UserMapper {

    /**
     * 根据用户名查询用户信息
     * 
     * @param username 用户名
     * @return 用户实体对象，如果不存在则返回 null
     */
    User selectByUsername(@Param("username") String username);

    /**
     * 根据用户 ID 查询用户信息
     * 
     * @param id 用户 ID
     * @return 用户实体对象，如果不存在则返回 null
     */
    User selectById(@Param("id") Long id);

    /**
     * 插入新用户
     * 
     * @param user 用户实体对象
     * @return 影响行数
     */
    int insert(User user);

    /**
     * 更新用户信息
     * 
     * @param user 用户实体对象
     * @return 影响行数
     */
    int update(User user);

    /**
     * 更新用户登录失败次数
     * 
     * @param userId 用户 ID
     * @param failCount 失败次数
     * @return 影响行数
     */
    int updateLoginFailCount(@Param("userId") Long userId, @Param("failCount") Integer failCount);

    /**
     * 锁定用户
     * 
     * @param userId 用户 ID
     * @return 影响行数
     */
    int lockUser(@Param("userId") Long userId);

    /**
     * 重置用户登录失败次数
     * 
     * @param userId 用户 ID
     * @return 影响行数
     */
    int resetLoginFailCount(@Param("userId") Long userId);

    /**
     * 标记用户已完成首次登录（取消首次登录状态）
     * 
     * @param userId 用户 ID
     * @return 影响行数
     */
    int markFirstLoginCompleted(@Param("userId") Long userId);
}
