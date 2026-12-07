package com.rookie.service.user.mapper;



import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rookie.service.user.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 处理sys_user表
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
    /**
     * 根据手机号查询用户
     * @param phoneNumber
     * @return
     */
    SysUser selectByPhoneNumber(@Param("phoneNumber") String phoneNumber);

    /**
     * 根据用户信息查询用户列表
     * @param sysUser
     * @return
     */
    List<SysUser> selectList(SysUser sysUser);
}
