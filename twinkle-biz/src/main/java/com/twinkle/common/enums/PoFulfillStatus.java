package com.twinkle.common.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 采购合同履约状态枚举
 *
 * @author dingsheng
 * @date 2024/6/27
 */
@Getter
public enum PoFulfillStatus {

    RECEIVED("received", "已收到货"),
    TERMINATED("terminated", "解除合同"),
    REFUSED("refused", "拒绝履行");

    private final String key;
    private final String info;

    PoFulfillStatus(String key, String info) {
        this.key = key;
        this.info = info;
    }

    /**
     * 获取所有key
     */
    public static List<String> getAllKeys() {
        return Arrays.stream(PoFulfillStatus.values())
                     .map(PoFulfillStatus::getKey)
                     .collect(Collectors.toList());
    }

    /**
     * 获取所有info
     */
    public static List<String> getAllInfos() {
        return Arrays.stream(PoFulfillStatus.values())
                     .map(PoFulfillStatus::getInfo)
                     .collect(Collectors.toList());
    }

}

