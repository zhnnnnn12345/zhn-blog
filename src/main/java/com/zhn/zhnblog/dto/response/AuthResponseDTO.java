package com.zhn.zhnblog.dto.response;

import com.zhn.zhnblog.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponseDTO {

    private Long id;
    private String username;
    private String password;
    private String email;
    private String avatar;
    private String role;
    private String bio;
    private String phone;
    private String token;
    private LocalDateTime expireTime;
}
