package com.rookie.service.user.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rookie.service.user.entity.AppUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 操作app_user表的mapper
 */
@Mapper
public interface AppUserMapper extends BaseMapper<AppUser> {
    /**
     * 根据openId查询用户信息
     * @param openId 用户微信ID
     * @return C端用户
     */
    AppUser selectByOpenId(@Param("openId") String openId);


}
