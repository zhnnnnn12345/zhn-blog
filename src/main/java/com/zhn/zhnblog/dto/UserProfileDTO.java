package com.zhn.zhnblog.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserProfileDTO {
    private String username;
    private String email;
    private String bio;
    @Size(min = 11, max = 11, message = "手机号必须为11位")
    private String phone;

}
