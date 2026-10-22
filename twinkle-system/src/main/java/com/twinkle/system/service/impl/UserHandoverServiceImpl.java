package com.twinkle.system.service.impl;

import java.util.List;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.twinkle.system.mapper.UserHandoverMapper;
import com.twinkle.system.domain.UserHandover;
import com.twinkle.system.service.IUserHandoverService;
import com.twinkle.system.domain.dto.UserHandoverQueryDTO;
import com.twinkle.system.domain.vo.UserHandoverVO;

@Service
public class UserHandoverServiceImpl extends ServiceImpl<UserHandoverMapper, UserHandover> implements IUserHandoverService {

  @Override
  public List<UserHandoverVO> list(UserHandoverQueryDTO userHandoverQueryDTO){
    return baseMapper.list(userHandoverQueryDTO);
  }
}

