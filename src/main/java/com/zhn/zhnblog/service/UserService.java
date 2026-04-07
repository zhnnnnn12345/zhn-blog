package com.zhn.zhnblog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zhn.zhnblog.common.Result.Result;
import com.zhn.zhnblog.dto.PasswordDTO;
import com.zhn.zhnblog.dto.UserProfileDTO;
import com.zhn.zhnblog.dto.UserRoleUpdateDTO;
import com.zhn.zhnblog.entity.User;
import com.zhn.zhnblog.vo.UserProfileVO;
import com.zhn.zhnblog.vo.UserVO;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public interface UserService extends IService<User> {
    Result getCurrentProfile(User user);
    Result updateProfile(UserProfileDTO userProfileDTO);
    Result updatePassword(Long userId, PasswordDTO passwordDTO);
    Result updateAvatar(Long userId,MultipartFile file);

    // 获取所有用户（管理员专用）
    List<UserVO> listAllUsers();

    // 修改用户角色
    void updateUserRole(UserRoleUpdateDTO dto);

    // 删除用户（物理删除或逻辑删除）
    void deleteUser(Long userId);

}
