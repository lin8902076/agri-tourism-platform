package com.example.agritourism.dao;

import com.example.agritourism.entity.ScenicSpot;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * 文旅资源（景点/农产品/活动）数据访问层
 */
@Repository
public class ScenicSpotDao {

    private final JdbcTemplate jdbc;

    public ScenicSpotDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<ScenicSpot> rowMapper = (rs, rowNum) -> {
        ScenicSpot s = new ScenicSpot();
        s.setId(rs.getLong("id"));
        s.setName(rs.getString("name"));
        s.setType(rs.getString("type"));
        s.setDescription(rs.getString("description"));
        s.setDetail(rs.getString("detail"));
        try {
            BigDecimal price = rs.getBigDecimal("price");
            if (price != null) s.setPrice(price);
        } catch (Exception ignored) {}
        try {
            s.setPriceUnit(rs.getString("price_unit"));
        } catch (Exception ignored) {}
        try {
            s.setImageUrl(rs.getString("image_url"));
        } catch (Exception ignored) {}
        try {
            s.setAddress(rs.getString("address"));
        } catch (Exception ignored) {}
        try {
            BigDecimal rating = rs.getBigDecimal("rating");
            if (rating != null) s.setRating(rating);
        } catch (Exception ignored) {}
        try {
            s.setReviewCount(rs.getInt("review_count"));
        } catch (Exception ignored) {}
        s.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
        return s;
    };

    /** 查询所有 */
    public List<ScenicSpot> findAll() {
        return jdbc.query("SELECT * FROM scenic_spot ORDER BY create_time DESC", rowMapper);
    }

    /** 按类型查询 */
    public List<ScenicSpot> findByType(String type) {
        return jdbc.query("SELECT * FROM scenic_spot WHERE type=? ORDER BY create_time DESC", rowMapper, type);
    }

    /** 关键词搜索（名称、描述） */
    public List<ScenicSpot> search(String keyword) {
        String sql = "SELECT * FROM scenic_spot WHERE name LIKE ? OR description LIKE ? ORDER BY create_time DESC";
        String kw = "%" + keyword + "%";
        return jdbc.query(sql, rowMapper, kw, kw);
    }

    /** 按评分排序（热门推荐）—— 兼容旧数据库 */
    public List<ScenicSpot> findTopRated(int limit) {
        try {
            return jdbc.query("SELECT * FROM scenic_spot ORDER BY rating DESC, review_count DESC LIMIT ?", rowMapper, limit);
        } catch (Exception e) {
            // 旧数据库没有 rating/review_count 字段，降级为按创建时间排序
            return jdbc.query("SELECT * FROM scenic_spot ORDER BY create_time DESC LIMIT ?", rowMapper, limit);
        }
    }

    /** 按ID查询 */
    public ScenicSpot findById(Long id) {
        List<ScenicSpot> list = jdbc.query("SELECT * FROM scenic_spot WHERE id=?", rowMapper, id);
        return list.isEmpty() ? null : list.get(0);
    }

    /** 新增 —— 兼容旧数据库 */
    public int insert(ScenicSpot spot) {
        try {
            String sql = "INSERT INTO scenic_spot (name, type, description, detail, price, price_unit, image_url, address) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            return jdbc.update(sql, spot.getName(), spot.getType(), spot.getDescription(), spot.getDetail(),
                    spot.getPrice(), spot.getPriceUnit(), spot.getImageUrl(), spot.getAddress());
        } catch (Exception e) {
            // 旧表没有新字段，降级插入
            String sql = "INSERT INTO scenic_spot (name, type, description, detail) VALUES (?, ?, ?, ?)";
            return jdbc.update(sql, spot.getName(), spot.getType(), spot.getDescription(), spot.getDetail());
        }
    }

    /** 修改 —— 兼容旧数据库 */
    public int update(ScenicSpot spot) {
        try {
            String sql = "UPDATE scenic_spot SET name=?, type=?, description=?, detail=?, price=?, price_unit=?, image_url=?, address=? WHERE id=?";
            return jdbc.update(sql, spot.getName(), spot.getType(), spot.getDescription(), spot.getDetail(),
                    spot.getPrice(), spot.getPriceUnit(), spot.getImageUrl(), spot.getAddress(), spot.getId());
        } catch (Exception e) {
            // 旧表没有新字段，降级更新
            String sql = "UPDATE scenic_spot SET name=?, type=?, description=?, detail=? WHERE id=?";
            return jdbc.update(sql, spot.getName(), spot.getType(), spot.getDescription(), spot.getDetail(), spot.getId());
        }
    }

    /** 删除 */
    public int delete(Long id) {
        return jdbc.update("DELETE FROM scenic_spot WHERE id=?", id);
    }

    /** 更新评分 —— 兼容旧数据库 */
    public int updateRating(Long id) {
        try {
            return jdbc.update("""
                UPDATE scenic_spot s
                SET s.rating = (SELECT COALESCE(AVG(rating), 0) FROM review WHERE spot_id = ?),
                    s.review_count = (SELECT COUNT(*) FROM review WHERE spot_id = ?)
                WHERE s.id = ?
                """, id, id, id);
        } catch (Exception ignored) {
            return 0;
        }
    }
}
