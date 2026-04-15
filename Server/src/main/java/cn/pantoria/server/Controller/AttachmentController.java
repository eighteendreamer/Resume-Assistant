package cn.pantoria.server.Controller;

import cn.pantoria.server.Entity.Attachment;
import cn.pantoria.server.service.AttachmentService;
import cn.pantoria.server.service.MinioService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/attachment")
@Tag(name = "附件管理", description = "附件上传与管理接口")
public class AttachmentController {
    @Resource
    private AttachmentService attachmentService;

    @Resource
    private MinioService minioService;

    @GetMapping("/list")
    public List<Attachment> list() {
        return attachmentService.list();
    }

    @GetMapping("/get/{id}")
    public Attachment getById(@PathVariable Integer id) {
        return attachmentService.getById(id);
    }

    @GetMapping("/listByStage/{stageId}")
    public List<Attachment> listByStage(@PathVariable Integer stageId) {
        return attachmentService.list(new QueryWrapper<Attachment>().eq("stage_id", stageId));
    }

    @Operation(summary = "上传文件到 MinIO（支持多文件）")
    @PostMapping("/upload")
    public List<Attachment> upload(@RequestParam("file") MultipartFile[] files,
                                   @RequestParam(value = "stageId", required = false) Integer stageId) throws Exception {
        List<Attachment> result = new java.util.ArrayList<>();
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) continue;

            String fileUrl = minioService.uploadFile(file);

            Attachment attachment = new Attachment();
            attachment.setAttachmentName(file.getOriginalFilename());
            attachment.setAttachmentSize(formatFileSize(file.getSize()));
            attachment.setAttachmentType(file.getContentType());
            attachment.setAttachmentUrl(fileUrl);
            attachment.setStageId(stageId);
            attachment.setAttachmentCategory("TEMPLATE");

            attachmentService.save(attachment);
            result.add(attachment);
        }
        return result;
    }

    @PutMapping("/update")
    public boolean update(@RequestBody Attachment attachment) {
        return attachmentService.updateById(attachment);
    }

    @DeleteMapping("/delete/{id}")
    public boolean delete(@PathVariable Integer id) {
        Attachment attachment = attachmentService.getById(id);
        if (attachment != null && attachment.getAttachmentUrl() != null) {
            try {
                String objectName = minioService.extractObjectNameFromUrl(attachment.getAttachmentUrl());
                if (objectName != null) {
                    minioService.deleteFile(objectName);
                }
            } catch (Exception e) {
                // MinIO 删除失败不阻断数据库删除
            }
        }
        return attachmentService.removeById(id);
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
