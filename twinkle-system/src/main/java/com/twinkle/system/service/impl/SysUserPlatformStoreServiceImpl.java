package com.twinkle.system.service.impl;

import com.twinkle.system.domain.SysUserPlatformStore;
import com.twinkle.system.domain.vo.PlatformStoreTreeVO;
import com.twinkle.system.domain.vo.SysPlatformStoreInfoVO;
import com.twinkle.system.mapper.SysUserPlatformStoreMapper;
import com.twinkle.system.service.ISysUserPlatformStoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 用户与平台店铺关联信息Service业务层处理
 *
 * @author dingsheng
 * @date 2024-11-18
 */
@Service
public class SysUserPlatformStoreServiceImpl implements ISysUserPlatformStoreService {

    @Autowired
    private SysUserPlatformStoreMapper sysUserPlatformStoreMapper;


    @Override
    public List<SysUserPlatformStore> selectByUserId(Long userId) {
        return sysUserPlatformStoreMapper.selectByUserId(userId);
    }

    @Override
    public int deleteByUserId(Long userId) {
        return sysUserPlatformStoreMapper.deleteByUserId(userId);
    }

    @Override
    public int batchInsert(List<SysUserPlatformStore> list) {
        return sysUserPlatformStoreMapper.batchInsert(list);
    }

    @Override
    public List<PlatformStoreTreeVO> platformStoreTree() {
        // 1 查询所有平台信息
        List<SysPlatformStoreInfoVO> storeInfos = sysUserPlatformStoreMapper.selectPlatformStore();

        // 2 构建平台店铺树
        // 2.1 根据平台code分组
        Map<String, List<SysPlatformStoreInfoVO>> map = storeInfos.stream()
                                                                  .collect(Collectors.groupingBy(SysPlatformStoreInfoVO::getPlatformCode));
        // 2.2 构建数据
        return map.entrySet()
                  .stream()
                  .map(SysUserPlatformStoreServiceImpl::buildPlatform)
                  .collect(Collectors.toList());
    }

    /**
     * 构建平台数据
     * @param entry 平台店铺数据
     * @return 结果
     */
    private static PlatformStoreTreeVO buildPlatform(Map.Entry<String, List<SysPlatformStoreInfoVO>> entry) {
        return PlatformStoreTreeVO.builder()
                                  .value(String.format("%s%s", SysUserPlatformStore.PLATFORM_PREFIX, entry.getKey()))
                                  .label(entry.getValue()
                                              .get(0)
                                              .getPlatformName())
                                  .dataType(0)
                                  .children(buildChildren(entry))
                                  .build();
    }

    /**
     * 构建店铺数据
     *
     * @param entry 平台店铺数据
     * @return 结果
     */
    private static List<PlatformStoreTreeVO> buildChildren(Map.Entry<String, List<SysPlatformStoreInfoVO>> entry) {
        return entry.getValue()
                    .stream()
                    .map(vo -> PlatformStoreTreeVO.builder()
                                                  .value(vo.getStoreId())
                                                  .label(vo.getStoreName())
                                                  .dataType(1)
                                                  .build())
                    .collect(Collectors.toList());
    }
}

