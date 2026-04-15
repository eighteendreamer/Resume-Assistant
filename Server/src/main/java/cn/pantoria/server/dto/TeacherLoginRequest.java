package cn.pantoria.server.dto;

import lombok.Data;

@Data
public class TeacherLoginRequest {
    private String teacherAccount;

    private String teacherPassword;
}
