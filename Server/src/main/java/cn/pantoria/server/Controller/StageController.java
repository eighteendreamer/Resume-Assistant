package cn.pantoria.server.Controller;

import cn.pantoria.server.Entity.Attachment;
import cn.pantoria.server.Entity.Stage;
import cn.pantoria.server.Entity.UserStage;
import cn.pantoria.server.common.Result;
import cn.pantoria.server.dto.ReturnStage;
import cn.pantoria.server.service.*;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@RestController
@RequestMapping("/stage")
@Tag(name = "阶段管理", description = "阶段信息查询、文件上传、AI批阅等接口")
public class StageController {
    @Resource
    private StageService stageService;
    
    @Resource
    private AttachmentService attachmentService;
    
    @Resource
    private UserStageService userStageService;
    
    @Resource
    private UserTaskService userTaskService;
    
    @Resource
    private MinioService minioService;
    
    @Resource
    private AiEvaluationService aiEvaluationService;

    @GetMapping("/list")
    public List<Stage> list() {
        return stageService.list();
    }

    @GetMapping("/get/{id}")
    public Stage getById(@PathVariable Integer id) {
        return stageService.getById(id);
    }

    @PostMapping("/add")
    public boolean add(@RequestBody Stage stage) {
        return stageService.save(stage);
    }

    @PutMapping("/update")
    public boolean update(@RequestBody Stage stage) {
        return stageService.updateById(stage);
    }

    @DeleteMapping("/delete/{id}")
    public boolean delete(@PathVariable Integer id) {
        return stageService.removeById(id);
    }
    
    /**
     * 获取用户的阶段信息（包含任务、附件、完成进度）
     */
    @Operation(summary = "获取用户阶段信息", description = "查询用户的所有阶段，包含任务列表、附件列表、完成进度等")
    @GetMapping("/getStage")
    public Result<List<ReturnStage>> getStage(
            @Parameter(description = "用户ID") @RequestParam Integer userId) {
        try {
            List<ReturnStage> stages = stageService.getStageAll(userId);
            return Result.success(stages);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("查询阶段信息失败：" + e.getMessage());
        }
    }
    
