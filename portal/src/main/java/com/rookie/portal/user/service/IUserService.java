package com.rookie.portal.user.service;

import com.rookie.api.appuser.domain.dto.UserEditReqDTO;
import com.rookie.commonsecurity.domain.dto.TokenDTO;
import com.rookie.portal.user.entity.dto.LoginDTO;
import com.rookie.portal.user.entity.dto.UserDTO;

/**
 * 门户用户服务接口
 */
public interface IUserService {
    TokenDTO login(LoginDTO loginDTO);

    String sendCode(String phone);

    void edit(UserEditReqDTO userEditReqDTO);

    UserDTO getLoginUser();

    void logout();
}