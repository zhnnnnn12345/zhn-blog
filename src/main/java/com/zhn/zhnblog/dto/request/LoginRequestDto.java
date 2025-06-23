package com.zhn.zhnblog.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginRequestDto {

    @NotBlank(message = "用户名/密码不能为空")
    private String credential;
    @NotBlank(message = "密码不能为空")
    private String password;

}
