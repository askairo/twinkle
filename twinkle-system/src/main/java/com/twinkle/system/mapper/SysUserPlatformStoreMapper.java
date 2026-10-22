package com.twinkle.system.mapper;

import com.twinkle.system.domain.SysUserPlatformStore;
import com.twinkle.system.domain.vo.SysPlatformStoreInfoVO;

import java.util.List;

/**
 * 用户与平台店铺关联信息Mapper接口
 *
 * @author dingsheng
 * @date 2024-11-18
 */
public interface SysUserPlatformStoreMapper {

    /**
     * 查询用户与平台店铺关联信息列表
     *
     * @param userId 用户ID
     * @return 结果
     */
    public List<SysUserPlatformStore> selectByUserId(Long userId);

    /**
     * 查询平台店铺信息
     *
     * @return 结果
     */
    public List<SysPlatformStoreInfoVO> selectPlatformStore();

    /**
     * 通过用户ID删除用户和多平台店铺关联
     *
     * @param userId 用户ID
     * @return 结果
     */
    public int deleteByUserId(Long userId);

    /**
     * 批量新增用户多平台店铺信息
     *
     * @param list 用户多平台店铺列表
     * @return 结果
     */
    public int batchInsert(List<SysUserPlatformStore> list);

}
