package cn.pantoria.server.dto;

import cn.pantoria.server.Entity.Attachment;
import cn.pantoria.server.Entity.Stage;
import cn.pantoria.server.Entity.Task;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 返回给前端的阶段信息DTO
 * 包含阶段基本信息、任务列表、附件列表、完成进度等
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ReturnStage extends Stage {
    
    /**
     * 该阶段下的任务列表（包含完成状态）
     */
    private List<TaskWithStatus> tasks;
    
    /**
     * 该阶段下的附件列表
     */
    private List<Attachment> attachments;
    
    /**
     * 该阶段的评分
     */
    private Integer score;
    
    /**
     * AI批阅评语
     */
    private String arrangeMessage;
    
    /**
     * 任务完成进度（已完成任务数/总任务数）
     */
    private String progress;
    
    /**
     * 已完成任务数
     */
    private Integer completedCount;
    
    /**
     * 总任务数
     */
    private Integer totalCount;
}
