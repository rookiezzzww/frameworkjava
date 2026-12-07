package com.rookie.service.user;

import com.rookie.commoncore.utils.AESUtil;
import com.rookie.service.user.domain.dto.PasswordLoginDTO;
import com.rookie.service.user.domain.dto.SysUserDTO;
import com.rookie.service.user.service.ISysUserService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
public class SysUserControllerTest {
    @Resource
    private ISysUserService sysUserService;
    @Test
//    @Transactional
    void login() {
        SysUserDTO sysUserDTO = new SysUserDTO();
        sysUserDTO.setNickName("rookiezwh");
        sysUserDTO.setIdentity("platform_admin");
        sysUserDTO.setPhoneNumber("18348380349");
        sysUserDTO.setPassword("123456");
        sysUserDTO.setStatus("enable");
        // 添加用户
        sysUserService.addOrEdit(sysUserDTO);
//        // 登录
        PasswordLoginDTO passwordLoginDTO = new PasswordLoginDTO();
        passwordLoginDTO.setPhone(sysUserDTO.getPhoneNumber());
        passwordLoginDTO.setPassword(AESUtil.encryptHex(sysUserDTO.getPassword()));
        Assertions.assertTrue(sysUserService.login(passwordLoginDTO) != null);
    }
}
