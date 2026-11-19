package com.rookie.service.config.domain.controller;

import com.rookie.api.config.domain.dto.ArgumentAddReqDTO;
import com.rookie.api.config.domain.dto.ArgumentDTO;
import com.rookie.api.config.domain.dto.ArgumentEditReqDTO;
import com.rookie.api.config.domain.dto.ArgumentListReqDTO;
import com.rookie.api.config.domain.vo.ArgumentVO;
import com.rookie.api.config.feign.ArgumentFeignClient;
import com.rookie.commondomain.domain.R;
import com.rookie.commondomain.domain.vo.BasePageVO;
import com.rookie.service.config.service.ISysArgumentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Slf4j
@RequestMapping("/argument")
public class ArgumentController implements ArgumentFeignClient {
    @Autowired
    private ISysArgumentService sysArgumentService;

    /**
     * 添加参数
     */
    @PostMapping("/add")
    public R<Long> add(@RequestBody ArgumentAddReqDTO argumentAddReqDTO) {
        return R.ok(sysArgumentService.add(argumentAddReqDTO));
    }

    /**
     * 查询参数
     */
    @GetMapping("/list")
    public R<BasePageVO<ArgumentVO>> list(@RequestBody @Validated ArgumentListReqDTO argumentListReqDTO) {
        return R.ok(sysArgumentService.list(argumentListReqDTO));
    }

    /**
     * 编辑参数
     */
    @PostMapping("/edit")
    public R<Long> edit(@RequestBody ArgumentEditReqDTO argumentEditReqDTO) {
        return R.ok(sysArgumentService.edit(argumentEditReqDTO));
    }

    /**
     * 通过参数键获取参数
     */
    @Override
    public ArgumentDTO getByConfigKey(String configKey) {
        return sysArgumentService.getByConfigKey(configKey);
    }
    /**
     * 通过参数键列表获取参数
     */
    @Override
    public List<ArgumentDTO> getByConfigKeys(@RequestBody List<String> configKeys) {
        return sysArgumentService.getByConfigKeys(configKeys);
    }
}
