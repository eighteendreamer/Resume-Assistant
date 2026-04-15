package cn.pantoria.server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.pantoria.server.Entity.User;
import cn.pantoria.server.service.UserService;
import cn.pantoria.server.mapper.UserMapper;
import org.springframework.stereotype.Service;

/**
* @author 32734
* @description 针对表【user】的数据库操作Service实现
* @createDate 2026-03-25 14:15:44
*/
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User>
    implements UserService{

    @Override
    public User getByOpenid(String openId) {
        return baseMapper.getByOpenid(openId);
    }
}




