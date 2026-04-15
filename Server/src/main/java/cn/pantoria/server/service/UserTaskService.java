package cn.pantoria.server.service;

import cn.pantoria.server.Entity.UserTask;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author 32734
* @description 针对表【user_task】的数据库操作Service
* @createDate 2026-03-25 14:15:44
*/
public interface UserTaskService extends IService<UserTask> {

    /**
     * 更新任务完成状态
     * @param taskId 任务ID
     * @param userId 用户ID
     * @param completed 完成状态
     * @return 是否成功
     */
    boolean updateCompleted(Integer taskId, Integer userId, Boolean completed);
}
