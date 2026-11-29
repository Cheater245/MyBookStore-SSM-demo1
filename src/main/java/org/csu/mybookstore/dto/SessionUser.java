package org.csu.mybookstore.dto;

import java.io.Serializable;

/**
 * 登录会话中保存的用户快照，不含密码散列。
 */
public record SessionUser(Long id, String username, String displayName, boolean admin) implements Serializable {

    /** Session 中保存登录用户的 key */
    public static final String SESSION_KEY = "loginUser";
}