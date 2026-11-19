package com.rookie.api.config.feign;

import com.rookie.api.config.domain.dto.ArgumentDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 参数管理Feign客户端
 */
@FeignClient(contextId ="argumentFeignClient" ,value = "bite-admin",path = "/argument")
public interface ArgumentFeignClient {
    /**
     * 根据⼀个参数键获取⼀个参数对象
     */
    @PostMapping("/key")
    ArgumentDTO getByConfigKey(@RequestBody String configKey);

    /**
     * 根据多个参数键获取多个参数对象
     */
    List<ArgumentDTO> getByConfigKeys(@RequestBody List<String> configKeys);
}
