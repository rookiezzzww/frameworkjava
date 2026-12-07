package com.rookie.service.user.domain.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class SysUserListReqDTO implements Serializable {
    /**
     *用户id
     */
    private Long userId;
    /**
     * 手机号
     */
    private String phoneNumber;
    /**
     * 状态
     */
    private String status;
}
