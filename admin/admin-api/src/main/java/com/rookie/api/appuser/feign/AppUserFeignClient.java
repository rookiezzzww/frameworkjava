package com.rookie.api.appuser.feign;


import com.rookie.api.appuser.domain.vo.AppUserVo;
import com.rookie.commondomain.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * C端用户数据操作远程调用
 */
@FeignClient(contextId = "appUserFeignClient", value = "bite-admin", path = "/app_user")
public interface AppUserFeignClient {
    /**
     * 根据openId查询用户信息
     *
     * @param openId 用户微信ID
     * @return C端用户VO
     */
    @GetMapping("/open_id_find")
    R<AppUserVo> findByOpenId(@RequestParam String openId);
    /**
     * 微信注册
     * @param openId 用户微信ID
     * @return C端用户VO
     */
    @GetMapping("/register/openid")
    R<AppUserVo> registerByOpenId(@RequestParam String openId);
}
