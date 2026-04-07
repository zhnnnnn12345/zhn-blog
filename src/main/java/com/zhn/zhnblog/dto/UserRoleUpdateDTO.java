package com.zhn.zhnblog.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;


@Data
public class UserRoleUpdateDTO {
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotNull(message = "角色不能为空")
    private String role;  // 只允许 "ROLE_USER" 或 "ADMIN"
}