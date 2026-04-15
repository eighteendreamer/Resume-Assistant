package cn.pantoria.server.service;

import cn.pantoria.server.Entity.TeacherStudent;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface TeacherStudentService extends IService<TeacherStudent> {
    boolean ownsStudent(Integer teacherId, Integer userId);

    List<Integer> listStudentIds(Integer teacherId);
}
