package cn.pantoria.server.service.impl;

import cn.pantoria.server.Entity.Teacher;
import cn.pantoria.server.mapper.TeacherMapper;
import cn.pantoria.server.service.TeacherService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class TeacherServiceImpl extends ServiceImpl<TeacherMapper, Teacher> implements TeacherService {
    @Override
    public Teacher getByAccount(String account) {
        return baseMapper.getByAccount(account);
    }
}
