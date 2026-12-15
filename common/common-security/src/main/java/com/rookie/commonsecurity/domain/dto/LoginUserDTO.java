package com.rookie.commonsecurity.domain.dto;

import lombok.Data;

/**
 * 用户信息上下文:为什么放在security模块?⬇️
 * `LoginUserDTO` 的字段（`token`、`loginTime`、`expireTime`）本质上是**登录态的生命周期数据**，它存在的唯一目的就是 “被 JSON 序列化后存进 `logintoken:<uuid>`，之后被反序列化回来做续期判断”。
 * 这套逻辑全部在 `common-security` 里闭环，业务代码碰不到它，前端更看不到它。
 */
@Data
public class LoginUserDTO {

    /**
     * 用户标识
     */
    private String token;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户来源
     */
    private String userFrom;

    /**
     * 用户名
     */
    private String userName;

    /**
     * 登录时间
     */
    private Long loginTime;

    /**
     * 过期时间
     */
    private Long expireTime;
}