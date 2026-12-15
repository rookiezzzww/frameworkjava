package com.rookie.service.user.service;


import com.rookie.api.appuser.domain.dto.AppUserDTO;
import com.rookie.service.user.domain.dto.SysUserLoginDTO;


/**
 * C端用户服务层接口
 */
public interface IAppUserService {
    /**
     * 根据openId查询用户信息
     * @param openId 用户微信ID
     * @return C端用户DTO
     */

    AppUserDTO findByOpenId(String openId);

    /**
     * 根据微信ID注册用户
     * @param openId 微信ID
     * @return C端用户DTO
     */
    AppUserDTO registerByOpenId(String openId);
}
