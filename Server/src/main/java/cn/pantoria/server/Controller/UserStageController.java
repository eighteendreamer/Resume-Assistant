package cn.pantoria.server.Controller;

import cn.pantoria.server.Entity.UserStage;
import cn.pantoria.server.service.UserStageService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/userStage")
public class UserStageController {
    @Resource
    private UserStageService userStageService;

    @GetMapping("/list")
    public List<UserStage> list() {
        return userStageService.list();
    }

    @GetMapping("/listByUser/{userId}")
    public List<UserStage> listByUser(@PathVariable Integer userId) {
        return userStageService.list(new QueryWrapper<UserStage>().eq("user_id", userId));
    }

    @PostMapping("/add")
    public boolean add(@RequestBody UserStage userStage) {
        return userStageService.save(userStage);
    }

    @PutMapping("/update")
    public boolean update(@RequestBody UserStage userStage) {
        return userStageService.updateById(userStage);
    }
}
