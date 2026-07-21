package com.example.agritourism.dao;

import com.example.agritourism.entity.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 用户数据访问层
 */
@Repository
public class UserDao {

    private final JdbcTemplate jdbc;

    public UserDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // 行映射器（兼容新旧表结构）
    private final RowMapper<User> rowMapper = (rs, rowNum) -> {
        User u = new User();
        u.setId(rs.getLong("id"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setRealName(rs.getString("real_name"));
        u.setPhone(rs.getString("phone"));
        try { u.setEmail(rs.getString("email")); } catch (Exception ignored) {}
        u.setRole(rs.getString("role"));
        u.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
        return u;
    };

    /** 根据用户名查找用户（登录用） */
    public User findByUsername(String username) {
        String sql = "SELECT * FROM user WHERE username = ?";
        List<User> list = jdbc.query(sql, rowMapper, username);
        return list.isEmpty() ? null : list.get(0);
    }

    /** 根据ID查找用户 */
    public User findById(Long id) {
        String sql = "SELECT * FROM user WHERE id = ?";
        List<User> list = jdbc.query(sql, rowMapper, id);
        return list.isEmpty() ? null : list.get(0);
    }

    /** 查询所有用户 */
    public List<User> findAll() {
        return jdbc.query("SELECT * FROM user ORDER BY create_time DESC", rowMapper);
    }

    /** 注册新用户（兼容新旧表） */
    public int insert(User user) {
        try {
            String sql = "INSERT INTO user (username, password, real_name, phone, email, role) VALUES (?, ?, ?, ?, ?, ?)";
            return jdbc.update(sql, user.getUsername(), user.getPassword(),
                    user.getRealName(), user.getPhone(), user.getEmail(), user.getRole());
        } catch (Exception e) {
            String sql = "INSERT INTO user (username, password, real_name, phone, role) VALUES (?, ?, ?, ?, ?)";
            return jdbc.update(sql, user.getUsername(), user.getPassword(),
                    user.getRealName(), user.getPhone(), user.getRole());
        }
    }

    /** 更新用户信息（兼容新旧表） */
    public int update(User user) {
        try {
            String sql = "UPDATE user SET real_name=?, phone=?, email=? WHERE id=?";
            return jdbc.update(sql, user.getRealName(), user.getPhone(), user.getEmail(), user.getId());
        } catch (Exception e) {
            String sql = "UPDATE user SET real_name=?, phone=? WHERE id=?";
            return jdbc.update(sql, user.getRealName(), user.getPhone(), user.getId());
        }
    }

    /** 更新密码 */
    public int updatePassword(Long id, String newPassword) {
        return jdbc.update("UPDATE user SET password=? WHERE id=?", newPassword, id);
    }

    /** 禁用/启用用户（管理员功能） */
    public int updateRole(Long id, String role) {
        return jdbc.update("UPDATE user SET role=? WHERE id=?", role, id);
    }

    /** 统计用户总数 */
    public int count() {
        Integer result = jdbc.queryForObject("SELECT COUNT(*) FROM user", Integer.class);
        return result != null ? result : 0;
    }
}
