package com.example.agritourism.dao;

import com.example.agritourism.entity.AgriArticle;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 农技知识数据访问层
 */
@Repository
public class AgriArticleDao {

    private final JdbcTemplate jdbc;

    public AgriArticleDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<AgriArticle> rowMapper = (rs, rowNum) -> {
        AgriArticle a = new AgriArticle();
        a.setId(rs.getLong("id"));
        a.setTitle(rs.getString("title"));
        a.setContent(rs.getString("content"));
        a.setType(rs.getString("type"));
        try {
            a.setImageUrl(rs.getString("image_url"));
        } catch (Exception ignored) {}
        try {
            a.setViewCount(rs.getInt("view_count"));
        } catch (Exception ignored) {}
        a.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
        return a;
    };

    /** 查询所有农技文章 */
    public List<AgriArticle> findAll() {
        return jdbc.query("SELECT * FROM agri_article ORDER BY create_time DESC", rowMapper);
    }

    /** 按类型查询 */
    public List<AgriArticle> findByType(String type) {
        return jdbc.query("SELECT * FROM agri_article WHERE type=? ORDER BY create_time DESC", rowMapper, type);
    }

    /** 关键词搜索（标题、内容） */
    public List<AgriArticle> search(String keyword) {
        String sql = "SELECT * FROM agri_article WHERE title LIKE ? OR content LIKE ? ORDER BY create_time DESC";
        String kw = "%" + keyword + "%";
        return jdbc.query(sql, rowMapper, kw, kw);
    }

    /** 热门文章（按浏览量）—— 兼容旧数据库 */
    public List<AgriArticle> findPopular(int limit) {
        try {
            return jdbc.query("SELECT * FROM agri_article ORDER BY view_count DESC LIMIT ?", rowMapper, limit);
        } catch (Exception e) {
            // 旧数据库没有 view_count 字段，降级为按创建时间排序
            return jdbc.query("SELECT * FROM agri_article ORDER BY create_time DESC LIMIT ?", rowMapper, limit);
        }
    }

    /** 按ID查询 */
    public AgriArticle findById(Long id) {
        List<AgriArticle> list = jdbc.query("SELECT * FROM agri_article WHERE id=?", rowMapper, id);
        return list.isEmpty() ? null : list.get(0);
    }

    /** 增加浏览次数 —— 兼容旧数据库 */
    public int incrementViewCount(Long id) {
        try {
            return jdbc.update("UPDATE agri_article SET view_count = view_count + 1 WHERE id=?", id);
        } catch (Exception e) {
            // 旧数据库没有 view_count 字段，忽略
            return 0;
        }
    }

    /** 新增 —— 兼容旧数据库 */
    public int insert(AgriArticle article) {
        try {
            String sql = "INSERT INTO agri_article (title, content, type, image_url) VALUES (?, ?, ?, ?)";
            return jdbc.update(sql, article.getTitle(), article.getContent(), article.getType(), article.getImageUrl());
        } catch (Exception e) {
            // 旧表没有 image_url 字段
            String sql = "INSERT INTO agri_article (title, content, type) VALUES (?, ?, ?)";
            return jdbc.update(sql, article.getTitle(), article.getContent(), article.getType());
        }
    }

    /** 修改 —— 兼容旧数据库 */
    public int update(AgriArticle article) {
        try {
            String sql = "UPDATE agri_article SET title=?, content=?, type=?, image_url=? WHERE id=?";
            return jdbc.update(sql, article.getTitle(), article.getContent(), article.getType(), article.getImageUrl(), article.getId());
        } catch (Exception e) {
            // 旧表没有 image_url 字段
            String sql = "UPDATE agri_article SET title=?, content=?, type=? WHERE id=?";
            return jdbc.update(sql, article.getTitle(), article.getContent(), article.getType(), article.getId());
        }
    }

    /** 删除 */
    public int delete(Long id) {
        return jdbc.update("DELETE FROM agri_article WHERE id=?", id);
    }

    /** 统计总数 */
    public int count() {
        Integer result = jdbc.queryForObject("SELECT COUNT(*) FROM agri_article", Integer.class);
        return result != null ? result : 0;
    }
}
