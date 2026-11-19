package com.rookie.service.config.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rookie.api.config.domain.dto.ArgumentAddReqDTO;
import com.rookie.api.config.domain.dto.ArgumentDTO;
import com.rookie.api.config.domain.dto.ArgumentEditReqDTO;
import com.rookie.api.config.domain.dto.ArgumentListReqDTO;
import com.rookie.api.config.domain.vo.ArgumentVO;
import com.rookie.commondomain.domain.ResultCode;
import com.rookie.commondomain.domain.vo.BasePageVO;
import com.rookie.commondomain.exception.ServiceException;
import com.rookie.service.config.domain.entity.SysArgument;
import com.rookie.service.config.mapper.SysArgumentMapper;
import com.rookie.service.config.service.ISysArgumentService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class SysArgumentServiceImpl implements ISysArgumentService {

    @Autowired
    private SysArgumentMapper sysArgumentMapper;


    @Override
    public Long add(ArgumentAddReqDTO argumentAddReqDTO) {
        // 1 查询数据库已有数据
        SysArgument sysArgument = sysArgumentMapper.selectOne(new LambdaQueryWrapper<SysArgument>()
                .eq(SysArgument::getConfigKey, argumentAddReqDTO.getConfigKey())
                .or()
                .eq(SysArgument::getName, argumentAddReqDTO.getName())
        );
        // 2 判断查到的结果，存在抛异常 不存在直接新增
        if (sysArgument != null) {
            throw new ServiceException("参数已存在");
        }
        sysArgument = new SysArgument();
        sysArgument.setName(argumentAddReqDTO.getName());
        sysArgument.setConfigKey(argumentAddReqDTO.getConfigKey());
        sysArgument.setValue(argumentAddReqDTO.getValue());
        if (StringUtils.isNotBlank(argumentAddReqDTO.getRemark())) {
            sysArgument.setRemark(argumentAddReqDTO.getRemark());
        }
        sysArgumentMapper.insert(sysArgument);
        // 3 返回结果
        return sysArgument.getId();

    }

    /**
     * 查询参数
     */
    @Override
    public BasePageVO<ArgumentVO> list(ArgumentListReqDTO argumentListReqDTO) {
        BasePageVO<ArgumentVO> result = new BasePageVO<>();
        LambdaQueryWrapper<SysArgument> queryWrapper = new LambdaQueryWrapper<>();
        //根据参数条件构造查询条件
        if (StringUtils.isNotBlank(argumentListReqDTO.getConfigKey())) {
            queryWrapper.eq(SysArgument::getConfigKey, argumentListReqDTO.getConfigKey());
        }
        if (StringUtils.isNotBlank(argumentListReqDTO.getName())) {
            queryWrapper.likeRight(SysArgument::getName, argumentListReqDTO.getName());
        }
        //设置返回体参数
        Page<SysArgument> page = sysArgumentMapper.selectPage(new Page<>(argumentListReqDTO.getPageNo().longValue(), argumentListReqDTO.getPageSize().longValue()), queryWrapper);
        result.setTotals(Integer.parseInt(String.valueOf(page.getTotal())));
        System.out.println(page.getTotal());
        result.setTotalPages(Integer.parseInt(String.valueOf(page.getPages())));
        System.out.println(page.getPages());
        List<ArgumentVO> list = new ArrayList<>();
        for (SysArgument sysArgument : page.getRecords()) {
            ArgumentVO argumentVo = new ArgumentVO();
            BeanUtils.copyProperties(sysArgument, argumentVo);
            list.add(argumentVo);
        }
        result.setList(list);
        return result;
        }

    /**
     * 编辑参数
     */
    @Override
    public Long edit(ArgumentEditReqDTO argumentEditReqDTO) {
        SysArgument sysArgument = sysArgumentMapper.selectOne(new LambdaQueryWrapper<SysArgument>()
                .eq(SysArgument::getConfigKey, argumentEditReqDTO.getConfigKey()));
        if (sysArgument == null) {
            throw new ServiceException("参数不存在", ResultCode.INVALID_PARA.getCode());
        }
        sysArgument.setName(argumentEditReqDTO.getName());
        sysArgument.setValue(argumentEditReqDTO.getValue());
        sysArgument.setRemark(argumentEditReqDTO.getRemark());
        sysArgumentMapper.updateById(sysArgument);
        return sysArgument.getId();
    }

    /**
     * 根据参数业务主键查询参数对象
     */
    @Override
    public ArgumentDTO getByConfigKey(String configKey) {
        SysArgument sysArgument = sysArgumentMapper.selectOne(new LambdaQueryWrapper<SysArgument>()
                .eq(SysArgument::getConfigKey, configKey));
        if(sysArgument == null){
            return null;
        }
        ArgumentDTO argumentDTO = new ArgumentDTO();
        BeanUtils.copyProperties(sysArgument, argumentDTO);
        return argumentDTO;
    }
    /**
     * 根据参数业务主键查询参数对象列表
     */
    @Override
    public List<ArgumentDTO> getByConfigKeys(List<String> configKeys) {
        // 1 根据多个参数业务主键查询多个参数对象
        List<SysArgument> sysArguments = sysArgumentMapper.selectList(new LambdaQueryWrapper<SysArgument>().in(SysArgument::getConfigKey, configKeys));
        // 2 做对象转换
        if (!sysArguments.isEmpty()) {
            List<ArgumentDTO> result = new ArrayList<>();
            for (SysArgument sysArgument : sysArguments) {
                ArgumentDTO argumentDTO = new ArgumentDTO();
                BeanUtils.copyProperties(sysArgument, argumentDTO);
                result.add(argumentDTO);
            }
            return result;
        }
        return null;
    }

}
