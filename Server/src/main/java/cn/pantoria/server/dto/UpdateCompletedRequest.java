package cn.pantoria.server.dto;

import lombok.Data;

/**
 * 更新任务完成状态请求DTO
 */
@Data
public class UpdateCompletedRequest {
    /**
     * 任务ID
     */
    private Integer taskId;
    
    /**
     * 用户ID
     */
    private Integer userId;
    
    /**
     * 完成状态
     */
    private Boolean completed;
}
