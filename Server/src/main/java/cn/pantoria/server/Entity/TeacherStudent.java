package cn.pantoria.server.Entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@TableName(value = "teacher_student")
@Data
public class TeacherStudent {
    private Integer teacherId;

    private Integer userId;
}
