package cn.pantoria.server.service.impl;

import cn.pantoria.server.Entity.TeacherStudent;
import cn.pantoria.server.mapper.TeacherStudentMapper;
import cn.pantoria.server.service.TeacherStudentService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TeacherStudentServiceImpl extends ServiceImpl<TeacherStudentMapper, TeacherStudent> implements TeacherStudentService {
    @Override
    public boolean ownsStudent(Integer teacherId, Integer userId) {
        if (teacherId == null || userId == null) {
            return false;
        }
        QueryWrapper<TeacherStudent> wrapper = new QueryWrapper<>();
        wrapper.eq("teacher_id", teacherId).eq("user_id", userId);
        return this.count(wrapper) > 0;
    }

    @Override
    public List<Integer> listStudentIds(Integer teacherId) {
        if (teacherId == null) {
            return Collections.emptyList();
        }
        QueryWrapper<TeacherStudent> wrapper = new QueryWrapper<>();
        wrapper.eq("teacher_id", teacherId);
        return this.list(wrapper).stream()
                .map(TeacherStudent::getUserId)
                .collect(Collectors.toList());
    }
}
