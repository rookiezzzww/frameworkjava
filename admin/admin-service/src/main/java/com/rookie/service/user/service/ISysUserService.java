package com.rookie.service.user.service;

import com.rookie.commonsecurity.domain.dto.TokenDTO;
import com.rookie.service.user.domain.dto.PasswordLoginDTO;
import com.rookie.service.user.domain.dto.SysUserDTO;
import com.rookie.service.user.domain.dto.SysUserListReqDTO;
import com.rookie.service.user.domain.dto.SysUserLoginDTO;

import java.util.List;

public interface ISysUserService {
    /**
     * 管理员密码登录
     *
     * @param loginDTO
     * @return
     */
    TokenDTO login(PasswordLoginDTO loginDTO);

    Long addOrEdit(SysUserDTO sysUserDTO);

    /**
     * 查询⽤⼾列表
     *
     * @param sysUserListReqDTO
     * @return
     */
    List<SysUserDTO> getUserList(SysUserListReqDTO sysUserListReqDTO);

    /**
     * 获取管理员登录信息
     * @return
     */
    SysUserLoginDTO getLoginUser();
}
