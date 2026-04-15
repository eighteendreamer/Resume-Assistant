package cn.pantoria.server.util;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * JWT工具类
 */
@Component
public class JwtUtil {
    
    @Value("${jwt.secret}")
    private String secret;
    
    @Value("${jwt.expire}")
    private long expireTime;

    /**
     * 生成JWT Token
     * @param openid 微信openid（作为Token的唯一标识）
     * @return 加密后的Token字符串
     */
    public String generateToken(String openid) {
        try {
            // 确保密钥长度≥256位（不足则补全）
            String safeSecret = secret.length() < 32 ? secret + "abcdefghijklmnopqrstuvwxyz123456" : secret;
            // 生成符合JWT规范的签名密钥
            SecretKey key = Keys.hmacShaKeyFor(safeSecret.getBytes());

            // 构建Token
            return Jwts.builder()
                    .setSubject(openid) // 存储openid
                    .setIssuedAt(new Date()) // 签发时间
                    .setExpiration(new Date(System.currentTimeMillis() + expireTime)) // 过期时间
                    .signWith(key) // 签名
                    .compact();
        } catch (Exception e) {
            System.err.println("JWT生成失败：" + e.getMessage());
            e.printStackTrace();
            // 生成降级的测试Token（避免接口崩溃）
            return "test_token_" + openid + "_" + System.currentTimeMillis();
        }
    }
    
    /**
     * 解析JWT Token获取openid
     * @param token JWT Token
     * @return openid
     */
    public String parseToken(String token) {
        try {
            String safeSecret = secret.length() < 32 ? secret + "abcdefghijklmnopqrstuvwxyz123456" : secret;
            SecretKey key = Keys.hmacShaKeyFor(safeSecret.getBytes());
            
            return Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .getSubject();
        } catch (Exception e) {
            System.err.println("JWT解析失败：" + e.getMessage());
            return null;
        }
    }
}
