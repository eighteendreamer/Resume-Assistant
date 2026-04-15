package cn.pantoria.server.Entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@TableName(value = "teacher")
@Data
public class Teacher {
    @TableId(value = "teacher_id", type = IdType.AUTO)
    private Integer teacherId;

    private String teacherName;

    private String teacherAccount;

    private String teacherPassword;

    private String teacherTitle;

    private String teacherCollege;

    private String teacherPhone;

    private String role;
}
