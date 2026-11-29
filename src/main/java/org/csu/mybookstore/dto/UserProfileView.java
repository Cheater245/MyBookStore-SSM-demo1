package org.csu.mybookstore.dto;

import java.time.LocalDateTime;

/**
 * 个人资料页视图对象，不含密码散列。
 */
public record UserProfileView(
        Long id,
        String username,
        String displayName,
        String email,
        String phone,
        String role,
        String status,
        LocalDateTime createAt,
        String avatarText
) {
}