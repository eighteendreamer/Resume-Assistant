package cn.pantoria.server.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * @BelongsProject: Server
 * @BelongsPackage: cn.pantoria.server.Controller
 * @Author: 程序员Eighteen
 * @CreateTime: 2026-03-04  16:49
 * @Description: 微信小程序第一个controller
 * @Version: 1.0
 */

@RestController  // 标识这是一个REST接口控制器，返回JSON/文本而非页面
@RequestMapping("/api")  // 所有接口的统一前缀
public class HelloController {

    /**
     * 基础问候接口
     * 访问地址：http://localhost:8032/api/hello
     */
    @GetMapping("/hello")  // GET请求方式，接口路径为/hello
    public String hello() {
        return "Hello, Spring Boot! 环境搭建成功！";
    }

    /**
     * 系统信息接口
     * 返回JSON格式数据
     * 访问地址：http://localhost:8032/api/info
     */
    @GetMapping("/info")  // GET请求方式，接口路径为/info
    public Map<String, Object> info() {
        Map<String, Object> data = new HashMap<>();
        data.put("project", "SpringBoot实验1");
        data.put("version", "1.0");
        data.put("author", "程序员Eighteen");  // 可替换为自己的姓名
        data.put("serverTime", LocalDateTime.now());  // 获取服务器当前时间
        data.put("status", "运行正常");
        return data;
    }
}

