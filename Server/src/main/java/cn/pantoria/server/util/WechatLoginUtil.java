package cn.pantoria.server.util;

import cn.hutool.http.HttpUtil;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 微信登录工具类
 */
@Component
public class WechatLoginUtil {
    
    @Value("${wechat.appid}")
    private String appid;
    
    @Value("${wechat.secret}")
    private String secret;
    
    private static final String JSCODE2SESSION_URL = "https://api.weixin.qq.com/sns/jscode2session";

    /**
     * 通过code获取openid
     * @param code 小程序登录code
     * @return 微信接口返回的JSON对象
     */
    public JSONObject getByOpenid(String code) {
        String url = JSCODE2SESSION_URL + "?appid=" + appid 
                + "&secret=" + secret 
                + "&js_code=" + code 
                + "&grant_type=authorization_code";
        
        String result = HttpUtil.get(url);
        System.out.println("微信接口返回：" + result);
        
        return new JSONObject(result);
    }
}
