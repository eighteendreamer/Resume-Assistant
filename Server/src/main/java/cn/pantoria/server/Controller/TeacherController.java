package cn.pantoria.server.Controller;

import cn.pantoria.server.Entity.Attachment;
import cn.pantoria.server.Entity.Teacher;
import cn.pantoria.server.Entity.TeacherStudent;
import cn.pantoria.server.Entity.User;
import cn.pantoria.server.Entity.UserStage;
import cn.pantoria.server.common.Result;
import cn.pantoria.server.dto.ReturnStage;
import cn.pantoria.server.dto.TeacherLoginRequest;
import cn.pantoria.server.dto.TeacherReviewRequest;
import cn.pantoria.server.dto.TeacherStudentRequest;
import cn.pantoria.server.service.AttachmentService;
import cn.pantoria.server.service.MinioService;
import cn.pantoria.server.service.StageService;
import cn.pantoria.server.service.TeacherService;
import cn.pantoria.server.service.TeacherStudentService;
import cn.pantoria.server.service.UserService;
import cn.pantoria.server.service.UserStageService;
import cn.pantoria.server.service.UserTaskService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/teacher")
@Tag(name = "教师端", description = "教师端后台管理接口")
public class TeacherController {

    @Resource
    private TeacherService teacherService;

    @Resource
    private TeacherStudentService teacherStudentService;

    @Resource
    private UserService userService;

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

    @PostMapping("/login")
    public Result<Teacher> login(@RequestBody TeacherLoginRequest request) {
        Teacher teacher = teacherService.getByAccount(request.getTeacherAccount());
        if (teacher == null || !Objects.equals(teacher.getTeacherPassword(), request.getTeacherPassword())) {
            return Result.error(401, "账号或密码错误");
        }
        teacher.setTeacherPassword(null);
        return Result.success("登录成功", teacher);
    }

    @GetMapping("/dashboard/{teacherId}")
    public Result<Map<String, Object>> dashboard(@PathVariable Integer teacherId) {
        Teacher teacher = teacherService.getById(teacherId);
        if (teacher == null) {
            return Result.error("教师不存在");
        }

        List<User> students = listOwnedStudents(teacherId);
        List<Map<String, Object>> studentSummaries = students.stream()
                .map(this::buildStudentSummary)
                .collect(Collectors.toList());

        int totalStudents = studentSummaries.size();
        int pendingReviews = countPendingReviews(teacherId);
        long completedStudents = studentSummaries.stream()
                .filter(item -> Integer.valueOf(100).equals(item.get("progressPercent")))
                .count();
        int avgProgress = totalStudents == 0 ? 0 : (int) Math.round(
                studentSummaries.stream()
                        .mapToInt(item -> (Integer) item.get("progressPercent"))
                        .average()
                        .orElse(0)
        );

        Map<String, Long> stageDistribution = studentSummaries.stream()
                .collect(Collectors.groupingBy(
                        item -> String.valueOf(item.get("currentStageName")),
                        Collectors.counting()
                ));

        QueryWrapper<Attachment> templateWrapper = new QueryWrapper<>();
        templateWrapper.eq("attachment_category", "TEMPLATE");

        Map<String, Object> data = new HashMap<>();
        data.put("teacher", sanitizeTeacher(teacher));
        data.put("totalStudents", totalStudents);
        data.put("completedStudents", completedStudents);
        data.put("avgProgress", avgProgress);
        data.put("pendingReviews", pendingReviews);
        data.put("templateCount", attachmentService.count(templateWrapper));
        data.put("stageDistribution", stageDistribution);
        data.put("recentSubmissions", listReviewItems(teacherId, null, null).stream().limit(6).collect(Collectors.toList()));
        return Result.success(data);
    }

    @GetMapping("/{teacherId}/students")
    public Result<List<Map<String, Object>>> listStudents(@PathVariable Integer teacherId) {
        if (teacherService.getById(teacherId) == null) {
            return Result.error("教师不存在");
        }
        List<Map<String, Object>> students = listOwnedStudents(teacherId).stream()
                .map(this::buildStudentSummary)
                .collect(Collectors.toList());
        return Result.success(students);
    }

