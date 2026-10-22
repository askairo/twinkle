package com.twinkle.common.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.twinkle.common.domain.DTO.SynRecordBizDataDTO;
import com.twinkle.common.domain.DTO.SynRecordDTO;
import com.twinkle.common.domain.DTO.SynRecordQueryDTO;
import com.twinkle.common.domain.SynRecord;
import com.twinkle.common.domain.SyncRecordBaseRequest;
import com.twinkle.common.domain.VO.SynRecordVO;
import com.twinkle.common.enums.BusinessType;
import java.util.List;

/**
 * 描述: 同步记录Service接口
 *
 * <p>创建日期: 2025-03-07
 *
 * @author dingsheng
 */
public interface ISynRecordService extends IService<SynRecord> {

  public List<SynRecordVO> list(SynRecordQueryDTO synRecordQueryDTO);

  public List<SynRecord> selectNeedSyncRecords(String bizModel, String apiPath);

  /**
   * 批量插入同步记录
   *
   * <p>通过 Spring 的自动注入机制，将所有继承了 SyncRecordBaseRequest 的实现类注入到 syncRecordBaseRequests
   * 列表中，而无需显式指定具体对接系统，从而能够统一获取各对接系统的具体信息。
   *
   * <p>适用于初始化、通用修改等，所有目标系统都要同步的场景
   *
   * @param synRecordBizDataDTOList 同步记录DTO列表
   * @param clazz 同步记录DTO类
   * @param operateType 操作类型
   * @return 插入数量
   */
  public <T extends SyncRecordBaseRequest> Integer insertBatch(
      List<SynRecordBizDataDTO> synRecordBizDataDTOList, Class<T> clazz, BusinessType operateType);

  /**
   * 批量插入同步记录
   *
   * <p>指定对接系统的具体信息，如：业务模型、API路径、操作类型。
   *
   * <p>适用于指定同步到具体的目标系统。例如：同步商品是否在售状态时，只同步到ERP系统，wms不关心
   *
   * @param synRecordDTOs 同步记录DTO列表
   * @return 插入数量
   */
  public Integer insertBatch(List<SynRecordDTO> synRecordDTOs);

  /**
   * 插入同步记录
   *
   * <p>指定对接系统的具体信息，如：业务模型、API路径、操作类型。
   *
   * <p>适用于指定同步到具体的目标系统。例如：同步商品是否在售状态时，只同步到ERP系统，wms不关心
   *
   * @param synRecordDTO 同步记录DTO
   * @return 插入数量
   */
  public Integer insert(SynRecordDTO synRecordDTO);
}

