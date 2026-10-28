package com.twinkle.memo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.twinkle.memo.domain.Memo;
import org.apache.ibatis.annotations.Mapper;

/** 备忘持久化；本演练用 BaseMapper + Service lambda，不强制 XML。 */
@Mapper
public interface MemoMapper extends BaseMapper<Memo> {}
