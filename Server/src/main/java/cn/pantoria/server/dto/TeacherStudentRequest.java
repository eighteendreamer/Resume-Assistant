package cn.pantoria.server.dto;

import lombok.Data;

@Data
public class TeacherStudentRequest {
    private Integer teacherId;

    private String userName;

    private String userAccount;

    private String userPassword;

    private String userImg;

    private Integer stageId;

    private Integer age;

    private String gender;

    private String specialties;

    private String hobbies;
}
