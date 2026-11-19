package com.rookie.commonsecurity.utils;

import com.rookie.commoncore.utils.ServletUtil;
import com.rookie.commondomain.constants.SecurityConstants;
import com.rookie.commondomain.constants.TokenConstants;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;

/**
 * 安全相关工具类
 */
public class SecurityUtil {
    /**
     * 获取请求token，getToken() 从 HTTP 请求里取出 JWT
     */
    public static String getToken() {
        return getToken(ServletUtil.getRequest());
    }
    /**
     * 根据request获取请求token
     */
    public static String getToken(HttpServletRequest request) {
    // 从header获取token标识
        String token = request.getHeader(SecurityConstants.AUTHENTICATION);
        //如果前端token设置了前缀，则需要剪掉
        return replaceTokenPrefix(token);
    }
    /**
     * 裁剪token前缀
     * @param token 可能有前缀的token
     * @return token信息
     */
    public static String replaceTokenPrefix(String token) {
    // 如果前端设置了令牌前缀，则裁剪掉前缀
        if (StringUtils.isNotEmpty(token) &&
                token.startsWith(TokenConstants.PREFIX)) {
            token = token.replaceFirst(TokenConstants.PREFIX, "");
        }
        return token;
    }
}
