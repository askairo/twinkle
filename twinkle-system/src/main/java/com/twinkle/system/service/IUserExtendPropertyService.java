package com.twinkle.system.service;

import java.util.List;
import com.baomidou.mybatisplus.extension.service.IService;
import com.twinkle.system.domain.UserExtendProperty;
import com.twinkle.system.domain.dto.userextend.UserExtendDTO;
import com.twinkle.system.domain.dto.userextend.UserExtendPropertyQueryDTO;
import com.twinkle.system.domain.vo.UserExtendPropertyVO;

/**
 * 描述: 用户扩展属性Service接口
 *
 * <p>创建日期: 2025-07-11
 *
 * @author dingsheng
 */
public interface IUserExtendPropertyService extends IService<UserExtendProperty> {

  public List<UserExtendPropertyVO> list(UserExtendPropertyQueryDTO userExtendPropertyQueryDTO);

  public List<UserExtendProperty> selectByType(String type);

  public String selectEmailClientAuthCode(String email);

  public boolean isDepartmentManager(Long userId, String type);

  public String getByUserAndType(Long userId, String type);

  public Integer submit( UserExtendDTO userExtendDTO);
}

