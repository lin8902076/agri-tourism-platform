package com.example.agritourism.dao;

import com.example.agritourism.entity.Review;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 用户评价数据访问层
 */
@Repository
public class ReviewDao {

    private final JdbcTemplate jdbc;

    public ReviewDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<Review> rowMapper = (rs, rowNum) -> {
        Review r = new Review();
        r.setId(rs.getLong("id"));
        r.setUserId(rs.getLong("user_id"));
        r.setSpotId(rs.getLong("spot_id"));
        r.setRating(rs.getInt("rating"));
        r.setContent(rs.getString("content"));
        r.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
        return r;
    };

    /** 按资源ID查询评价（带用户名） */
    public List<Review> findBySpotId(Long spotId) {
        String sql = """
            SELECT r.*, u.real_name AS user_name
            FROM review r LEFT JOIN user u ON r.user_id = u.id
            WHERE r.spot_id = ? ORDER BY r.create_time DESC
            """;
        return jdbc.query(sql, (rs, rowNum) -> {
            Review r = rowMapper.mapRow(rs, rowNum);
            r.setUserName(rs.getString("user_name"));
            return r;
        }, spotId);
    }

    /** 按用户ID查询评价 */
    public List<Review> findByUserId(Long userId) {
        String sql = """
            SELECT r.*, u.real_name AS user_name, s.name AS spot_name
            FROM review r
            LEFT JOIN user u ON r.user_id = u.id
            LEFT JOIN scenic_spot s ON r.spot_id = s.id
            WHERE r.user_id = ? ORDER BY r.create_time DESC
            """;
        return jdbc.query(sql, (rs, rowNum) -> {
            Review r = rowMapper.mapRow(rs, rowNum);
            r.setUserName(rs.getString("user_name"));
            r.setSpotName(rs.getString("spot_name"));
            return r;
        }, userId);
    }

    /** 新增评价 */
    public int insert(Review review) {
        String sql = "INSERT INTO review (user_id, spot_id, rating, content) VALUES (?, ?, ?, ?)";
        return jdbc.update(sql, review.getUserId(), review.getSpotId(), review.getRating(), review.getContent());
    }

    /** 删除评价 */
    public int delete(Long id, Long userId) {
        return jdbc.update("DELETE FROM review WHERE id=? AND user_id=?", id, userId);
    }

    /** 按ID查询单条评价 */
    public Review findById(Long id) {
        String sql = "SELECT r.*, s.name AS spot_name FROM review r LEFT JOIN scenic_spot s ON r.spot_id = s.id WHERE r.id = ?";
        List<Review> list = jdbc.query(sql, (rs, rowNum) -> {
            Review r = rowMapper.mapRow(rs, rowNum);
            r.setSpotName(rs.getString("spot_name"));
            return r;
        }, id);
        return list.isEmpty() ? null : list.get(0);
    }

    /** 统计某资源的平均评分 */
    public Double avgRating(Long spotId) {
        Double result = jdbc.queryForObject(
            "SELECT AVG(rating) FROM review WHERE spot_id=?", Double.class, spotId);
        return result != null ? result : 0.0;
    }
}
