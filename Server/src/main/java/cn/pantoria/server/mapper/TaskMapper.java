package cn.pantoria.server.mapper;

import cn.pantoria.server.Entity.Task;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
* @author 32734
* @description 针对表【task】的数据库操作Mapper
* @createDate 2026-03-25 14:15:44
* @Entity cn.pantoria.server.Entity.Task
*/
@Mapper
public interface TaskMapper extends BaseMapper<Task> {

}




