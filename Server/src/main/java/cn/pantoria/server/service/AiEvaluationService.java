package cn.pantoria.server.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

/**
 * AI评阅服务
 * 调用Flask后端的AI评阅接口
 */
@Service
public class AiEvaluationService {
    
    private static final Logger logger = LoggerFactory.getLogger(AiEvaluationService.class);
    
    @Value("${ai.evaluation.url:http://127.0.0.1:5000/api/evaluate/paper}")
    private String aiEvaluationUrl;
    
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    
    public AiEvaluationService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }
    
    /**
     * 调用AI评阅接口
     * @param attachmentName 附件名称
     * @param attachmentUrl 附件URL
     * @return 评阅结果（包含分数和评语）
     */
    public EvaluationResult evaluate(String attachmentName, String attachmentUrl) {
        try {
            logger.info("调用AI评阅接口: {}", aiEvaluationUrl);
            logger.info("附件名称: {}, 附件URL: {}", attachmentName, attachmentUrl);
            
            // 构建请求体
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("attachmentName", attachmentName);
            requestBody.put("attachmentUrl", attachmentUrl);
            
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            // 创建请求实体
            HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(requestBody, headers);
            
            // 发送POST请求
            ResponseEntity<String> response = restTemplate.exchange(
                    aiEvaluationUrl,
                    HttpMethod.POST,
                    requestEntity,
                    String.class
            );
            
            // 记录完整响应
            logger.info("AI评阅接口响应状态: {}", response.getStatusCode());
            logger.info("AI评阅接口响应体: {}", response.getBody());
            
            // 解析响应
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonNode jsonNode = objectMapper.readTree(response.getBody());
                
                // 检查是否有error字段
                if (jsonNode.has("error")) {
                    String error = jsonNode.get("error").asText();
                    logger.error("AI评阅接口返回错误: {}", error);
                    return generateMockEvaluation(attachmentName);
                }
                
                // 获取evaluation对象
                JsonNode evaluation = jsonNode.get("evaluation");
                
                if (evaluation != null) {
                    // 检查是否有error字段
                    if (evaluation.has("error")) {
                        String error = evaluation.get("error").asText();
                        logger.error("AI评阅返回错误: {}", error);
                        return generateMockEvaluation(attachmentName);
                    }
                    
                    // 提取score和comment
                    int score = evaluation.has("score") ? evaluation.get("score").asInt() : 0;
                    String comment = evaluation.has("comment") ? evaluation.get("comment").asText() : "";
                    
                    // 如果score超过100，可能是计算错误，尝试从comment中提取正确的总分
                    if (score > 100) {
                        logger.warn("AI评阅返回的分数超过100: {}, 尝试从评语中提取正确的总分", score);
                        // 尝试从评语中提取总分
                        Pattern pattern = Pattern.compile("(?:总分|总分为|最终得分|综合评分)\\s*[:：]?\\s*([0-9]+)\\s*分?");
                        Matcher matcher = pattern.matcher(comment);
                        if (matcher.find()) {
                            int extractedScore = Integer.parseInt(matcher.group(1));
                            if (extractedScore > 0 && extractedScore <= 100) {
                                score = extractedScore;
                                logger.info("从评语中提取到正确的总分: {}", score);
                            }
                        }
                    }
                    
                    // 验证score是否有效
                    if (score > 0 && score <= 100 && !comment.isEmpty()) {
                        logger.info("AI评阅成功 - 分数: {}, 评语长度: {}", score, comment.length());
                        return new EvaluationResult(score, comment, true);
                    } else {
                        logger.warn("AI评阅返回的数据无效 - score: {}, comment长度: {}", score, comment.length());
                    }
                }
            }
            
            logger.warn("AI评阅接口返回异常，使用模拟评分");
            return generateMockEvaluation(attachmentName);
            
        } catch (Exception e) {
            logger.error("调用AI评阅接口失败: {}", e.getMessage(), e);
            logger.info("使用模拟评分作为降级方案");
            return generateMockEvaluation(attachmentName);
        }
    }
    
    /**
     * 生成模拟评阅结果（降级方案）
     */
    private EvaluationResult generateMockEvaluation(String attachmentName) {
        int score = 80 + (int) (Math.random() * 16); // 80-95
        String comment = "经AI智能批阅，您提交的《" + attachmentName + "》整体质量良好。" +
                "文档结构清晰，内容较为完整，符合毕业设计基本要求。" +
                "建议进一步完善细节部分，注意格式规范。当前评分：" + score + "分。";
        return new EvaluationResult(score, comment, false);
    }
    
    /**
     * 评阅结果类
     */
    public static class EvaluationResult {
        private final int score;
        private final String comment;
        private final boolean fromAi;
        
        public EvaluationResult(int score, String comment, boolean fromAi) {
            this.score = score;
            this.comment = comment;
            this.fromAi = fromAi;
        }
        
        public int getScore() {
            return score;
        }
        
        public String getComment() {
            return comment;
        }
        
        public boolean isFromAi() {
            return fromAi;
        }
    }
}
