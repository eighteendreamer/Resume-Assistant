package cn.pantoria.server.dto;

import cn.pantoria.server.Entity.Task;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 带完成状态的任务DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TaskWithStatus extends Task {
    
    /**
     * 任务完成状态
     */
    private Boolean completed;
    
    /**
     * 用户任务关联ID
     */
    private Integer userTaskId;
    
    // 为了兼容前端，添加别名getter方法
    public String getTaskName() {
        return getTaskTitle();
    }
    
    public void setTaskName(String taskName) {
        setTaskTitle(taskName);
    }
    
    public String getTaskDescription() {
        return getTaskDesc();
    }
    
    public void setTaskDescription(String taskDescription) {
        setTaskDesc(taskDescription);
    }
}
