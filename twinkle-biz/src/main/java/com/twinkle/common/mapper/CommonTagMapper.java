package com.twinkle.common.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.twinkle.common.core.domain.entity.CommonTag;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * 描述: 标签Mapper接口
 *
 * <p>创建日期: 2025-08-28
 *
 * @author dingsheng
 */
public interface CommonTagMapper extends BaseMapper<CommonTag> {

  public int batchUpdate(List<CommonTag> commonTags);

  public int deleteByParam(
      @Param("bizIds") List<Long> bizIds,
      @Param("bizModel") String bizModel,
      @Param("tag") String tag);
}

