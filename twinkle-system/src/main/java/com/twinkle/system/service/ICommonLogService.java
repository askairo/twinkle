package com.twinkle.system.service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.baomidou.mybatisplus.extension.service.IService;
import com.twinkle.system.domain.CommonLog;
import com.twinkle.system.domain.dto.CommonLogQueryDTO;
import com.twinkle.system.domain.vo.CommonLogVO;

/**
 * 描述: 通用日志Service接口
 *
 * <p>创建日期: 2026-10-26
 *
 * @author twinkle
 */
public interface ICommonLogService extends IService<CommonLog> {

  public List<CommonLogVO> list(CommonLogQueryDTO commonLogQueryDTO);

  public void asyncSave(CommonLog commonLog);
}

