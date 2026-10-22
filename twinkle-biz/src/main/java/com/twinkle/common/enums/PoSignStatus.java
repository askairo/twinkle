package com.twinkle.common.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 采购合同签约状态枚举
 *
 * @author dingsheng
 * @date 2024/6/27
 */
@Getter
public enum PoSignStatus {

    SIGNED("signed", "已签约"),
    UN_SIGN("unsigned", "未签约");

    private final String key;
    private final String info;

    PoSignStatus(String key, String info) {
        this.key = key;
        this.info = info;
    }

    /**
     * 获取所有key
     */
    public static List<String> getAllKeys() {
        return Arrays.stream(PoSignStatus.values())
                     .map(PoSignStatus::getKey)
                     .collect(Collectors.toList());
    }

    /**
     * 获取所有info
     */
    public static List<String> getAllInfos() {
        return Arrays.stream(PoSignStatus.values())
                     .map(PoSignStatus::getInfo)
                     .collect(Collectors.toList());
    }

}

