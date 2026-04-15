package cn.pantoria.server.Entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 
 * @TableName attachment
 */
@TableName(value ="attachment")
@Data
public class Attachment {
    /**
     * 
     */
    @TableId(value = "attachment_id", type = IdType.AUTO)
    private Integer attachmentId;

    /**
     * 
     */
    private String attachmentName;

    /**
     * 
     */
    private String attachmentSize;

    /**
     * 
     */
    private String attachmentType;

    /**
     * 
     */
    private String attachmentUrl;

    /**
     * 
     */
    private Integer stageId;

    /**
     * 学生提交文档时对应的学生ID，模板文件为空
     */
    private Integer userId;

    /**
     * 附件分类：TEMPLATE / SUBMISSION
     */
    private String attachmentCategory;

    /**
     * 教师评分
     */
    private Integer reviewScore;

    /**
     * 教师评语
     */
    private String reviewComment;

    /**
     * 教师评审时间
     */
    private Date reviewTime;

    @Override
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        Attachment other = (Attachment) that;
        return (this.getAttachmentId() == null ? other.getAttachmentId() == null : this.getAttachmentId().equals(other.getAttachmentId()))
            && (this.getAttachmentName() == null ? other.getAttachmentName() == null : this.getAttachmentName().equals(other.getAttachmentName()))
            && (this.getAttachmentSize() == null ? other.getAttachmentSize() == null : this.getAttachmentSize().equals(other.getAttachmentSize()))
            && (this.getAttachmentType() == null ? other.getAttachmentType() == null : this.getAttachmentType().equals(other.getAttachmentType()))
            && (this.getAttachmentUrl() == null ? other.getAttachmentUrl() == null : this.getAttachmentUrl().equals(other.getAttachmentUrl()))
            && (this.getStageId() == null ? other.getStageId() == null : this.getStageId().equals(other.getStageId()))
            && (this.getUserId() == null ? other.getUserId() == null : this.getUserId().equals(other.getUserId()))
            && (this.getAttachmentCategory() == null ? other.getAttachmentCategory() == null : this.getAttachmentCategory().equals(other.getAttachmentCategory()))
            && (this.getReviewScore() == null ? other.getReviewScore() == null : this.getReviewScore().equals(other.getReviewScore()))
            && (this.getReviewComment() == null ? other.getReviewComment() == null : this.getReviewComment().equals(other.getReviewComment()))
            && (this.getReviewTime() == null ? other.getReviewTime() == null : this.getReviewTime().equals(other.getReviewTime()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getAttachmentId() == null) ? 0 : getAttachmentId().hashCode());
        result = prime * result + ((getAttachmentName() == null) ? 0 : getAttachmentName().hashCode());
        result = prime * result + ((getAttachmentSize() == null) ? 0 : getAttachmentSize().hashCode());
        result = prime * result + ((getAttachmentType() == null) ? 0 : getAttachmentType().hashCode());
        result = prime * result + ((getAttachmentUrl() == null) ? 0 : getAttachmentUrl().hashCode());
        result = prime * result + ((getStageId() == null) ? 0 : getStageId().hashCode());
        result = prime * result + ((getUserId() == null) ? 0 : getUserId().hashCode());
        result = prime * result + ((getAttachmentCategory() == null) ? 0 : getAttachmentCategory().hashCode());
        result = prime * result + ((getReviewScore() == null) ? 0 : getReviewScore().hashCode());
        result = prime * result + ((getReviewComment() == null) ? 0 : getReviewComment().hashCode());
        result = prime * result + ((getReviewTime() == null) ? 0 : getReviewTime().hashCode());
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", attachmentId=").append(attachmentId);
        sb.append(", attachmentName=").append(attachmentName);
        sb.append(", attachmentSize=").append(attachmentSize);
        sb.append(", attachmentType=").append(attachmentType);
        sb.append(", attachmentUrl=").append(attachmentUrl);
        sb.append(", stageId=").append(stageId);
        sb.append(", userId=").append(userId);
        sb.append(", attachmentCategory=").append(attachmentCategory);
        sb.append(", reviewScore=").append(reviewScore);
        sb.append(", reviewComment=").append(reviewComment);
        sb.append(", reviewTime=").append(reviewTime);
        sb.append("]");
        return sb.toString();
    }
}
