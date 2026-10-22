package com.twinkle.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.twinkle.system.domain.UserExtendProperty;
import com.twinkle.system.domain.dto.userextend.UserExtendPropertyQueryDTO;
import com.twinkle.system.domain.vo.UserExtendPropertyVO;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * 描述: 用户扩展属性Mapper接口
 *
 * <p>创建日期: 2025-07-11
 *
 * @author dingsheng
 */
public interface UserExtendPropertyMapper extends BaseMapper<UserExtendProperty> {

  public List<UserExtendPropertyVO> list(UserExtendPropertyQueryDTO userExtendPropertyQueryDTO);

  public String selectEmailClientAuthCode(String email);

  public boolean isDepartmentManager(Long userId, String type);

  public String selectByUserAndType(
      @Param("userId") Long userId, @Param("type") String type);

  public int batchUpdate(List<UserExtendProperty> userExtendPropertys);
}
