package com.rookie.portal.user.controller;

import com.rookie.api.appuser.domain.dto.UserEditReqDTO;
import com.rookie.commondomain.domain.R;
import com.rookie.commondomain.domain.vo.TokenVO;
import com.rookie.commonsecurity.domain.dto.TokenDTO;
import com.rookie.portal.user.entity.dto.CodeLoginDTO;
import com.rookie.portal.user.entity.dto.WechatLoginDTO;
import com.rookie.portal.user.entity.vo.UserVo;
import com.rookie.portal.user.service.IUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/user")
@RestController
@Slf4j
public class UserController {


    @Autowired
    private IUserService userService;

    /**
     * 微信登录
     * @param wechatLoginDTO 微信登录信息
     * @return token信息
     */
    @PostMapping("/login/wechat")
    public R<TokenVO> login(@Validated @RequestBody WechatLoginDTO wechatLoginDTO) {
        TokenDTO tokenDTO = userService.login(wechatLoginDTO);
        return R.ok(tokenDTO.convertToVo());
    }
    /**
     * 发送短信验证码
     * @param phone 手机号
     * @return 验证码
     */
    @GetMapping("/send_code")
    public R<String> sendCode(String phone) {
        return R.ok(userService.sendCode(phone));
    }

    /**
     * 验证码登录
     * @param codeLoginDTO 验证码登录信息
     * @return token信息VO
     */
    @PostMapping("/login/code")
    public R<TokenVO> login(@RequestBody @Validated CodeLoginDTO codeLoginDTO) {
        return R.ok(userService.login(codeLoginDTO).convertToVo());
    }

    /**
     * 修改用户信息
     * @param userEditReqDTO C端用户编辑DTO
     * @return void
     */
    @PostMapping("/edit")
    public R<Void> edit(@RequestBody @Validated UserEditReqDTO userEditReqDTO) {
        userService.edit(userEditReqDTO);
        return R.ok();
    }

    /**
     * 获取用户登录信息
     * @return 用户信息VO
     */
    @GetMapping("/login_info/get")
    public R<UserVo> getLoginUser() {
        return R.ok(userService.getLoginUser().convertToVO());
    }

    /**
     * 退出登录
     * @return void
     */
    @DeleteMapping("/logout")
    R<Void> logout() {
        userService.logout();
        return R.ok();
    }
}
