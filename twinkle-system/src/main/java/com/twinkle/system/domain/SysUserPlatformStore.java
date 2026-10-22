package com.twinkle.system.domain;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.annotation.*;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.twinkle.common.core.domain.BaseEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户与平台店铺关联信息对象 sys_user_platform_store
 * 
 * @author dingsheng
 * @date 2024-11-18
 */

@TableName(value = "sys_user_platform_store")
public class SysUserPlatformStore extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @TableField(exist = false)
    public final static String PLATFORM_PREFIX = "PLATFORM";

    /** 用户ID */
    @TableId(type = IdType.AUTO)
    private Long userId;

    /** 平台店铺id */
    @TableId(type = IdType.AUTO)
    private String platformStoreId;

    public void setUserId(Long userId) 
    {
        this.userId = userId;
    }

    public Long getUserId() 
    {
        return userId;
    }
    public void setPlatformStoreId(String platformStoreId)
    {
        this.platformStoreId = platformStoreId;
    }

    public String getPlatformStoreId()
    {
        return platformStoreId;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("userId", getUserId())
            .append("platformStoreId", getPlatformStoreId())
            .toString();
    }

    /**
     * 构建用户平台店铺关联信息
     *
     * @param platformStoreIds 平台店铺id集合
     * @param userId 用户id
     * @return 用户平台店铺关联信息集合
     */
    public static List<SysUserPlatformStore> buildUserPlatformStores(List<String> platformStoreIds, long userId) {
        List<SysUserPlatformStore> list = new ArrayList<SysUserPlatformStore>(platformStoreIds.size());
        for (String platformStoreId : platformStoreIds) {
            if (StrUtil.contains(platformStoreId, SysUserPlatformStore.PLATFORM_PREFIX)) {
                continue;
            }
            SysUserPlatformStore ps = new SysUserPlatformStore();
            ps.setUserId(userId);
            ps.setPlatformStoreId(platformStoreId);
            list.add(ps);
        }
        return list;
    }
}

