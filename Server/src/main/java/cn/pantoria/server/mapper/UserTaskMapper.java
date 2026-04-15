package cn.pantoria.server.mapper;

import cn.pantoria.server.Entity.UserTask;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
* @author 32734
* @description 针对表【user_task】的数据库操作Mapper
* @createDate 2026-03-25 14:15:44
* @Entity cn.pantoria.server.Entity.UserTask
*/
@Mapper
public interface UserTaskMapper extends BaseMapper<UserTask> {

}




