package com.example.agritourism.dao;

import com.example.agritourism.entity.Question;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 农技问答数据访问层
 */
@Repository
public class QuestionDao {

    private final JdbcTemplate jdbc;

    public QuestionDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<Question> rowMapper = (rs, rowNum) -> {
        Question q = new Question();
        q.setId(rs.getLong("id"));
        q.setUserId(rs.getLong("user_id"));
        q.setTitle(rs.getString("title"));
        q.setContent(rs.getString("content"));
        try { q.setCategory(rs.getString("category")); } catch (Exception ignored) {}
        q.setAnswer(rs.getString("answer"));
        q.setStatus(rs.getString("status"));
        q.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
        return q;
    };

    /** 按用户ID查询 */
    public List<Question> findByUserId(Long userId) {
        return jdbc.query("SELECT * FROM question WHERE user_id=? ORDER BY create_time DESC", rowMapper, userId);
    }

    /** 查询所有（带用户名） */
    public List<Question> findAllWithUser() {
        String sql = """
            SELECT q.*, u.real_name AS user_name
            FROM question q LEFT JOIN user u ON q.user_id = u.id
            ORDER BY q.create_time DESC
            """;
        return jdbc.query(sql, (rs, rowNum) -> {
            Question q = rowMapper.mapRow(rs, rowNum);
            q.setUserName(rs.getString("user_name"));
            return q;
        });
    }

    /** 按状态筛选 */
    public List<Question> findByStatus(String status) {
        String sql = """
            SELECT q.*, u.real_name AS user_name
            FROM question q LEFT JOIN user u ON q.user_id = u.id
            WHERE q.status = ? ORDER BY q.create_time DESC
            """;
        return jdbc.query(sql, (rs, rowNum) -> {
            Question q = rowMapper.mapRow(rs, rowNum);
            q.setUserName(rs.getString("user_name"));
            return q;
        }, status);
    }

    /** 按ID查询 */
    public Question findById(Long id) {
        List<Question> list = jdbc.query("SELECT * FROM question WHERE id=?", rowMapper, id);
        return list.isEmpty() ? null : list.get(0);
    }

    /** 用户提问 */
    public int insert(Question question) {
        try {
            String sql = "INSERT INTO question (user_id, title, content, category, status) VALUES (?, ?, ?, ?, 'OPEN')";
            return jdbc.update(sql, question.getUserId(), question.getTitle(), question.getContent(), question.getCategory());
        } catch (Exception e) {
            String sql = "INSERT INTO question (user_id, title, content, status) VALUES (?, ?, ?, 'OPEN')";
            return jdbc.update(sql, question.getUserId(), question.getTitle(), question.getContent());
        }
    }

    /** 管理员回复 */
    public int answer(Long id, String answer) {
        return jdbc.update("UPDATE question SET answer=?, status='CLOSED' WHERE id=?", answer, id);
    }

    /** 统计待回复数 */
    public int countPending() {
        Integer result = jdbc.queryForObject("SELECT COUNT(*) FROM question WHERE status='OPEN'", Integer.class);
        return result != null ? result : 0;
    }
}
