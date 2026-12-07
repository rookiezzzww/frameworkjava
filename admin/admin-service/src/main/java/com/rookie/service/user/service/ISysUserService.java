package com.rookie.service.user.service;

import com.rookie.commonsecurity.domain.dto.TokenDTO;
import com.rookie.service.user.domain.dto.PasswordLoginDTO;
import com.rookie.service.user.domain.dto.SysUserDTO;

public interface ISysUserService {
    /**
     * 管理员密码登录
     *
     * @param loginDTO
     * @return
     */
    TokenDTO login(PasswordLoginDTO loginDTO);

    Long addOrEdit(SysUserDTO sysUserDTO);
}
