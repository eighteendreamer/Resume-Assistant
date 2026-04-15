package cn.pantoria.server.service;

import cn.pantoria.server.Entity.User;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author 32734
* @description 针对表【user】的数据库操作Service
* @createDate 2026-03-25 14:15:44
*/
public interface UserService extends IService<User> {
    
    /**
     * 根据openid查询用户
     * @param openId 微信openid
     * @return 用户信息
     */
    User getByOpenid(String openId);
}
