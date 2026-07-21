package com.example.agritourism.service;

import com.example.agritourism.dao.AgriArticleDao;
import com.example.agritourism.entity.AgriArticle;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 农技知识业务逻辑层
 */
@Service
public class AgriArticleService {

    private final AgriArticleDao dao;

    public AgriArticleService(AgriArticleDao dao) {
        this.dao = dao;
    }

    public List<AgriArticle> findAll() {
        return dao.findAll();
    }

    public List<AgriArticle> findByType(String type) {
        return dao.findByType(type);
    }

    public List<AgriArticle> search(String keyword) {
        return dao.search(keyword);
    }

    public List<AgriArticle> findPopular(int limit) {
        return dao.findPopular(limit);
    }

    public AgriArticle findById(Long id) {
        // 浏览数+1
        dao.incrementViewCount(id);
        return dao.findById(id);
    }

    public void add(AgriArticle article) {
        dao.insert(article);
    }

    public void update(AgriArticle article) {
        dao.update(article);
    }

    public void delete(Long id) {
        dao.delete(id);
    }

    public int count() {
        return dao.count();
    }
}
