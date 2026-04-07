package com.zhn.zhnblog.service.Impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhn.zhnblog.common.Constant.ResultCode;
import com.zhn.zhnblog.common.Result.Result;
import com.zhn.zhnblog.common.annotation.RequireLogin;
import com.zhn.zhnblog.common.exception.BusinessException;
import com.zhn.zhnblog.common.utils.JWTUtils;
import com.zhn.zhnblog.common.utils.PasswordUtils;
import com.zhn.zhnblog.common.utils.UserContext;
import com.zhn.zhnblog.config.UploadProperties;
import com.zhn.zhnblog.dto.PasswordDTO;
import com.zhn.zhnblog.dto.UserProfileDTO;
import com.zhn.zhnblog.dto.UserRoleUpdateDTO;
import com.zhn.zhnblog.entity.User;
import com.zhn.zhnblog.mapper.UserMapper;
import com.zhn.zhnblog.service.ArticleService;
import com.zhn.zhnblog.service.AuthService;
import com.zhn.zhnblog.service.UserService;
import com.zhn.zhnblog.vo.ArticleVO;
import com.zhn.zhnblog.vo.UserProfileVO;
import com.zhn.zhnblog.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor  // 自动生成包含 final 字段的构造器
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private final UploadProperties uploadProperties;

    @Override
    public Result getCurrentProfile(User user) {
        UserProfileVO userProfileVO = new UserProfileVO();
        BeanUtils.copyProperties(user, userProfileVO);
        return Result.success(userProfileVO);
    }


    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result updateProfile(UserProfileDTO dto) {
        // 1. 获取当前登录用户 ID（由 AOP 切面保证非空）
        Long userId = UserContext.getCurrentUserId();

        // 2. 使用 LambdaUpdateWrapper 选择性更新非空字段
        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(User::getId, userId)
                .set(dto.getUsername() != null, User::getUsername, dto.getUsername())
                .set(dto.getEmail() != null, User::getEmail, dto.getEmail())
                .set(dto.getPhone() != null, User::getPhone, dto.getPhone())
                .set(dto.getBio() != null, User::getBio, dto.getBio())
                .set(User::getUpdatedAt, LocalDateTime.now());

        // 3. 执行更新并检查影响行数
        boolean updated = this.update(updateWrapper);
        if (!updated) {
            // 如果影响行数为 0，抛出业务异常（或返回失败结果）
            throw new BusinessException("更新失败，用户可能不存在或数据未变化");
        }

        // 4. 返回更新后的用户信息（可选）
        User user = this.getById(userId);
        UserProfileVO vo = new UserProfileVO();
        BeanUtils.copyProperties(user, vo);
        vo.setUpdatedAt(user.getUpdatedAt());
        vo.setCreatedAt(user.getCreatedAt());

        return Result.success(vo);
    }

    @Override
    public Result updatePassword(Long userId, PasswordDTO passwordDTO) {
        User user = userMapper.selectById(userId);

        // 验证旧密码
        if (!PasswordUtils.matches(passwordDTO.getOldPassword(), user.getPassword())) {
            return Result.error(ResultCode.LOGIN_FAILED, "旧密码错误");
        }

        // 验证新旧密码是否相同（明文比较）
        if (passwordDTO.getNewPassword().equals(passwordDTO.getOldPassword())) {
            return Result.error(ResultCode.BAD_REQUEST, "新旧密码相同");
        }

        // 验证确认密码与新密码是否相同
        if (!passwordDTO.getConfirmPassword().equals(passwordDTO.getNewPassword())) {
            return Result.error(ResultCode.BAD_REQUEST, "确认密码与新密码不符");
        }

        // 加密新密码并更新
        user.setPassword(PasswordUtils.encryptPassword(passwordDTO.getNewPassword()));
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);

        return Result.success("更新成功");
    }



    @Override
    public Result updateAvatar( Long userId,MultipartFile file) {
        // 1. 校验文件
        if(file.isEmpty()){
            return Result.error(ResultCode.NOT_FOUND,"文件不能为空");
        }
        // 1.1 校验文件类型
        String originalFilename = file.getOriginalFilename();
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        if (!Arrays.asList(".jpg", ".jpeg", ".png", ".gif").contains(suffix.toLowerCase())) {
            return Result.error(ResultCode.NOT_FOUND,"只允许上传图片文件");
        }
        // 1.2 校验文件大小（已在配置中限制，可再次校验
        if (file.getSize() > 2 * 1024 * 1024) {
            return Result.error(ResultCode.NOT_FOUND,"图片大小不能超过2mb");
        }

        // 2. 生成新文件名（避免重复）
        String newFileName = UUID.randomUUID().toString().replace("-", "") + suffix;

        // 3. 构建存储目录
        String uploadDir = uploadProperties.getPath();
        File dir = new File(uploadDir);
        if (!dir.isAbsolute()) {
            // 如果是相对路径，基于当前工作目录（项目根目录）构建
            String workDir = System.getProperty("user.dir");
            dir = new File(workDir, uploadDir);
        }
        if (!dir.exists()) {
            dir.mkdirs();
        }


        // 4. 保存文件
        File dest = new File(dir, newFileName);
        try {
            file.transferTo(dest);
        } catch (IOException e) {
//            System.out.println("文件保存失败");
//            e.printStackTrace();  // 打印详细错误
//            System.out.println("------------");
            return Result.error(ResultCode.NOT_FOUND,"头像上传失败，请稍后重试");
        }

        // 5. 构建访问 URL
        String avatarUrl = uploadProperties.getAccessPath() + newFileName;

        // 6. 更新数据库中的 avatar 字段
        User user = getById(userId);
        if (user == null) {
            return Result.error(ResultCode.NOT_FOUND,"用户不存在");
        }
        user.setAvatar(avatarUrl);
        updateById(user);

        return Result.success("头像更新成功");
    }


    @Override
    public List<UserVO> listAllUsers() {
        List<User> users = list(); // 查所有
        return users.stream()
                .map(this::convertToVO)         //this::convertToVO：方法引用，等价于 user -> this.convertToVO(user)
                .collect(Collectors.toList());
    }

    private UserVO convertToVO(User user) {
        if (user == null) {
            return null;
        }
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setEmail(user.getEmail());
        vo.setAvatar(user.getAvatar());
        vo.setBio(user.getBio());
        vo.setRole(user.getRole().name());
        vo.setPhone(user.getPhone());
        vo.setCreatedAt(user.getCreatedAt());
        // 注意：不要设置 password、salt 等敏感字段
        // 如果有创建时间，可以格式化
//        vo.setCreateTime(user.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        return vo;
    }

    @Override
    @Transactional
    public void updateUserRole(UserRoleUpdateDTO dto) {
        Long userId = dto.getUserId();
        String newRole = dto.getRole();

        // 校验角色值
        if (!"ROLE_USER".equals(newRole) && !"ADMIN".equals(newRole)) {
            throw new BusinessException("无效的角色值，只允许 ROLE_USER 或 ADMIN");
        }

        User user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 不能修改自己的角色（防止管理员把自己降级）
        Long currentUserId = com.zhn.zhnblog.common.utils.UserContext.getCurrentUserId();
        if (currentUserId.equals(userId)) {
            throw new BusinessException("不能修改自己的角色");
        }

        user.setRole(User.Role.valueOf(newRole)); // 注意：User.Role枚举需要匹配
        updateById(user);
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        Long currentUserId = com.zhn.zhnblog.common.utils.UserContext.getCurrentUserId();
        if (currentUserId.equals(userId)) {
            throw new BusinessException("不能删除自己的账号");
        }
        // 物理删除，也可以改为软删除（需要添加status字段）
        removeById(userId);
    }

}
