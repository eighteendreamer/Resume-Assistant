package cn.pantoria.server;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("cn.pantoria.server.mapper")
public class ServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ServerApplication.class, args);
        System.out.println("=".repeat(60));
        System.out.println("启动成功");
        System.out.println("文档地址：http://localhost:8032/swagger-ui/index.html");
        System.out.println("=".repeat(60));
    }

}
