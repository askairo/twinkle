package com.twinkle.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.twinkle.system.domain.UserHandover;
import com.twinkle.system.domain.dto.UserHandoverQueryDTO;
import com.twinkle.system.domain.vo.UserHandoverVO;
import java.util.List;

/**
 * 描述: 用户交接记录Service接口
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
public interface IUserHandoverService extends IService<UserHandover> {

  public List<UserHandoverVO> list(UserHandoverQueryDTO userHandoverQueryDTO);
}
