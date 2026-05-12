package com.example.backend.service.impl;

import com.example.backend.dto.EvaluationDTO;
import com.example.backend.entity.Evaluation;
import com.example.backend.entity.Order;
import com.example.backend.entity.User;
import com.example.backend.repository.EvaluationRepository;
import com.example.backend.repository.OrderRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.EvaluationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EvaluationServiceImpl implements EvaluationService {

    private static final Logger logger = LoggerFactory.getLogger(EvaluationServiceImpl.class);

    private final EvaluationRepository evaluationRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    @Autowired
    public EvaluationServiceImpl(EvaluationRepository evaluationRepository, OrderRepository orderRepository, UserRepository userRepository) {
        this.evaluationRepository = evaluationRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Evaluation createEvaluation(EvaluationDTO evaluationDTO) {
        logger.info("创建评价: 订单ID {}", evaluationDTO.getOrderId());
        try {
            Evaluation evaluation = new Evaluation();
            BeanUtils.copyProperties(evaluationDTO, evaluation);

            // 关联订单
            if (evaluationDTO.getOrderId() != null) {
                Order order = orderRepository.findById(evaluationDTO.getOrderId())
                        .orElseThrow(() -> new RuntimeException("订单不存在"));
                evaluation.setOrder(order);
            }

            // 关联用户
            if (evaluationDTO.getUserId() != null) {
                User user = userRepository.findById(evaluationDTO.getUserId())
                        .orElseThrow(() -> new RuntimeException("用户不存在"));
                evaluation.setUser(user);
            }

            return evaluationRepository.save(evaluation);
        } catch (Exception e) {
            logger.error("创建评价失败: {}", e.getMessage());
            throw new RuntimeException("创建评价失败: " + e.getMessage());
        }
    }

    @Override
    public Evaluation updateEvaluation(Long id, EvaluationDTO evaluationDTO) {
        logger.info("更新评价: {}", id);
        try {
            Evaluation evaluation = evaluationRepository.findById(id).orElseThrow(() -> new RuntimeException("评价不存在"));
            BeanUtils.copyProperties(evaluationDTO, evaluation);

            // 关联订单
            if (evaluationDTO.getOrderId() != null) {
                Order order = orderRepository.findById(evaluationDTO.getOrderId())
                        .orElseThrow(() -> new RuntimeException("订单不存在"));
                evaluation.setOrder(order);
            }

            // 关联用户
            if (evaluationDTO.getUserId() != null) {
                User user = userRepository.findById(evaluationDTO.getUserId())
                        .orElseThrow(() -> new RuntimeException("用户不存在"));
                evaluation.setUser(user);
            }

            return evaluationRepository.save(evaluation);
        } catch (Exception e) {
            logger.error("更新评价失败: {}", e.getMessage());
            throw new RuntimeException("更新评价失败: " + e.getMessage());
        }
    }

    @Override
    public void deleteEvaluation(Long id) {
        logger.info("删除评价: {}", id);
        try {
            evaluationRepository.deleteById(id);
        } catch (Exception e) {
            logger.error("删除评价失败: {}", e.getMessage());
            throw new RuntimeException("删除评价失败: " + e.getMessage());
        }
    }

    @Override
    public Evaluation getEvaluationById(Long id) {
        logger.info("根据ID获取评价: {}", id);
        return evaluationRepository.findById(id).orElseThrow(() -> new RuntimeException("评价不存在"));
    }

    @Override
    public Evaluation getEvaluationByOrderId(Long orderId) {
        logger.info("根据订单ID获取评价: {}", orderId);
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("订单不存在"));
        return evaluationRepository.findByOrder(order).stream().findFirst()
                .orElseThrow(() -> new RuntimeException("评价不存在"));
    }

    @Override
    public List<Evaluation> getAllEvaluations() {
        logger.info("获取所有评价");
        return evaluationRepository.findAll();
    }

    @Override
    public List<Evaluation> getUserEvaluations(Long userId) {
        logger.info("获取用户的评价: {}", userId);
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("用户不存在"));
        return evaluationRepository.findByUser(user);
    }

    @Override
    public List<Evaluation> getEvaluationsByRatingGreaterThan(Integer rating) {
        logger.info("获取评分高于{}的评价", rating);
        return evaluationRepository.findByRatingBetween(rating + 1, 5);
    }

    @Override
    public List<Evaluation> createEvaluations(List<EvaluationDTO> evaluationDTOs) {
        logger.info("批量创建评价: 评价数量 {}", evaluationDTOs.size());
        if (evaluationDTOs.isEmpty()) {
            throw new RuntimeException("评价列表不能为空");
        }
        if (evaluationDTOs.size() > 100) {
            throw new RuntimeException("单次批量创建评价数量不能超过100条");
        }
        
        try {
            List<Evaluation> evaluations = evaluationDTOs.stream()
                    .map(this::createEvaluation)
                    .toList();
            logger.info("批量创建评价成功，共创建 {} 条评价", evaluations.size());
            return evaluations;
        } catch (Exception e) {
            logger.error("批量创建评价失败: {}", e.getMessage());
            throw new RuntimeException("批量创建评价失败: " + e.getMessage());
        }
    }
}