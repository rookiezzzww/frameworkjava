package com.rookie.service.config.service;

import com.rookie.api.config.domain.dto.ArgumentAddReqDTO;
import com.rookie.api.config.domain.dto.ArgumentDTO;
import com.rookie.api.config.domain.dto.ArgumentEditReqDTO;
import com.rookie.api.config.domain.dto.ArgumentListReqDTO;
import com.rookie.api.config.domain.vo.ArgumentVO;
import com.rookie.commondomain.domain.vo.BasePageVO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 参数管理服务接口
 */
public interface ISysArgumentService {
    /**
     * 添加参数
     */
    Long add(ArgumentAddReqDTO argumentAddReqDTO);

    /**
     * 查询参数
     */
    BasePageVO<ArgumentVO> list(ArgumentListReqDTO argumentListReqDTO);
    /**
     * 编辑参数
     */
    Long edit(ArgumentEditReqDTO argumentEditReqDTO);

    /**
     * 通过参数键获取参数
     */
    ArgumentDTO getByConfigKey(String configKey);
    /**
     * 通过参数键列表获取参数
     */
    List<ArgumentDTO> getByConfigKeys(List<String> configKeys);
}
