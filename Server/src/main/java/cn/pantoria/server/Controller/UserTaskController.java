package cn.pantoria.server.Controller;

import cn.pantoria.server.Entity.UserTask;
import cn.pantoria.server.service.UserTaskService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/userTask")
public class UserTaskController {
    @Resource
    private UserTaskService userTaskService;

    @GetMapping("/list")
    public List<UserTask> list() {
        return userTaskService.list();
    }

    @GetMapping("/listByUser/{userId}")
    public List<UserTask> listByUser(@PathVariable Integer userId) {
        return userTaskService.list(new QueryWrapper<UserTask>().eq("user_id", userId));
    }

    @PostMapping("/add")
    public boolean add(@RequestBody UserTask userTask) {
        return userTaskService.save(userTask);
    }

    @PutMapping("/update")
    public boolean update(@RequestBody UserTask userTask) {
        return userTaskService.updateById(userTask);
    }
}
