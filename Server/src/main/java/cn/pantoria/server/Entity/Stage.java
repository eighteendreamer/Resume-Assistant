package cn.pantoria.server.Entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 
 * @TableName stage
 */
@TableName(value ="stage")
@Data
public class Stage {
    /**
     * 阶段id
     */
    @TableId(type = IdType.AUTO)
    private Integer stageId;

    /**
     * 阶段名称
     */
    private String stageName;

    /**
     * 开始时间
     */
    private Date stageStarttime;

    /**
     * 结束时间
     */
    private Date stageEndtime;

    /**
     * 是否有文件进行AI评分，1：有，0：无
     */
    private Integer haveFile;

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
        Stage other = (Stage) that;
        return (this.getStageId() == null ? other.getStageId() == null : this.getStageId().equals(other.getStageId()))
            && (this.getStageName() == null ? other.getStageName() == null : this.getStageName().equals(other.getStageName()))
            && (this.getStageStarttime() == null ? other.getStageStarttime() == null : this.getStageStarttime().equals(other.getStageStarttime()))
            && (this.getStageEndtime() == null ? other.getStageEndtime() == null : this.getStageEndtime().equals(other.getStageEndtime()))
            && (this.getHaveFile() == null ? other.getHaveFile() == null : this.getHaveFile().equals(other.getHaveFile()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getStageId() == null) ? 0 : getStageId().hashCode());
        result = prime * result + ((getStageName() == null) ? 0 : getStageName().hashCode());
        result = prime * result + ((getStageStarttime() == null) ? 0 : getStageStarttime().hashCode());
        result = prime * result + ((getStageEndtime() == null) ? 0 : getStageEndtime().hashCode());
        result = prime * result + ((getHaveFile() == null) ? 0 : getHaveFile().hashCode());
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", stageId=").append(stageId);
        sb.append(", stageName=").append(stageName);
        sb.append(", stageStarttime=").append(stageStarttime);
        sb.append(", stageEndtime=").append(stageEndtime);
        sb.append(", haveFile=").append(haveFile);
        sb.append("]");
        return sb.toString();
    }
}