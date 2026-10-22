package com.twinkle.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.twinkle.system.domain.UserHandover;
import com.twinkle.system.domain.dto.UserHandoverQueryDTO;
import com.twinkle.system.domain.vo.UserHandoverVO;

import java.util.List;

/**
 * 描述: 用户交接记录Mapper接口
 *
 * <p>创建日期: 2025-08-20
 *
 * @author dingsheng
 */
public interface UserHandoverMapper extends BaseMapper<UserHandover> {

  public List<UserHandoverVO> list(UserHandoverQueryDTO userHandoverQueryDTO);

  public int batchUpdate(List<UserHandover> userHandovers);
}
