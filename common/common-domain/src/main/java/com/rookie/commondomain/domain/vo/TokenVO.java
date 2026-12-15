package com.rookie.commondomain.domain.vo;

import lombok.Data;

/**
 * 登录响应VO，存放token信息
 */
@Data
public class TokenVO {

    /**
     * 访问令牌
     */
    private String accessToken;

    /**
     * 过期时间
     */
    private Long expires;
}