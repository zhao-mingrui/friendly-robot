package org.example;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * BCrypt 密码加密测试类
 * 用于演示 BCrypt 加密的使用方式
 * 
 * @author MyProject
 * @date 2026-06-23
 */
public class BCryptTest {

    public static void main(String[] args) {
        // 创建 BCrypt 加密器
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        // 原始密码
        String rawPassword = "123456";

        // 加密密码
        String encodedPassword = encoder.encode(rawPassword);
        System.out.println("原始密码：" + rawPassword);
        System.out.println("加密后的密码：" + encodedPassword);

        // 验证密码（多次加密结果不同，但验证都能通过）
        System.out.println("\n=== 密码验证 ===");
        System.out.println("密码匹配：" + encoder.matches(rawPassword, encodedPassword));
        System.out.println("错误密码匹配：" + encoder.matches("wrong", encodedPassword));

        // 演示多次加密结果不同
        System.out.println("\n=== 多次加密演示 ===");
        for (int i = 0; i < 3; i++) {
            String encoded = encoder.encode(rawPassword);
            System.out.println("第" + (i + 1) + "次加密：" + encoded);
            System.out.println("验证结果：" + encoder.matches(rawPassword, encoded));
        }
    }
}
