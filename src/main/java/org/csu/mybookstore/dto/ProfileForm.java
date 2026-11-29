package org.csu.mybookstore.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProfileForm {

    @Size(max = 50, message = "昵称最长 50 个字符")
    private String displayName;

    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱最长 100 个字符")
    private String email;

    @Size(max = 100, message = "手机号最长 100 个字符")
    private String phone;
}