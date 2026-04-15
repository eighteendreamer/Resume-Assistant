package cn.pantoria.server.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 登录请求参数
 */
@Data
@Schema(description = "登录请求参数")
public class LoginRequest {
    
    @Schema(description = "小程序登录code", required = true)
    private String code;
}