    @GetMapping("/{teacherId}/students/{studentId}")
    public Result<Map<String, Object>> studentDetail(@PathVariable Integer teacherId, @PathVariable Integer studentId) {
        if (!teacherStudentService.ownsStudent(teacherId, studentId)) {
            return Result.error("该学生不属于当前教师");
        }
        User student = userService.getById(studentId);
        if (student == null) {
            return Result.error("学生不存在");
        }

        Map<String, Object> data = new HashMap<>();
        data.put("student", student);
        data.put("summary", buildStudentSummary(student));
        data.put("stages", buildStageSnapshots(studentId));
        data.put("submissions", listReviewItems(teacherId, studentId, null));
        return Result.success(data);
    }

    @PostMapping("/students")
    @Transactional(rollbackFor = Exception.class)
    public Result<User> addStudent(@RequestBody TeacherStudentRequest request) {
        Teacher teacher = teacherService.getById(request.getTeacherId());
        if (teacher == null) {
            return Result.error("教师不存在");
        }

        User student = new User();
        student.setUserName(request.getUserName());
        student.setUserAccount(request.getUserAccount());
        student.setUserPassword(request.getUserPassword());
        student.setUserImg(request.getUserImg());
        student.setStageId(request.getStageId() == null ? 1 : request.getStageId());
        student.setAge(request.getAge());
        student.setGender(request.getGender());
        student.setSpecialties(request.getSpecialties());
        student.setHobbies(request.getHobbies());
        userService.save(student);

        TeacherStudent link = new TeacherStudent();
        link.setTeacherId(request.getTeacherId());
        link.setUserId(student.getUserId());
        teacherStudentService.save(link);
        return Result.success("学生新增成功", student);
    }

    @PutMapping("/students/{studentId}")
    public Result<User> updateStudent(@PathVariable Integer studentId, @RequestBody TeacherStudentRequest request) {
        if (!teacherStudentService.ownsStudent(request.getTeacherId(), studentId)) {
            return Result.error("该学生不属于当前教师");
        }
        User student = userService.getById(studentId);
        if (student == null) {
            return Result.error("学生不存在");
        }

        student.setUserName(request.getUserName());
        student.setUserAccount(request.getUserAccount());
        if (request.getUserPassword() != null && !request.getUserPassword().isEmpty()) {
            student.setUserPassword(request.getUserPassword());
        }
        student.setUserImg(request.getUserImg());
        student.setStageId(request.getStageId());
        student.setAge(request.getAge());
        student.setGender(request.getGender());
        student.setSpecialties(request.getSpecialties());
        student.setHobbies(request.getHobbies());
        userService.updateById(student);
        return Result.success("学生信息更新成功", student);
    }

    @DeleteMapping("/{teacherId}/students/{studentId}")
    @Transactional(rollbackFor = Exception.class)
    public Result<String> deleteStudent(@PathVariable Integer teacherId, @PathVariable Integer studentId) {
        if (!teacherStudentService.ownsStudent(teacherId, studentId)) {
            return Result.error("该学生不属于当前教师");
        }

        QueryWrapper<Attachment> attachmentWrapper = new QueryWrapper<>();
        attachmentWrapper.eq("user_id", studentId);
        List<Attachment> submissions = attachmentService.list(attachmentWrapper);
        for (Attachment submission : submissions) {
            deleteAttachmentFileQuietly(submission.getAttachmentUrl());
        }
        attachmentService.remove(attachmentWrapper);

        QueryWrapper<UserStage> userStageWrapper = new QueryWrapper<>();
        userStageWrapper.eq("user_id", studentId);
        userStageService.remove(userStageWrapper);

        QueryWrapper<cn.pantoria.server.Entity.UserTask> userTaskWrapper = new QueryWrapper<>();
        userTaskWrapper.eq("user_id", studentId);
        userTaskService.remove(userTaskWrapper);

        QueryWrapper<TeacherStudent> teacherStudentWrapper = new QueryWrapper<>();
        teacherStudentWrapper.eq("teacher_id", teacherId).eq("user_id", studentId);
        teacherStudentService.remove(teacherStudentWrapper);

        userService.removeById(studentId);
        return Result.success("学生删除成功", null);
    }

