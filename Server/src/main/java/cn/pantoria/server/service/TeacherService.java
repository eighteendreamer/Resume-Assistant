package cn.pantoria.server.service;

import cn.pantoria.server.Entity.Teacher;
import com.baomidou.mybatisplus.extension.service.IService;

public interface TeacherService extends IService<Teacher> {
    Teacher getByAccount(String account);
}
