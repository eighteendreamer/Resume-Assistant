package cn.pantoria.server.mapper;

import cn.pantoria.server.Entity.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
* @author 32734
* @description 针对表【user】的数据库操作Mapper
* @createDate 2026-03-25 14:15:44
* @Entity cn.pantoria.server.Entity.User
*/
@Mapper
public interface UserMapper extends BaseMapper<User> {
    
    /**
     * 根据openid查询用户
     * @param openId 微信openid
     * @return 用户信息
     */
    @Select("SELECT * FROM user WHERE openid = #{openId}")
    User getByOpenid(@Param("openId") String openId);
}




