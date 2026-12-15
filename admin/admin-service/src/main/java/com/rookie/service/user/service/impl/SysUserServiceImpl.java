package com.rookie.service.user.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.rookie.commoncore.utils.AESUtil;
import com.rookie.commoncore.utils.VerifyUtil;
import com.rookie.commondomain.domain.ResultCode;
import com.rookie.commondomain.exception.ServiceException;
import com.rookie.commonsecurity.domain.dto.LoginUserDTO;
import com.rookie.commonsecurity.domain.dto.TokenDTO;
import com.rookie.commonsecurity.service.TokenService;
import com.rookie.service.config.service.ISysDictionaryService;
import com.rookie.service.user.domain.dto.PasswordLoginDTO;
import com.rookie.service.user.domain.dto.SysUserDTO;
import com.rookie.service.user.domain.dto.SysUserListReqDTO;
import com.rookie.service.user.domain.dto.SysUserLoginDTO;
import com.rookie.service.user.entity.SysUser;
import com.rookie.service.user.mapper.SysUserMapper;
import com.rookie.service.user.service.ISysUserService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SysUserServiceImpl implements ISysUserService {
    @Autowired
    private TokenService tokenService;
    /**
     * 用户Mapper引用
     */
    @Autowired
    private SysUserMapper sysUserMapper;
    /**
     * 字典服务引用
     */
    @Autowired
    private ISysDictionaryService sysDictionaryService;
    /**
     * B端用户账户密码登录
     *
     * @param passwordLoginDTO 用户登录DTO
     * @return tokenDTO token信息
     */
    public TokenDTO login(PasswordLoginDTO passwordLoginDTO) {
        // LoginUserDTO 结构为了维护登录用户生命周期
        // 因此登录完成后会设置用户信息、token、⽣命周期等属性
        LoginUserDTO loginUserDTO = new LoginUserDTO();
        // 1、校验⼿机号
        if (!VerifyUtil.checkPhone(passwordLoginDTO.getPhone())) {
            throw new ServiceException("手机号格式错误，请确认后重新登录", ResultCode.INVALID_PARA.getCode());
        }
        SysUser sysUser = sysUserMapper.selectByPhoneNumber(AESUtil.encryptHex(passwordLoginDTO.getPhone()));
        if (null == sysUser) {
            throw new ServiceException("账号不存在，请确认后重新登录", ResultCode.INVALID_PARA.getCode());
        }
        // 2、校验密码，客户端加密并提交 → 后端解密得到原密码 → 算 SHA-256 → 和数据库里的值比较。
        // 先解密，再加密（aes）：为了不让其明⽂传输。需要前后端约定密钥
        String password = AESUtil.decryptHex(passwordLoginDTO.getPassword());
        if (StringUtils.isEmpty(password)) {
            throw new ServiceException("密码为空，请确认后重新登录", ResultCode.INVALID_PARA.getCode());
        }
        String passwordEncrypt = DigestUtil.sha256Hex(password);
        if (!passwordEncrypt.equals(sysUser.getPassword())) {
            throw new ServiceException("密码错误，请确认后重新登录", ResultCode.INVALID_PARA.getCode());
        }
        // 3、校验⽤⼾状态
        if ("disable".equalsIgnoreCase(sysUser.getStatus())) {
            throw new ServiceException(ResultCode.USER_DISABLE);
        }
        // 4、设置登录信息
        loginUserDTO.setUserId(sysUser.getId());
        loginUserDTO.setUserName(sysUser.getNickName());
        loginUserDTO.setUserFrom("sys");
        // 该⽅法会设置⽤⼾token、⽣命周期，并返回 Token
        return tokenService.createToken(loginUserDTO);
    }
    /**
     * 新增与编辑接口的实现方法
     * @param sysUserDTO B端用户信息DTO
     * @return 用户ID
     */
    @Override
    public Long addOrEdit(SysUserDTO sysUserDTO) {
        // 1 创建一个空的SysUser对象
        SysUser sysUser = new SysUser();

        // 2 先处理新增的逻辑
        if (sysUserDTO.getUserId() == null) {
            // 3 先校验手机号
            if (!VerifyUtil.checkPhone(sysUserDTO.getPhoneNumber())) {
                throw new ServiceException("手机格式错误", ResultCode.INVALID_PARA.getCode());
            }
            // 4 校验密码
            if (StringUtils.isEmpty(sysUserDTO.getPassword()) || !sysUserDTO.checkPassword()) {
                throw new ServiceException("密码校验失败", ResultCode.INVALID_PARA.getCode());
            }
            // 5 手机号唯一性判断
            SysUser existSysUser = sysUserMapper.selectByPhoneNumber(AESUtil.encryptHex(sysUserDTO.getPhoneNumber()));
            if (existSysUser != null) {
                throw new ServiceException("手机号已经被占用", ResultCode.INVALID_PARA.getCode());
            }
            // 6 判断身份信息
            if (StringUtils.isEmpty(sysUserDTO.getIdentity()) || sysDictionaryService.getDicDataByKey(sysUserDTO.getIdentity()) == null) {
                throw new ServiceException("用户身份错误", ResultCode.INVALID_PARA.getCode());
            }
            // 7 判断完成后，执行新增用户逻辑
            sysUser.setPhoneNumber(AESUtil.encryptHex(sysUserDTO.getPhoneNumber()));
            sysUser.setPassword(DigestUtil.sha256Hex(sysUserDTO.getPassword()));
            sysUser.setIdentity(sysUserDTO.getIdentity());
        }
        sysUser.setId(sysUserDTO.getUserId());
        sysUser.setNickName(sysUserDTO.getNickName());
        // 8 判断用户状态
        if (sysDictionaryService.getDicDataByKey(sysUserDTO.getStatus()) == null) {
            throw new ServiceException("用户状态错误", ResultCode.INVALID_PARA.getCode());
        }
        sysUser.setStatus(sysUserDTO.getStatus());
        sysUser.setRemark(sysUserDTO.getRemark());
        sysUserMapper.insertOrUpdate(sysUser);

        // 9 踢人：编辑为禁用时，顺便让用户下线
        if (sysUserDTO.getUserId() != null && sysUserDTO.getStatus().equals("disable")) {
            tokenService.delLoginUser(sysUserDTO.getUserId(), "sys");
        }
        return sysUser.getId();
    }

    /**
     * 查询B端用户
     * @param sysUserListReqDTO 用户查询DTO
     * @return B用户列表
     */
    @Override
    public List<SysUserDTO> getUserList(SysUserListReqDTO sysUserListReqDTO) {
        // 1 先构建查询对象
        SysUser searchSysUser = new SysUser();
        searchSysUser.setId(sysUserListReqDTO.getUserId());
        searchSysUser.setStatus(sysUserListReqDTO.getStatus());
        searchSysUser.setPhoneNumber(AESUtil.encryptHex(sysUserListReqDTO.getPhoneNumber()));

        // 2 执行查询SQL
        List<SysUser> sysUserList = sysUserMapper.selectList(searchSysUser);

        // 3 对查询结果封装转换
        return sysUserList.stream()
                .map(sysUser -> {
                    SysUserDTO sysUserDTO = new SysUserDTO();
                    sysUserDTO.setUserId(sysUser.getId());
                    sysUserDTO.setPhoneNumber(AESUtil.decryptHex(sysUser.getPhoneNumber()));
                    sysUserDTO.setNickName(sysUser.getNickName());
                    sysUserDTO.setIdentity(sysUser.getIdentity());
                    sysUserDTO.setStatus(sysUser.getStatus());
                    sysUserDTO.setRemark(sysUser.getRemark());
                    return sysUserDTO;
                })
                .collect(Collectors.toList());
    }

    /**
     * 获取B端登录用户信息
     * @return B端用户信息DTO
     */
    @Override
    public SysUserLoginDTO getLoginUser() {
        // 1 获取当前登录用户
        LoginUserDTO loginUserDTO = tokenService.getLoginUser();
        // 2 对象判断
        if (loginUserDTO == null || loginUserDTO.getUserId() == null) {
            throw new ServiceException("用户令牌有误", ResultCode.INVALID_PARA.getCode());
        }
        // 3 查询mysql
        SysUser sysUser = sysUserMapper.selectById(loginUserDTO.getUserId());
        if (sysUser == null) {
            throw new ServiceException("用户不存在", ResultCode.INVALID_PARA.getCode());
        }
        // 4 封装结果
        SysUserLoginDTO sysUserLoginDTO = new SysUserLoginDTO();
        BeanUtils.copyProperties(loginUserDTO, sysUserLoginDTO);
        BeanUtils.copyProperties(sysUser, sysUserLoginDTO);
        return sysUserLoginDTO;
    }

}
