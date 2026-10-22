package com.twinkle.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.twinkle.system.domain.UserExtendProperty;
import com.twinkle.system.domain.dto.userextend.UserExtendDTO;
import com.twinkle.system.domain.dto.userextend.UserExtendPropertyQueryDTO;
import com.twinkle.system.domain.vo.UserExtendPropertyVO;
import com.twinkle.system.mapper.UserExtendPropertyMapper;
import com.twinkle.system.service.IUserExtendPropertyService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserExtendPropertyServiceImpl
    extends ServiceImpl<UserExtendPropertyMapper, UserExtendProperty>
    implements IUserExtendPropertyService {

  @Override
  public List<UserExtendPropertyVO> list(UserExtendPropertyQueryDTO userExtendPropertyQueryDTO) {
    return baseMapper.list(userExtendPropertyQueryDTO);
  }

  @Override
  public List<UserExtendProperty> selectByType(String type) {
    return baseMapper.selectList(
        new LambdaQueryWrapper<UserExtendProperty>().eq(UserExtendProperty::getType, type));
  }

  @Override
  public String selectEmailClientAuthCode(String email) {
    return baseMapper.selectEmailClientAuthCode(email);
  }

  @Override
  public boolean isDepartmentManager(Long userId, String type){
    return baseMapper.isDepartmentManager(userId, type);
  }

  @Override
  public String getByUserAndType(Long userId, String type) {
    return baseMapper.selectByUserAndType(userId, type);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public Integer submit(UserExtendDTO userExtendDTO) {
    this.removeById(userExtendDTO.getUserId());
    this.saveBatch(userExtendDTO.toEntitys());
    return 1;
  }
}

