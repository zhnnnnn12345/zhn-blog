package com.zhn.zhnblog.service.Impl;

import com.zhn.zhnblog.common.utils.PasswordHelper;
import com.zhn.zhnblog.entity.User;
import com.zhn.zhnblog.repository.wrapper.UserRepository;
import com.zhn.zhnblog.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserServiceImpl implements UserService{

    @Autowired
    private UserRepository userRepository;

    /**
     *查询所有用户，返回用户列表。
     * @return
     */
    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    /**
     * 根据用户名查询用户，返回用户对象。
     * @param username
     * @return
     */
    @Override
    public User findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * 根据邮箱查询用户，返回用户对象。
     * @param email
     * @return
     */
    @Override
    public User findUserByEmail(String email) {
        return userRepository.findByUsername(email);
    }

    /**
     * 根据ID查询用户，返回用户对象。
     * @param id
     * @return
     */
    @Override
    public User findUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    /**
     * 保存用户，返回用户对象。
     * @param user
     * @return
     */
    @Override
    @Transactional
    public Long saveUser(User user) {
        // 将密码进行加密处理
        PasswordHelper.encryptPassword(user);
        // 保存用户
        return userRepository.save(user).getId();
    }

    /**
     * 更新用户，返回用户对象。
     * @param user
     * @return
     */
    @Override
    @Transactional
    public Long updateUser(User user) {
        // 根据用户ID查询用户
        User oldUser = userRepository.findById(user.getId()).orElse(null);
        assert oldUser != null;
        oldUser.setUsername(user.getUsername());
        return oldUser.getId();
    }

    /**
     * 删除用户，返回用户对象。
     * @param id
     * @return
     */
    @Override
    @Transactional
    public void deleteUserById(Long id) {
        userRepository.deleteById(id);
    }
}
