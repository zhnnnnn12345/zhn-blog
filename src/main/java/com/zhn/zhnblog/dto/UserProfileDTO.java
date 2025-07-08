package com.zhn.zhnblog.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UserProfileDTO {
    private String username;
    private String email;
    private String bio;

    @Email(message = "邮箱格式不正确")
    public String getEmail() {
        return email;
    }

}
