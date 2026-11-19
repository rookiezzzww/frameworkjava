package com.rookie.commonsecurity.service;

import com.rookie.commoncore.utils.ServletUtil;
import com.rookie.commondomain.constants.CacheConstants;
import com.rookie.commondomain.constants.SecurityConstants;
import com.rookie.commondomain.constants.TokenConstants;
import com.rookie.commonredis.service.RedisService;
import com.rookie.commonsecurity.domain.dto.LoginUserDTO;
import com.rookie.commonsecurity.domain.dto.TokenDTO;
import com.rookie.commonsecurity.utils.JwtUtil;
import com.rookie.commonsecurity.utils.SecurityUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * token服务类
 */
@Component
public class TokenService {
    /*
     *
     * 比如登录时生成了一个 UUID（简写为 abc-123），后端会把它写进 JWT，
     * 同时把 LoginUserDTO 存到 Redis 的 logintoken:abc-123 下。前端下次请求时：
     * Authorization: Bearer <JWT>
     *     ↓ SecurityUtil.getToken(request)
     * <JWT>
     *     ↓ JwtUtil.getUserKey(jwt)
     * abc-123
     *     ↓ TokenService.getTokenKey(userKey)
     * logintoken:abc-123
     *     ↓ 查 Redis
     * LoginUserDTO
     */

    /**
     * 毫秒
     */
    private final static long MILLIS_SECOND = 1000;

    /**
     * 分钟
     */
    private final static long MILLIS_MINUTE = 60 * MILLIS_SECOND;

    /**
     * 过期时间
     */
    private final static Long EXPIRE_TIME = CacheConstants.EXPIRATION;

    /**
     * token的KEY前缀
     */
    private final static String ACCESS_TOKEN = TokenConstants.LOGIN_TOKEN_KEY;

    /**
     * 120分钟
     */
    private final static Long MILLIS_MINUTE_TEN = CacheConstants.REFRESH_TIME * MILLIS_MINUTE;

    /**
     * 引用redis服务
     */
    @Autowired
    private RedisService redisService;

    /**
     * 创建token
     * @param loginUserDTO 登录信息
     * @return token信息
     */
    public TokenDTO createToken(LoginUserDTO loginUserDTO) {
        // 1 随机产生用户标识
        String token = UUID.randomUUID().toString();
        loginUserDTO.setToken(token);
        //顺便刷新用户信息：即把用户写进redis，包括用户的基本信息以及过期时间等
        refreshToken(loginUserDTO);
        // 2 生成原始数据声明,用于生成JWT token
        Map<String, Object> claimsMap = new HashMap<>();
        claimsMap.put(SecurityConstants.USER_KEY, token);
        claimsMap.put(SecurityConstants.USER_ID, loginUserDTO.getUserId());
        claimsMap.put(SecurityConstants.USERNAME, loginUserDTO.getUserName());
        claimsMap.put(SecurityConstants.USER_FROM, loginUserDTO.getUserFrom());
        // 3 生成TokenDTO
        TokenDTO tokenDTO = new TokenDTO();
        tokenDTO.setAccessToken(JwtUtil.createToken(claimsMap));
        tokenDTO.setExpires(EXPIRE_TIME);
        return tokenDTO;
    }

    /**
     * 根据令牌获取用户信息
     * @param token 令牌
     * @return 用户信息
     */
    public LoginUserDTO getLoginUser(String token) {
        // 1 初始化用户信息
        LoginUserDTO user = null;
        // 2 解析令牌获取用户信息
        try {
            if (StringUtils.isNotEmpty(token)) {
                //获取比如 abc-123，即用户的UUID
                String userKey = JwtUtil.getUserKey(token);
                //在redis里查logintoken:abc-123，并且返回LoginUserDTO类型
                user = redisService.getCacheObject(getTokenKey(userKey), LoginUserDTO.class);
                return user;
            }
        } catch (Exception e) {
        }
        // 3 返回user
        return user;
    }

    /**
     * 根据请求来获取用户信息
     * @param request 请求
     * @return 用户信息
     */
    public LoginUserDTO getLoginUser(HttpServletRequest request) {
        //获取请求头中的JWT，因为SecurityUtil.getToken本身就把前缀Bearer去掉了
        String token = SecurityUtil.getToken(request);
        //把JWT传给getLoginUser(token)方法，获取用户UUID，如abc-123
        return getLoginUser(token);
    }

    /**
     * 不传参数获取用户信息
     * @return 用户信息
     */
    public LoginUserDTO getLoginUser() {
        return getLoginUser(ServletUtil.getRequest());
    }

    /**
     * 根据JWT令牌删除用户登录态，即从redis里删除用户信息
     * @param token 令牌
     */
    public void delLoginUser(String token) {
        if (StringUtils.isNotEmpty(token)) {
            String useKey = JwtUtil.getUserKey(token);
            redisService.deleteObject(getTokenKey(useKey));
        }
    }

    /**
     * 允许超管删除别人的登录状态
     * 比如管理员禁用了某个用户，就可以调用它，让这个用户在该端的手机、电脑都退出登录。
     * @param userId 用户ID
     * @param userFrom 用户来源
     */
    public void delLoginUser(Long userId, String userFrom) {
        if (userId == null) return;
        // 遍历redis里面的key删除
        Collection<String> tokenKeys = redisService.keys(ACCESS_TOKEN + "*");
        for (String tokenKey : tokenKeys) {
            LoginUserDTO user = redisService.getCacheObject(tokenKey, LoginUserDTO.class);
            if (user != null && user.getUserId().equals(userId) && user.getUserFrom().equals(userFrom)) {
                redisService.deleteObject(tokenKey);
            }
        }
    }

    /**
     * 做登录续期   不到120分钟  自动刷新下
     * 只要用户一直有请求触发续期，而且每次都赶在过期前，这次登录就可以一直保持
     * @param loginUserDTO 用户信息
     */
    public void verifyToken(LoginUserDTO loginUserDTO) {
        long expireTime = loginUserDTO.getExpireTime();
        long currentTime = System.currentTimeMillis();
        if (expireTime - currentTime <= MILLIS_MINUTE_TEN) {
            refreshToken(loginUserDTO);
        }
    }

    /**
     * 设置用户身份信息，允许登录
     * @param loginUserDTO 用户信息
     */
    public void setLoginUser(LoginUserDTO loginUserDTO) {
        if (loginUserDTO != null && StringUtils.isNotEmpty(loginUserDTO.getToken())) {
            refreshToken(loginUserDTO);
        }
    }

    /**
     * 缓存用户信息设置令牌有效期
     * @param loginUserDTO 用户信息
     */
    public void refreshToken(LoginUserDTO loginUserDTO) {
        loginUserDTO.setLoginTime(System.currentTimeMillis());
        loginUserDTO.setExpireTime(loginUserDTO.getLoginTime() + EXPIRE_TIME * MILLIS_MINUTE);
        // 根据随机产生用户标识生成key
        String userKey = getTokenKey(loginUserDTO.getToken());
        // 生成loginUserDTO缓存
        redisService.setCacheObject(userKey, loginUserDTO, EXPIRE_TIME, TimeUnit.MINUTES);
    }

    /**
     * 传进去的是JWTUtil里解析出来的UUID，返回的是存在redis里面的key
     * @param token token
     * @return tokenKey
     */
    public String getTokenKey(String token) {
        return ACCESS_TOKEN + token;
    }
}

