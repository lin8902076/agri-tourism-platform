package com.example.agritourism.service;

import com.example.agritourism.dao.ScenicSpotDao;
import com.example.agritourism.entity.ScenicSpot;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 文旅资源业务逻辑层
 */
@Service
public class ScenicSpotService {

    private final ScenicSpotDao dao;

    public ScenicSpotService(ScenicSpotDao dao) {
        this.dao = dao;
    }

    public List<ScenicSpot> findAll() {
        return dao.findAll();
    }

    public List<ScenicSpot> findByType(String type) {
        return dao.findByType(type);
    }

    public List<ScenicSpot> search(String keyword) {
        return dao.search(keyword);
    }

    public List<ScenicSpot> findTopRated(int limit) {
        return dao.findTopRated(limit);
    }

    public ScenicSpot findById(Long id) {
        return dao.findById(id);
    }

    public void add(ScenicSpot spot) {
        dao.insert(spot);
    }

    public void update(ScenicSpot spot) {
        dao.update(spot);
    }

    public void delete(Long id) {
        dao.delete(id);
    }
}
