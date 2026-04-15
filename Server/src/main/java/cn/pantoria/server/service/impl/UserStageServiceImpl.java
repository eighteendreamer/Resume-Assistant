package cn.pantoria.server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.pantoria.server.Entity.UserStage;
import cn.pantoria.server.service.UserStageService;
import cn.pantoria.server.mapper.UserStageMapper;
import org.springframework.stereotype.Service;

/**
* @author 32734
* @description 针对表【user_stage】的数据库操作Service实现
* @createDate 2026-03-25 14:15:44
*/
@Service
public class UserStageServiceImpl extends ServiceImpl<UserStageMapper, UserStage>
    implements UserStageService{

}