    @GetMapping("/{teacherId}/templates")
    public Result<List<Attachment>> listTemplates(@PathVariable Integer teacherId,
                                                  @RequestParam(required = false) Integer stageId) {
        if (teacherService.getById(teacherId) == null) {
            return Result.error("教师不存在");
        }
        QueryWrapper<Attachment> wrapper = new QueryWrapper<>();
        wrapper.eq("attachment_category", "TEMPLATE");
        if (stageId != null) {
            wrapper.eq("stage_id", stageId);
        }
        wrapper.orderByAsc("stage_id").orderByDesc("attachment_id");
        return Result.success(attachmentService.list(wrapper));
    }

    @PostMapping("/templates/upload")
    public Result<Attachment> uploadTemplate(@RequestParam Integer teacherId,
                                             @RequestParam Integer stageId,
                                             @RequestParam("file") MultipartFile file) {
        if (teacherService.getById(teacherId) == null) {
            return Result.error("教师不存在");
        }
        if (file == null || file.isEmpty()) {
            return Result.error("文件不能为空");
        }
        try {
            String fileUrl = minioService.uploadFile(file);
            Attachment attachment = new Attachment();
            attachment.setAttachmentName(file.getOriginalFilename());
            attachment.setAttachmentSize(formatFileSize(file.getSize()));
            attachment.setAttachmentType(file.getContentType());
            attachment.setAttachmentUrl(fileUrl);
            attachment.setStageId(stageId);
            attachment.setAttachmentCategory("TEMPLATE");
            attachmentService.save(attachment);
            return Result.success("模板上传成功", attachment);
        } catch (Exception e) {
            return Result.error("模板上传失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/{teacherId}/templates/{attachmentId}")
    public Result<String> deleteTemplate(@PathVariable Integer teacherId, @PathVariable Integer attachmentId) {
        if (teacherService.getById(teacherId) == null) {
            return Result.error("教师不存在");
        }
        Attachment attachment = attachmentService.getById(attachmentId);
        if (attachment == null || !"TEMPLATE".equalsIgnoreCase(attachment.getAttachmentCategory())) {
            return Result.error("模板不存在");
        }
        deleteAttachmentFileQuietly(attachment.getAttachmentUrl());
        attachmentService.removeById(attachmentId);
        return Result.success("模板删除成功", null);
    }

    @GetMapping("/{teacherId}/reviews")
    public Result<List<Map<String, Object>>> listReviews(@PathVariable Integer teacherId,
                                                         @RequestParam(required = false) Integer studentId,
                                                         @RequestParam(required = false) Integer stageId) {
        if (teacherService.getById(teacherId) == null) {
            return Result.error("教师不存在");
        }
        return Result.success(listReviewItems(teacherId, studentId, stageId));
    }

    @PostMapping("/reviews")
    @Transactional(rollbackFor = Exception.class)
    public Result<Map<String, Object>> reviewSubmission(@RequestBody TeacherReviewRequest request) {
        Attachment attachment = attachmentService.getById(request.getAttachmentId());
        if (attachment == null || !"SUBMISSION".equalsIgnoreCase(attachment.getAttachmentCategory())) {
            return Result.error("提交文档不存在");
        }
        if (!teacherStudentService.ownsStudent(request.getTeacherId(), attachment.getUserId())) {
            return Result.error("该学生不属于当前教师");
        }

        attachment.setReviewScore(request.getScore());
        attachment.setReviewComment(request.getComment());
        attachment.setReviewTime(new Date());
        attachmentService.updateById(attachment);

        QueryWrapper<UserStage> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", attachment.getUserId()).eq("stage_id", attachment.getStageId());
        UserStage userStage = userStageService.getOne(wrapper);
        if (userStage == null) {
            userStage = new UserStage();
            userStage.setUserId(attachment.getUserId());
            userStage.setStageId(attachment.getStageId());
            userStage.setFilePath(attachment.getAttachmentUrl());
            userStage.setScore(request.getScore());
            userStage.setArrangeMessage(request.getComment());
            userStageService.save(userStage);
        } else {
            userStage.setFilePath(attachment.getAttachmentUrl());
            userStage.setScore(request.getScore());
            userStage.setArrangeMessage(request.getComment());
            userStageService.update(userStage, wrapper);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("attachmentId", attachment.getAttachmentId());
        data.put("userId", attachment.getUserId());
        data.put("stageId", attachment.getStageId());
        data.put("score", request.getScore());
        data.put("comment", request.getComment());
        data.put("reviewTime", attachment.getReviewTime());
        return Result.success("评阅完成", data);
    }

    private List<User> listOwnedStudents(Integer teacherId) {
        List<Integer> studentIds = teacherStudentService.listStudentIds(teacherId);
        if (studentIds.isEmpty()) {
            return new ArrayList<>();
        }
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.in("user_id", studentIds).orderByAsc("user_id");
        return userService.list(wrapper);
    }

    private Map<String, Object> buildStudentSummary(User user) {
        List<ReturnStage> stages = stageService.getStageAll(user.getUserId());
        int totalStages = stages.size();
        int completedStages = (int) stages.stream().filter(this::isStageCompleted).count();
        int progressPercent = totalStages == 0 ? 0 : (int) Math.round(completedStages * 100.0 / totalStages);
        String currentStageName = stages.stream()
                .filter(stage -> !isStageCompleted(stage))
                .map(ReturnStage::getStageName)
                .findFirst()
                .orElse("全部完成");
        int submittedCount = (int) stages.stream()
                .filter(stage -> stage.getScore() != null && stage.getScore() > 0)
                .count();
        int averageScore = (int) Math.round(stages.stream()
                .map(ReturnStage::getScore)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0));

        Map<String, Object> data = new HashMap<>();
        data.put("userId", user.getUserId());
        data.put("userName", user.getUserName());
        data.put("userAccount", user.getUserAccount());
        data.put("userImg", user.getUserImg());
        data.put("age", user.getAge());
        data.put("gender", user.getGender());
        data.put("specialties", user.getSpecialties());
        data.put("hobbies", user.getHobbies());
        data.put("stageId", user.getStageId());
        data.put("completedStages", completedStages);
        data.put("totalStages", totalStages);
        data.put("progressPercent", progressPercent);
        data.put("currentStageName", currentStageName);
        data.put("submittedCount", submittedCount);
        data.put("averageScore", averageScore);
        data.put("stages", buildStageSnapshots(stages));
        return data;
    }

    private List<Map<String, Object>> buildStageSnapshots(Integer userId) {
        return buildStageSnapshots(stageService.getStageAll(userId));
    }

    private List<Map<String, Object>> buildStageSnapshots(List<ReturnStage> stages) {
        List<Map<String, Object>> snapshots = new ArrayList<>();
        for (ReturnStage stage : stages) {
            Map<String, Object> item = new HashMap<>();
            item.put("stageId", stage.getStageId());
            item.put("stageName", stage.getStageName());
            item.put("haveFile", stage.getHaveFile());
            item.put("score", stage.getScore());
            item.put("arrangeMessage", stage.getArrangeMessage());
            item.put("progress", stage.getProgress());
            item.put("completedCount", stage.getCompletedCount());
            item.put("totalCount", stage.getTotalCount());
            item.put("completed", isStageCompleted(stage));
            snapshots.add(item);
        }
        return snapshots;
    }

    private boolean isStageCompleted(ReturnStage stage) {
        if (stage.getTasks() == null || stage.getTasks().isEmpty()) {
            return stage.getHaveFile() != null && stage.getHaveFile() == 1
                    ? stage.getScore() != null && stage.getScore() > 0
                    : true;
        }
        boolean allTasksCompleted = stage.getTasks().stream()
                .allMatch(task -> task.getCompleted() != null && task.getCompleted());
        if (stage.getHaveFile() != null && stage.getHaveFile() == 1) {
            return allTasksCompleted && stage.getScore() != null && stage.getScore() > 0;
        }
        return allTasksCompleted;
    }

    private int countPendingReviews(Integer teacherId) {
        return (int) listReviewItems(teacherId, null, null).stream()
                .filter(item -> {
                    Integer score = (Integer) item.get("reviewScore");
                    return score == null || score <= 0;
                })
                .count();
    }

    private List<Map<String, Object>> listReviewItems(Integer teacherId, Integer studentId, Integer stageId) {
        List<Integer> ownedStudentIds = teacherStudentService.listStudentIds(teacherId);
        if (ownedStudentIds.isEmpty()) {
            return new ArrayList<>();
        }
        if (studentId != null && !ownedStudentIds.contains(studentId)) {
            return new ArrayList<>();
        }

        QueryWrapper<Attachment> wrapper = new QueryWrapper<>();
        wrapper.eq("attachment_category", "SUBMISSION");
        wrapper.in("user_id", studentId != null ? List.of(studentId) : ownedStudentIds);
        if (stageId != null) {
            wrapper.eq("stage_id", stageId);
        }
        wrapper.orderByDesc("attachment_id");
        List<Attachment> attachments = attachmentService.list(wrapper);
        if (attachments.isEmpty()) {
            return new ArrayList<>();
        }

        Map<Integer, User> userMap = userService.listByIds(
                        attachments.stream().map(Attachment::getUserId).collect(Collectors.toSet()))
                .stream()
                .collect(Collectors.toMap(User::getUserId, item -> item));

        Map<Integer, String> stageNameMap = stageService.list().stream()
                .collect(Collectors.toMap(stage -> stage.getStageId(), stage -> stage.getStageName()));

        List<Map<String, Object>> items = new ArrayList<>();
        for (Attachment attachment : attachments) {
            User student = userMap.get(attachment.getUserId());
            if (student == null) {
                continue;
            }
            QueryWrapper<UserStage> userStageWrapper = new QueryWrapper<>();
            userStageWrapper.eq("user_id", attachment.getUserId()).eq("stage_id", attachment.getStageId());
            UserStage userStage = userStageService.getOne(userStageWrapper);

            Map<String, Object> item = new HashMap<>();
            item.put("attachmentId", attachment.getAttachmentId());
            item.put("attachmentName", attachment.getAttachmentName());
            item.put("attachmentUrl", attachment.getAttachmentUrl());
            item.put("attachmentSize", attachment.getAttachmentSize());
            item.put("attachmentType", attachment.getAttachmentType());
            item.put("stageId", attachment.getStageId());
            item.put("stageName", stageNameMap.getOrDefault(attachment.getStageId(), "未知阶段"));
            item.put("userId", student.getUserId());
            item.put("studentName", student.getUserName());
            item.put("studentAvatar", student.getUserImg());
            item.put("reviewScore", attachment.getReviewScore() != null ? attachment.getReviewScore() : (userStage != null ? userStage.getScore() : null));
            item.put("reviewComment", attachment.getReviewComment() != null ? attachment.getReviewComment() : (userStage != null ? userStage.getArrangeMessage() : null));
            item.put("reviewTime", attachment.getReviewTime());
            item.put("filePath", userStage != null ? userStage.getFilePath() : attachment.getAttachmentUrl());
            items.add(item);
        }

        items.sort(Comparator.comparing(item -> (Integer) item.get("attachmentId"), Comparator.reverseOrder()));
        return items;
    }

    private Teacher sanitizeTeacher(Teacher teacher) {
        teacher.setTeacherPassword(null);
        return teacher;
    }

    private void deleteAttachmentFileQuietly(String attachmentUrl) {
        try {
            String objectName = minioService.extractObjectNameFromUrl(attachmentUrl);
            if (objectName != null && attachmentUrl != null && attachmentUrl.startsWith("http")) {
                minioService.deleteFile(objectName);
            }
        } catch (Exception ignored) {
        }
    }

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
