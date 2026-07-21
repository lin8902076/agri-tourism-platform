package com.example.agritourism.service;

import com.example.agritourism.dao.ReviewDao;
import com.example.agritourism.dao.ScenicSpotDao;
import com.example.agritourism.entity.Review;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户评价业务逻辑层
 */
@Service
public class ReviewService {

    private final ReviewDao reviewDao;
    private final ScenicSpotDao spotDao;

    public ReviewService(ReviewDao reviewDao, ScenicSpotDao spotDao) {
        this.reviewDao = reviewDao;
        this.spotDao = spotDao;
    }

    /** 按资源ID查询评价 */
    public List<Review> findBySpotId(Long spotId) {
        return reviewDao.findBySpotId(spotId);
    }

    /** 按用户ID查询评价 */
    public List<Review> findByUserId(Long userId) {
        return reviewDao.findByUserId(userId);
    }

    /** 发表评价 */
    public void submit(Review review) {
        reviewDao.insert(review);
        // 更新资源评分
        spotDao.updateRating(review.getSpotId());
    }

    /** 删除评价 */
    public boolean delete(Long id, Long userId) {
        Review review = reviewDao.findById(id);
        Long spotId = (review != null) ? review.getSpotId() : null;
        boolean ok = reviewDao.delete(id, userId) > 0;
        if (ok && spotId != null) {
            spotDao.updateRating(spotId);
        }
        return ok;
    }
}
