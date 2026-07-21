package com.example.agritourism.service;

import com.example.agritourism.dao.QuestionDao;
import com.example.agritourism.entity.Question;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 农技问答业务逻辑层
 */
@Service
public class QuestionService {

    private final QuestionDao dao;

    public QuestionService(QuestionDao dao) {
        this.dao = dao;
    }

    /** 用户查看自己的问答 */
    public List<Question> findByUserId(Long userId) {
        return dao.findByUserId(userId);
    }

    /** 管理员查看所有问答 */
    public List<Question> findAll() {
        return dao.findAllWithUser();
    }

    /** 按状态筛选 */
    public List<Question> findByStatus(String status) {
        return dao.findByStatus(status);
    }

    /** 提交提问 */
    public void ask(Question question) {
        dao.insert(question);
    }

    /** 管理员回复 */
    public void answer(Long id, String answer) {
        dao.answer(id, answer);
    }

    /** 待回复数 */
    public int countPending() {
        return dao.countPending();
    }
}
