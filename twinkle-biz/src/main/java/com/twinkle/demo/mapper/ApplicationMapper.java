package com.twinkle.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.twinkle.demo.domain.Application;
import org.apache.ibatis.annotations.Mapper;

/** 申请持久化。 */
@Mapper
public interface ApplicationMapper extends BaseMapper<Application> {}
