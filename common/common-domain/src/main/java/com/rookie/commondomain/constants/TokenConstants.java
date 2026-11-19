package com.rookie.commondomain.constants;
/**
 * token相关常量
 */
public class TokenConstants {
    /**
     * 令牌的秘钥
     */
    public final static String SECRET = "biteabcdefghijklmnopqrstuvwxyz";

    /**
     * 令牌前缀
     */
    public final static String PREFIX = "Bearer ";

    /**
     * 登录token的前缀   缓存的key
     */
    public final static String LOGIN_TOKEN_KEY = "logintoken:";
}
