package com.example.agritourism.service;

import com.example.agritourism.dao.FeedbackDao;
import com.example.agritourism.entity.Feedback;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户反馈业务逻辑层
 */
@Service
public class FeedbackService {

    private final FeedbackDao dao;

    public FeedbackService(FeedbackDao dao) {
        this.dao = dao;
    }

    /** 用户查看自己的反馈 */
    public List<Feedback> findByUserId(Long userId) {
        return dao.findByUserId(userId);
    }

    /** 管理员查看所有反馈 */
    public List<Feedback> findAll() {
        return dao.findAllWithUser();
    }

    /** 按分类筛选 */
    public List<Feedback> findByCategory(String category) {
        return dao.findByCategory(category);
    }

    /** 提交反馈 */
    public void submit(Feedback feedback) {
        dao.insert(feedback);
    }

    /** 管理员回复 */
    public void reply(Long id, String reply) {
        dao.reply(id, reply);
    }

    /** 待处理反馈数 */
    public int countPending() {
        return dao.countPending();
    }
}
