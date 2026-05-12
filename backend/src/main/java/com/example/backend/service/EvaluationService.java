package com.example.backend.service;

import com.example.backend.dto.EvaluationDTO;
import com.example.backend.entity.Evaluation;

import java.util.List;

public interface EvaluationService {
    // 创建评价
    Evaluation createEvaluation(EvaluationDTO evaluationDTO);
    // 批量创建评价
    List<Evaluation> createEvaluations(List<EvaluationDTO> evaluationDTOs);
    // 更新评价
    Evaluation updateEvaluation(Long id, EvaluationDTO evaluationDTO);
    // 删除评价
    void deleteEvaluation(Long id);
    // 根据ID查找评价
    Evaluation getEvaluationById(Long id);
    // 根据订单ID查找评价
    Evaluation getEvaluationByOrderId(Long orderId);
    // 获取所有评价
    List<Evaluation> getAllEvaluations();
    // 获取用户的评价
    List<Evaluation> getUserEvaluations(Long userId);
    // 获取评分高于指定值的评价
    List<Evaluation> getEvaluationsByRatingGreaterThan(Integer rating);
}