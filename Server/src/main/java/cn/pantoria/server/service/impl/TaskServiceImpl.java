package cn.pantoria.server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.pantoria.server.Entity.Task;
import cn.pantoria.server.service.TaskService;
import cn.pantoria.server.mapper.TaskMapper;
import org.springframework.stereotype.Service;

/**
* @author 32734
* @description 针对表【task】的数据库操作Service实现
* @createDate 2026-03-25 14:15:44
*/
@Service
public class TaskServiceImpl extends ServiceImpl<TaskMapper, Task>
    implements TaskService{

}




