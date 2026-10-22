package com.twinkle.common.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.twinkle.common.domain.DTO.SynRecordBizDataDTO;
import com.twinkle.common.domain.DTO.SynRecordDTO;
import com.twinkle.common.domain.DTO.SynRecordQueryDTO;
import com.twinkle.common.domain.SynRecord;
import com.twinkle.common.domain.SyncRecordBaseRequest;
import com.twinkle.common.domain.VO.SynRecordVO;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.common.enums.SyncStatus;
import com.twinkle.common.enums.YesNoState;
import com.twinkle.common.mapper.SynRecordMapper;
import com.twinkle.common.service.ISynRecordService;
import com.twinkle.system.service.ISysConfigService;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class SynRecordServiceImpl extends ServiceImpl<SynRecordMapper, SynRecord>
    implements ISynRecordService {

  @Autowired private ISysConfigService sysConfigService;
  @Autowired private ObjectProvider<SyncRecordBaseRequest> syncRecordBaseRequestProvider;

  @Override
  public List<SynRecordVO> list(SynRecordQueryDTO synRecordQueryDTO) {
    return baseMapper.list(synRecordQueryDTO);
  }

  @Override
  public List<SynRecord> selectNeedSyncRecords(String bizModel, String apiPath) {
    String synTimesLimitStr = sysConfigService.selectConfigByKey(SynRecord.SYN_TIMES_LIMIT_KEY);
    int synTimesLimit = StrUtil.isBlank(synTimesLimitStr) ? 50 : Integer.parseInt(synTimesLimitStr);
    return baseMapper.selectList(
        new LambdaQueryWrapper<SynRecord>()
            .eq(SynRecord::getBizModel, bizModel)
            .eq(SynRecord::getApiPath, apiPath)
            .eq(SynRecord::getIsDel, YesNoState.NO.getCode())
            .le(SynRecord::getSynTimes, synTimesLimit)
            .in(SynRecord::getStatus, SyncStatus.needSyncStatus())
            .orderBy(true, true, SynRecord::getCreateTime));
  }

  @Override
  public <T extends SyncRecordBaseRequest> Integer insertBatch(
      List<SynRecordBizDataDTO> synRecordBizDataDTOList, Class<T> clazz, BusinessType operateType) {
    if (CollectionUtil.isEmpty(synRecordBizDataDTOList)) {
      return 0;
    }

    List<SyncRecordBaseRequest> syncRecordBaseRequests = syncRecordBaseRequestProvider.orderedStream().toList();
    if (CollectionUtil.isEmpty(syncRecordBaseRequests)) {
      log.warn("No implementations found for interface: {}", clazz.getName());
      return 0;
    }
    syncRecordBaseRequests.stream()
        .filter(request -> request.getOperateType().contains(operateType))
        .forEach(
            request -> {
              try {

                String bizModel = request.getBizModel();
                String targetSystem = request.getTargetSystem();
                String apiPath = request.getApiPath();

                // 执行 insert 方法
                List<SynRecordDTO> synRecordDTOs =
                    synRecordBizDataDTOList.stream()
                        .map(
                            synRecordBizDataDTO ->
                                SynRecordDTO.builder()
                                    .bizId(synRecordBizDataDTO.getBizId())
                                    .bizModel(bizModel)
                                    .serializedBizObject(
                                        synRecordBizDataDTO.getSerializedBizObject())
                                    .targetSystem(targetSystem)
                                    .apiPath(apiPath)
                                    .operateType(operateType)
                                    .build())
                        .toList();

                insertBatch(synRecordDTOs);
              } catch (Exception e) {
                log.error(
                    "Failed to insert sync record, requestName: {}",
                    request.getClass().getName(),
                    e);
              }
            });

    return 1;
  }

  @Override
  public Integer insertBatch(List<SynRecordDTO> synRecordDTOs) {
    synRecordDTOs.forEach(this::insert);
    return synRecordDTOs.size();
  }

  @Override
  public Integer insert(SynRecordDTO synRecordDTO) {

    synRecordDTO.validate();

    resetSynTimes(synRecordDTO.getBizId(), synRecordDTO.getBizModel(), synRecordDTO.getApiPath());

    // 如果getSerializedBizObject为null，则说明根据bizId取最新值，那么有待处理的就不用新增待同步记录
    // 如果getSerializedBizObject不为null，则说明根据序列化的对象取值，那么每次都要新增
    if (StrUtil.isBlank(synRecordDTO.getSerializedBizObject())
        && syncInProgress(
            synRecordDTO.getBizId(), synRecordDTO.getBizModel(), synRecordDTO.getApiPath())) {
      return 0;
    }

    save(synRecordDTO.toEntity());
    return 1;
  }

  /**
   * 是否同步中
   *
   * <p>同步中则不需要新增同步记录、否则需要新增同步记录
   *
   * <p>不关心是新增类型还是修改类型，只要是同类型、同业务数据且同API的未完成记录存在，则不需要新增
   *
   * <p>适用于根据bizId取最新数据，如果只推送变动的数据，则修改类型的逻辑需要调整为每次都新增一条修改的记录
   *
   * @param bizId 业务ID
   * @param bizModel 业务模型
   * @param apiPath 接口路径
   * @return 是否同步中
   */
  private boolean syncInProgress(Long bizId, String bizModel, String apiPath) {
    long syncInProgressCount =
        baseMapper.selectCount(
            new LambdaQueryWrapper<SynRecord>()
                .eq(SynRecord::getBizId, bizId)
                .eq(SynRecord::getBizModel, bizModel)
                .eq(SynRecord::getApiPath, apiPath)
                .in(SynRecord::getStatus, SyncStatus.needSyncStatus()));
    return syncInProgressCount > 0;
  }

  /**
   * 重置同步次数
   *
   * @param bizId 业务ID
   * @param bizModel 业务模型
   * @param apiPath 接口路径
   */
  private void resetSynTimes(Long bizId, String bizModel, String apiPath) {
    this.update(
        new LambdaUpdateWrapper<SynRecord>()
            .eq(SynRecord::getBizId, bizId)
            .eq(SynRecord::getBizModel, bizModel)
            .eq(SynRecord::getApiPath, apiPath)
            .in(SynRecord::getStatus, SyncStatus.needSyncStatus())
            .set(SynRecord::getSynTimes, 0));
  }
}

