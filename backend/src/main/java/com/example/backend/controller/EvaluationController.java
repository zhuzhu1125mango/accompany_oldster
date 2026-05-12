package com.example.backend.controller;

import com.example.backend.dto.EvaluationDTO;
import com.example.backend.entity.Evaluation;
import com.example.backend.service.EvaluationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/evaluations")
public class EvaluationController {

    private static final Logger logger = LoggerFactory.getLogger(EvaluationController.class);

    private final EvaluationService evaluationService;

    @Autowired
    public EvaluationController(EvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }

    @PostMapping
    public ResponseEntity<EvaluationDTO> createEvaluation(@RequestBody EvaluationDTO evaluationDTO) {
        logger.info("创建评价: 订单ID {}", evaluationDTO.getOrderId());
        try {
            Evaluation evaluation = evaluationService.createEvaluation(evaluationDTO);
            EvaluationDTO responseDTO = convertToDTO(evaluation);
            return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
        } catch (Exception e) {
            logger.error("创建评价失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<EvaluationDTO> updateEvaluation(@PathVariable Long id, @RequestBody EvaluationDTO evaluationDTO) {
        logger.info("更新评价: {}", id);
        try {
            Evaluation evaluation = evaluationService.updateEvaluation(id, evaluationDTO);
            EvaluationDTO responseDTO = convertToDTO(evaluation);
            return ResponseEntity.ok(responseDTO);
        } catch (Exception e) {
            logger.error("更新评价失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvaluation(@PathVariable Long id) {
        logger.info("删除评价: {}", id);
        try {
            evaluationService.deleteEvaluation(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.error("删除评价失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<EvaluationDTO> getEvaluationById(@PathVariable Long id) {
        logger.info("根据ID获取评价: {}", id);
        try {
            Evaluation evaluation = evaluationService.getEvaluationById(id);
            EvaluationDTO responseDTO = convertToDTO(evaluation);
            return ResponseEntity.ok(responseDTO);
        } catch (Exception e) {
            logger.error("获取评价失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<EvaluationDTO> getEvaluationByOrderId(@PathVariable Long orderId) {
        logger.info("根据订单ID获取评价: {}", orderId);
        try {
            Evaluation evaluation = evaluationService.getEvaluationByOrderId(orderId);
            if (evaluation == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            EvaluationDTO responseDTO = convertToDTO(evaluation);
            return ResponseEntity.ok(responseDTO);
        } catch (Exception e) {
            logger.error("获取评价失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping
    public ResponseEntity<List<EvaluationDTO>> getAllEvaluations() {
        logger.info("获取所有评价");
        try {
            List<Evaluation> evaluations = evaluationService.getAllEvaluations();
            List<EvaluationDTO> responseDTOs = evaluations.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(responseDTOs);
        } catch (Exception e) {
            logger.error("获取评价列表失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<EvaluationDTO>> getUserEvaluations(@PathVariable Long userId) {
        logger.info("获取用户的评价: {}", userId);
        try {
            List<Evaluation> evaluations = evaluationService.getUserEvaluations(userId);
            List<EvaluationDTO> responseDTOs = evaluations.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(responseDTOs);
        } catch (Exception e) {
            logger.error("获取评价列表失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/rating/{rating}")
    public ResponseEntity<List<EvaluationDTO>> getEvaluationsByRatingGreaterThan(@PathVariable Integer rating) {
        logger.info("获取评分高于{}的评价", rating);
        try {
            List<Evaluation> evaluations = evaluationService.getEvaluationsByRatingGreaterThan(rating);
            List<EvaluationDTO> responseDTOs = evaluations.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(responseDTOs);
        } catch (Exception e) {
            logger.error("获取评价列表失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/batch")
    public ResponseEntity<?> createEvaluations(@RequestBody List<EvaluationDTO> evaluationDTOs) {
        logger.info("批量创建评价: 评价数量 {}", evaluationDTOs.size());
        try {
            List<Evaluation> evaluations = evaluationService.createEvaluations(evaluationDTOs);
            List<EvaluationDTO> responseDTOs = evaluations.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            
            return ResponseEntity.status(HttpStatus.CREATED).body(java.util.Map.of(
                "success", true,
                "message", "批量创建成功",
                "createdCount", responseDTOs.size(),
                "data", responseDTOs
            ));
        } catch (Exception e) {
            logger.error("批量创建评价失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(java.util.Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    private EvaluationDTO convertToDTO(Evaluation evaluation) {
        EvaluationDTO dto = new EvaluationDTO();
        BeanUtils.copyProperties(evaluation, dto);

        if (evaluation.getUser() != null) {
            dto.setUserId(evaluation.getUser().getId());
        }

        if (evaluation.getOrder() != null) {
            dto.setOrderId(evaluation.getOrder().getId());
            if (evaluation.getOrder().getService() != null) {
                dto.setServiceId(evaluation.getOrder().getService().getId());
                dto.setServiceName(evaluation.getOrder().getService().getName());
            }
        }

        return dto;
    }
}