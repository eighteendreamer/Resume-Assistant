package cn.pantoria.server.Controller;

import cn.pantoria.server.Entity.User;
import cn.pantoria.server.common.Result;
import cn.pantoria.server.dto.LoginRequest;
import cn.pantoria.server.service.MinioService;
import cn.pantoria.server.service.UserService;
import cn.pantoria.server.util.JwtUtil;
import cn.pantoria.server.util.WechatLoginUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.json.JSONObject;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 用户管理Controller
 */
@RestController
@RequestMapping("/user")
@Tag(name = "用户管理", description = "用户信息管理、微信登录等接口")
public class UserController {
    
    @Resource
    private UserService userService;
    
    @Resource
    private WechatLoginUtil wechatLoginUtil;
    
    @Resource
    private JwtUtil jwtUtil;
    
    @Resource
    private MinioService minioService;

    @GetMapping("/list")
    public List<User> list() {
        return userService.list();
    }

    @GetMapping("/get/{id}")
    public User getById(@PathVariable Integer id) {
        return userService.getById(id);
    }

    @PostMapping("/add")
    public boolean add(@RequestBody User user) {
        return userService.save(user);
    }

    @PutMapping("/update")
    public boolean update(@RequestBody User user) {
        return userService.updateById(user);
    }

    @DeleteMapping("/delete/{id}")
    public boolean delete(@PathVariable Integer id) {
        return userService.removeById(id);
    }
    
    /**
     * 小程序登录接口
     * @param loginRequest 登录请求参数（包含code）
     * @return 登录结果（含Token）
     */
    @Operation(summary = "微信小程序登录", description = "通过微信code获取openid并生成JWT Token")
    @PostMapping("/login")
    public Result<String> login(@RequestBody LoginRequest loginRequest) {
        try {
            // 1. 获取code并校验
            String code = loginRequest.getCode();
            if (code == null || code.isEmpty()) {
                return Result.error("code不能为空");
            }

            // 2. 调用微信接口获取openid
            JSONObject wxResult = wechatLoginUtil.getByOpenid(code);
            
            // 检查是否有错误
            if (wxResult.has("errcode")) {
                int errcode = wxResult.getInt("errcode");
                String errmsg = wxResult.optString("errmsg", "未知错误");
                System.err.println("微信接口返回错误：errcode=" + errcode + ", errmsg=" + errmsg);
                return Result.error("微信登录失败：" + errmsg);
            }
            
            String openid = wxResult.optString("openid");
            if (openid == null || openid.isEmpty()) {
                return Result.error("获取openid失败");
            }
            
            System.out.println("获取到openid：" + openid);

            // 3. 查询或创建用户（可选，根据业务需求调整）
            User user = userService.getByOpenid(openid);
            if (user == null) {
                // 首次登录，创建新用户
                user = new User();
                user.setOpenid(openid);
                user.setUserName("微信用户_" + openid.substring(0, 8));
                userService.save(user);
                System.out.println("创建新用户：" + user.getUserId());
            } else {
                System.out.println("用户已存在：" + user.getUserId());
            }

            // 4. 生成JWT token
            String token = jwtUtil.generateToken(openid);
            return Result.success(token);
            
        } catch (Exception e) {
            System.err.println("【登录接口500错误原因】：" + e.getMessage());
            e.printStackTrace();
            return Result.error("登录失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取当前登录用户信息
     * @param token JWT Token
     * @return 用户信息
     */
    @Operation(summary = "获取当前用户信息", description = "通过Token获取当前登录用户的详细信息")
    @GetMapping("/info")
    public Result<User> getUserInfo(@Parameter(description = "JWT Token") @RequestHeader("Authorization") String token) {
        try {
            // 解析token获取openid
            String openid = jwtUtil.parseToken(token);
            if (openid == null) {
                return Result.error("Token无效或已过期");
            }
            
            // 查询用户信息
            User user = userService.getByOpenid(openid);
            if (user == null) {
                return Result.error("用户不存在");
            }
            
            // 清除敏感信息
            user.setUserPassword(null);
            
            return Result.success(user);
        } catch (Exception e) {
            System.err.println("获取用户信息失败：" + e.getMessage());
            e.printStackTrace();
            return Result.error("获取用户信息失败：" + e.getMessage());
        }
    }
    
    /**
     * 上传用户头像
     * @param token JWT Token
     * @param file 头像文件
     * @return 头像URL
     */
    @Operation(summary = "上传用户头像", description = "上传头像到MinIO并更新用户信息")
    @PostMapping("/uploadAvatar")
    public Result<String> uploadAvatar(
            @Parameter(description = "JWT Token") @RequestHeader("Authorization") String token,
            @Parameter(description = "头像文件") @RequestParam("file") MultipartFile file) {
        
        if (file == null || file.isEmpty()) {
            return Result.error("文件不能为空");
        }
        
        try {
            // 解析token获取openid
            String openid = jwtUtil.parseToken(token);
            if (openid == null) {
                return Result.error("Token无效或已过期");
            }
            
            // 查询用户信息
            User user = userService.getByOpenid(openid);
            if (user == null) {
                return Result.error("用户不存在");
            }
            
            // 验证文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return Result.error("只能上传图片文件");
            }
            
            // 上传文件到MinIO
            String avatarUrl = minioService.uploadFile(file);
            
            // 更新用户头像
            user.setUserImg(avatarUrl);
            userService.updateById(user);
            
            return Result.success("头像上传成功", avatarUrl);
        } catch (Exception e) {
            System.err.println("头像上传失败：" + e.getMessage());
            e.printStackTrace();
            return Result.error("头像上传失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新用户资料
     * @param token JWT Token
     * @param user 用户信息（包含age, gender, specialties, hobbies等）
     * @return 更新结果
     */
    @Operation(summary = "更新用户资料", description = "更新用户的个人资料信息")
    @PutMapping("/updateProfile")
    public Result<String> updateProfile(
            @Parameter(description = "JWT Token") @RequestHeader("Authorization") String token,
            @RequestBody User user) {
        
        try {
            // 解析token获取openid
            String openid = jwtUtil.parseToken(token);
            if (openid == null) {
                return Result.error("Token无效或已过期");
            }
            
            // 查询用户信息
            User existingUser = userService.getByOpenid(openid);
            if (existingUser == null) {
                return Result.error("用户不存在");
            }
            
            // 只更新允许修改的字段
            if (user.getUserName() != null) {
                existingUser.setUserName(user.getUserName());
            }
            if (user.getAge() != null) {
                existingUser.setAge(user.getAge());
            }
            if (user.getGender() != null) {
                existingUser.setGender(user.getGender());
            }
            if (user.getSpecialties() != null) {
                existingUser.setSpecialties(user.getSpecialties());
            }
            if (user.getHobbies() != null) {
                existingUser.setHobbies(user.getHobbies());
            }
            
            // 更新用户信息
            userService.updateById(existingUser);
            
            return Result.success("资料更新成功", null);
        } catch (Exception e) {
            System.err.println("资料更新失败：" + e.getMessage());
            e.printStackTrace();
            return Result.error("资料更新失败：" + e.getMessage());
        }
    }
}
