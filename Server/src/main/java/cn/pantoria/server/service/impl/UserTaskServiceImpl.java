package cn.pantoria.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.pantoria.server.Entity.UserTask;
import cn.pantoria.server.service.UserTaskService;
import cn.pantoria.server.mapper.UserTaskMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
* @author 32734
* @description 针对表【user_task】的数据库操作Service实现
* @createDate 2026-03-25 14:15:44
*/
@Service
public class UserTaskServiceImpl extends ServiceImpl<UserTaskMapper, UserTask>
    implements UserTaskService{

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCompleted(Integer taskId, Integer userId, Boolean completed) {
        // 查询是否已存在记录
        QueryWrapper<UserTask> wrapper = new QueryWrapper<>();
        wrapper.eq("task_id", taskId).eq("user_id", userId);
        UserTask userTask = this.getOne(wrapper);
        
        if (userTask == null) {
            // 不存在则创建新记录
            userTask = new UserTask();
            userTask.setTaskId(taskId);
            userTask.setUserId(userId);
            userTask.setCompleted(completed ? 1 : 0);
            return this.save(userTask);
        } else {
            // 存在则更新（使用wrapper而不是updateById，因为user_task表没有主键）
            userTask.setCompleted(completed ? 1 : 0);
            return this.update(userTask, wrapper);
        }
    }
}




