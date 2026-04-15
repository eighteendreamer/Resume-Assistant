package cn.pantoria.server.dto;

import lombok.Data;

@Data
public class TeacherReviewRequest {
    private Integer teacherId;

    private Integer attachmentId;

    private Integer score;

    private String comment;
}
