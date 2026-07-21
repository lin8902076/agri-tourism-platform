package com.example.agritourism.service;

import com.example.agritourism.dao.UserDao;
import com.example.agritourism.entity.User;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户业务逻辑层
 */
@Service
public class UserService {

    private final UserDao userDao;

    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    /**
     * 用户注册
     * @return null表示成功，否则返回错误信息
     */
    public String register(User user) {
        if (userDao.findByUsername(user.getUsername()) != null) {
            return "用户名已存在";
        }
        user.setRole("USER");
        userDao.insert(user);
        return null;
    }

    /**
     * 用户登录
     * @return null表示失败，否则返回用户对象
     */
    public User login(String username, String password) {
        User user = userDao.findByUsername(username);
        if (user == null || !user.getPassword().equals(password)) {
            return null;
        }
        return user;
    }

    public User findById(Long id) {
        return userDao.findById(id);
    }

    public List<User> findAll() {
        return userDao.findAll();
    }

    public void updateProfile(User user) {
        userDao.update(user);
    }

    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userDao.findById(userId);
        if (user == null || !user.getPassword().equals(oldPassword)) {
            return false;
        }
        userDao.updatePassword(userId, newPassword);
        return true;
    }

    public void updateRole(Long id, String role) {
        userDao.updateRole(id, role);
    }

    public int countUsers() {
        return userDao.count();
    }
}
