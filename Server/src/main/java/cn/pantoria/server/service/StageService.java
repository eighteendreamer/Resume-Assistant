package cn.pantoria.server.service;

import cn.pantoria.server.Entity.Stage;
import cn.pantoria.server.dto.ReturnStage;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author 32734
* @description 针对表【stage】的数据库操作Service
* @createDate 2026-03-25 14:15:44
*/
public interface StageService extends IService<Stage> {

    /**
     * 获取用户的所有阶段信息（包含任务、附件、完成进度）
     * @param userId 用户ID
     * @return 阶段列表
     */
    List<ReturnStage> getStageAll(Integer userId);
}
