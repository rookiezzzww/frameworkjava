package com.rookie.service.user.controller;

import com.rookie.commondomain.domain.R;
import com.rookie.commondomain.domain.vo.TokenVO;
import com.rookie.commonsecurity.domain.dto.TokenDTO;
import com.rookie.service.user.domain.dto.PasswordLoginDTO;
import com.rookie.service.user.domain.dto.SysUserDTO;
import com.rookie.service.user.domain.dto.SysUserListReqDTO;
import com.rookie.service.user.domain.vo.SysUserLoginVO;
import com.rookie.service.user.domain.vo.SysUserVO;
import com.rookie.service.user.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * B端用户服务控制器类
 */
@RestController
@RequestMapping("/sys_user")
public class SysUserController {
    @Autowired
    private ISysUserService sysUserService;
    /**
     * ⼿机号、密码登录
     */
    @PostMapping("/login/password")
    public R<TokenVO> login(@Validated @RequestBody PasswordLoginDTO loginDTO)
    {
        // ⽤⼾登录，获取登录token
        TokenDTO tokenDTO = sysUserService.login(loginDTO);
        return R.ok(tokenDTO.convertToVo());
    }

    /**
     * 添加或编辑用户
     * @param sysUserDTO
     * @return
     */
    @PostMapping("/add_edit")
    public R<Long> addOrEditUser(@RequestBody SysUserDTO sysUserDTO) {
        return R.ok(sysUserService.addOrEdit(sysUserDTO));
    }

    /**
     * 查询用户列表
     * sysUserDTOS                      // ① 源数据：List<SysUserDTO>
     *     .stream()                    // ② 把 List 变成 Stream（流），进入"流水线"模式
     *     .map(SysUserDTO::convertToVO) // ③ 对每个元素做转换（map是一对一），DTO → VO
     *     .collect(Collectors.toList()) // ④ 把流里的结果重新收集成 List
     */
    @PostMapping("/list")
    public R<List<SysUserVO>> getUserList(@RequestBody SysUserListReqDTO sysUserListReqDTO) {
        List<SysUserDTO> sysUserDTOS = sysUserService.getUserList(sysUserListReqDTO);
        return R.ok(sysUserDTOS.stream()
                .map(SysUserDTO::convertToVO)
                .collect(Collectors.toList()));
    }

    /**
     * 获取当前登录用户信息
     * @return
     */
    @GetMapping("/login_info/get")
    public R<SysUserLoginVO> getLoginUser() {
        return R.ok(sysUserService.getLoginUser().convertToVO());
    }
}
