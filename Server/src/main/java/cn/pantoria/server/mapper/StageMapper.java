package cn.pantoria.server.mapper;

import cn.pantoria.server.Entity.Stage;
import cn.pantoria.server.dto.ReturnStage;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author 32734
* @description 针对表【stage】的数据库操作Mapper
* @createDate 2026-03-25 14:15:44
* @Entity cn.pantoria.server.Entity.Stage
*/
@Mapper
public interface StageMapper extends BaseMapper<Stage> {

    /**
     * 查询用户的所有阶段信息（包含任务、附件、完成状态）
     * @param userId 用户ID
     * @return 阶段列表
     */
    List<ReturnStage> selectStageAll(@Param("userId") Integer userId);
}




