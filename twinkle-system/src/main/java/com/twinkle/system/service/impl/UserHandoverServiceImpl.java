package com.twinkle.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.twinkle.system.domain.UserHandover;
import com.twinkle.system.domain.dto.UserHandoverQueryDTO;
import com.twinkle.system.domain.vo.UserHandoverVO;
import com.twinkle.system.mapper.UserHandoverMapper;
import com.twinkle.system.service.IUserHandoverService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class UserHandoverServiceImpl extends ServiceImpl<UserHandoverMapper, UserHandover>
    implements IUserHandoverService {

  @Override
  public List<UserHandoverVO> list(UserHandoverQueryDTO userHandoverQueryDTO) {
    return baseMapper.list(userHandoverQueryDTO);
  }
}
