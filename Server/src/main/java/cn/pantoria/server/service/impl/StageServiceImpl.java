package cn.pantoria.server.service.impl;

import cn.pantoria.server.dto.ReturnStage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.pantoria.server.Entity.Stage;
import cn.pantoria.server.service.StageService;
import cn.pantoria.server.mapper.StageMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author 32734
* @description 针对表【stage】的数据库操作Service实现
* @createDate 2026-03-25 14:15:44
*/
@Service
public class StageServiceImpl extends ServiceImpl<StageMapper, Stage>
    implements StageService{

    @Resource
    private StageMapper stageMapper;

    @Override
    public List<ReturnStage> getStageAll(Integer userId) {
        // 调用Mapper层的多表关联查询
        List<ReturnStage> stages = stageMapper.selectStageAll(userId);
        
        // 计算每个阶段的任务完成进度
        for (ReturnStage stage : stages) {
            if (stage.getTasks() != null && !stage.getTasks().isEmpty()) {
                int totalCount = stage.getTasks().size();
                long completedCount = stage.getTasks().stream()
                        .filter(task -> task.getCompleted() != null && task.getCompleted())
                        .count();
                
                stage.setTotalCount(totalCount);
                stage.setCompletedCount((int) completedCount);
                stage.setProgress(completedCount + "/" + totalCount);
            } else {
                stage.setTotalCount(0);
                stage.setCompletedCount(0);
                stage.setProgress("0/0");
            }
        }
        
        return stages;
    }
}




