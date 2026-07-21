package com.example.agritourism.dao;

import com.example.agritourism.entity.Feedback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 用户反馈数据访问层
 */
@Repository
public class FeedbackDao {

    private final JdbcTemplate jdbc;

    public FeedbackDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<Feedback> rowMapper = (rs, rowNum) -> {
        Feedback f = new Feedback();
        f.setId(rs.getLong("id"));
        f.setUserId(rs.getLong("user_id"));
        f.setContent(rs.getString("content"));
        f.setContact(rs.getString("contact"));
        try {
            f.setCategory(rs.getString("category"));
        } catch (Exception ignored) {}
        f.setReply(rs.getString("reply"));
        f.setStatus(rs.getString("status"));
        f.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
        return f;
    };

    /** 按用户ID查询 */
    public List<Feedback> findByUserId(Long userId) {
        return jdbc.query("SELECT * FROM feedback WHERE user_id=? ORDER BY create_time DESC", rowMapper, userId);
    }

    /** 查询所有（带用户名） */
    public List<Feedback> findAllWithUser() {
        String sql = """
            SELECT f.*, u.real_name AS user_name
            FROM feedback f LEFT JOIN user u ON f.user_id = u.id
            ORDER BY f.create_time DESC
            """;
        return jdbc.query(sql, (rs, rowNum) -> {
            Feedback f = rowMapper.mapRow(rs, rowNum);
            f.setUserName(rs.getString("user_name"));
            return f;
        });
    }

    /** 按分类筛选 —— 兼容旧数据库 */
    public List<Feedback> findByCategory(String category) {
        try {
            String sql = """
                SELECT f.*, u.real_name AS user_name
                FROM feedback f LEFT JOIN user u ON f.user_id = u.id
                WHERE f.category = ? ORDER BY f.create_time DESC
                """;
            return jdbc.query(sql, (rs, rowNum) -> {
                Feedback f = rowMapper.mapRow(rs, rowNum);
                f.setUserName(rs.getString("user_name"));
                return f;
            }, category);
        } catch (Exception e) {
            // 旧表没有 category 字段，返回所有
            return findAllWithUser();
        }
    }

    /** 新增反馈 —— 兼容旧数据库 */
    public int insert(Feedback feedback) {
        try {
            String sql = "INSERT INTO feedback (user_id, content, contact, category, status) VALUES (?, ?, ?, ?, 'PENDING')";
            return jdbc.update(sql, feedback.getUserId(), feedback.getContent(), feedback.getContact(), feedback.getCategory());
        } catch (Exception e) {
            // 旧表没有 category 字段
            String sql = "INSERT INTO feedback (user_id, content, contact, status) VALUES (?, ?, ?, 'PENDING')";
            return jdbc.update(sql, feedback.getUserId(), feedback.getContent(), feedback.getContact());
        }
    }

    /** 管理员回复 */
    public int reply(Long id, String reply) {
        return jdbc.update("UPDATE feedback SET reply=?, status='PROCESSED' WHERE id=?", reply, id);
    }

    /** 统计待处理反馈数 */
    public int countPending() {
        Integer result = jdbc.queryForObject("SELECT COUNT(*) FROM feedback WHERE status='PENDING'", Integer.class);
        return result != null ? result : 0;
    }
}