    /**
     * 文件上传接口（MinIO存储）
     */
    @Operation(summary = "上传附件", description = "上传文件到MinIO，并保存附件记录")
    @PostMapping("/upload")
    @Transactional(rollbackFor = Exception.class)
    public Result<Attachment> upload(
            @Parameter(description = "上传的文件") @RequestParam("file") MultipartFile file,
            @Parameter(description = "阶段ID") @RequestParam(required = false) Integer stageId,
            @Parameter(description = "用户ID") @RequestParam(required = false) Integer userId) {
        
        if (file == null || file.isEmpty()) {
            return Result.error("文件不能为空");
        }
        
        try {
            // 上传文件到MinIO
            String fileUrl = minioService.uploadFile(file);
            
            // 保存附件记录到数据库
            Attachment attachment = new Attachment();
            attachment.setAttachmentName(file.getOriginalFilename());
            attachment.setAttachmentUrl(fileUrl);
            attachment.setAttachmentSize(formatFileSize(file.getSize()));
            attachment.setAttachmentType(file.getContentType());
            attachment.setStageId(stageId);
            attachment.setUserId(userId);
            attachment.setAttachmentCategory(userId != null ? "SUBMISSION" : "TEMPLATE");
            attachmentService.save(attachment);

            if (userId != null && stageId != null) {
                QueryWrapper<UserStage> userStageWrapper = new QueryWrapper<>();
                userStageWrapper.eq("user_id", userId).eq("stage_id", stageId);
                UserStage userStage = userStageService.getOne(userStageWrapper);
                if (userStage == null) {
                    userStage = new UserStage();
                    userStage.setUserId(userId);
                    userStage.setStageId(stageId);
                    userStage.setFilePath(fileUrl);
                    userStageService.save(userStage);
                } else {
                    userStage.setFilePath(fileUrl);
                    userStageService.update(userStage, userStageWrapper);
                }
            }
            
            // 如果提供了userId和stageId，触发AI批阅
            if (userId != null && stageId != null) {
                evaluateAttachment(userId, stageId, file.getOriginalFilename(), fileUrl);
            }
            
            return Result.success("文件上传成功", attachment);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }
    
    /**
     * AI批阅接口（模拟实现）
     */
    @Operation(summary = "AI批阅", description = "对上传的附件进行AI批阅，生成评分和评语")
    @PostMapping("/evaluate")
    @Transactional(rollbackFor = Exception.class)
    public Result<Map<String, Object>> evaluate(
            @Parameter(description = "用户ID") @RequestParam Integer userId,
            @Parameter(description = "阶段ID") @RequestParam Integer stageId,
            @Parameter(description = "附件名称") @RequestParam String attachmentName,
            @Parameter(description = "附件URL") @RequestParam String attachmentUrl) {
        
        try {
            // 调用AI评阅服务
            cn.pantoria.server.service.AiEvaluationService.EvaluationResult result = 
                    aiEvaluationService.evaluate(attachmentName, attachmentUrl);
            
            int score = result.getScore();
            String arrangeMessage = result.getComment();
            
            // 如果是模拟评分，添加提示
            if (!result.isFromAi()) {
                arrangeMessage = "[模拟评分] " + arrangeMessage;
            }
            
            // 更新或插入user_stage表
            QueryWrapper<UserStage> wrapper = new QueryWrapper<>();
            wrapper.eq("user_id", userId).eq("stage_id", stageId);
            UserStage userStage = userStageService.getOne(wrapper);
            
            if (userStage == null) {
                userStage = new UserStage();
                userStage.setUserId(userId);
                userStage.setStageId(stageId);
                userStage.setScore(score);
                userStage.setArrangeMessage(arrangeMessage);
                userStageService.save(userStage);
            } else {
                userStage.setScore(score);
                userStage.setArrangeMessage(arrangeMessage);
                userStageService.update(userStage, wrapper);
            }
            
            // 返回评分结果给前端
            Map<String, Object> data = new HashMap<>();
            data.put("score", score);
            data.put("comment", arrangeMessage);
            data.put("fromAi", result.isFromAi());
            
            return Result.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("批阅失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新任务完成状态
     */
    @Operation(summary = "更新任务完成状态", description = "更新用户任务的完成状态")
    @PostMapping("/updateCompleted")
    @Transactional(rollbackFor = Exception.class)
    public Result<String> updateCompleted(@RequestBody cn.pantoria.server.dto.UpdateCompletedRequest request) {
        
        try {
            // 调用Service层更新任务状态
            boolean success = userTaskService.updateCompleted(
                request.getTaskId(), 
                request.getUserId(), 
                request.getCompleted()
            );
            
            if (success) {
                return Result.success("任务状态更新成功", null);
            } else {
                return Result.error("任务状态更新失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("任务状态更新失败：" + e.getMessage());
        }
    }
    
    /**
     * 执行AI批阅的内部方法
     */
    private void evaluateAttachment(Integer userId, Integer stageId, String attachmentName, String attachmentUrl) {
        // 调用AI评阅服务
        cn.pantoria.server.service.AiEvaluationService.EvaluationResult result = 
                aiEvaluationService.evaluate(attachmentName, attachmentUrl);
        
        int score = result.getScore();
        String arrangeMessage = result.getComment();
        
        // 如果是模拟评分，添加提示
        if (!result.isFromAi()) {
            arrangeMessage = "[模拟评分] " + arrangeMessage;
        }
        
        // 更新或插入user_stage表（手动实现，因为该表没有主键）
        QueryWrapper<UserStage> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId).eq("stage_id", stageId);
        UserStage userStage = userStageService.getOne(wrapper);
        
        if (userStage == null) {
            // 插入新记录
            userStage = new UserStage();
            userStage.setUserId(userId);
            userStage.setStageId(stageId);
            userStage.setScore(score);
            userStage.setArrangeMessage(arrangeMessage);
            userStage.setFilePath(attachmentUrl);
            userStageService.save(userStage);
        } else {
            // 更新现有记录
            userStage.setScore(score);
            userStage.setArrangeMessage(arrangeMessage);
            userStage.setFilePath(attachmentUrl);
            userStageService.update(userStage, wrapper);
        }
    }
    
    /**
     * 格式化文件大小
     */
    private String formatFileSize(long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.2f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", size / (1024.0 * 1024));
        } else {
            return String.format("%.2f GB", size / (1024.0 * 1024 * 1024));
        }
    }
}
