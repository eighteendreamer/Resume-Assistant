package cn.pantoria.server.Controller;

import cn.pantoria.server.Entity.Task;
import cn.pantoria.server.service.TaskService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/task")
public class TaskController {
    @Resource
    private TaskService taskService;

    @GetMapping("/list")
    public List<Task> list() {
        return taskService.list();
    }

    @GetMapping("/get/{id}")
    public Task getById(@PathVariable Integer id) {
        return taskService.getById(id);
    }

    @GetMapping("/listByStage/{stageId}")
    public List<Task> listByStage(@PathVariable Integer stageId) {
        return taskService.list(new QueryWrapper<Task>().eq("stage_id", stageId));
    }

    @PostMapping("/add")
    public boolean add(@RequestBody Task task) {
        return taskService.save(task);
    }

    @PutMapping("/update")
    public boolean update(@RequestBody Task task) {
        return taskService.updateById(task);
    }

    @DeleteMapping("/delete/{id}")
    public boolean delete(@PathVariable Integer id) {
        return taskService.removeById(id);
    }
}
