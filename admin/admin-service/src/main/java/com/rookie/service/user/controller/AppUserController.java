package com.rookie.service.user.controller;

import com.rookie.api.appuser.domain.dto.AppUserDTO;
import com.rookie.api.appuser.domain.vo.AppUserVo;
import com.rookie.api.appuser.feign.AppUserFeignClient;
import com.rookie.commondomain.domain.R;
import com.rookie.service.user.service.IAppUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/app_user")
public class AppUserController implements AppUserFeignClient {

    @Autowired
    private IAppUserService appUserService;

    /**
     * 根据openId查询用户信息
     * @param openId 用户微信ID
     * @return C端用户VO
     */
    @Override
    public R<AppUserVo> findByOpenId(@RequestParam String openId) {
        AppUserDTO appUserDTO = appUserService.findByOpenId(openId);
        return null == appUserDTO ? R.ok():R.ok(appUserDTO.convertToVO());
    }

    @Override
    public R<AppUserVo> registerByOpenId(@RequestParam String openId) {
        return R.ok(appUserService.registerByOpenId(openId).convertToVO());
    }
}
