package com.twinkle.common.enums;

import lombok.Getter;

/**
 * 数据类型枚举
 *
 * @author dingsheng
 * @date 2024/6/27
 */
@Getter
public enum BizDataTypeEnum
{

    MY_DATA(0, "自己"),
    OTHER_DATA(1, "他人");


    private final int code;
    private final String info;

    BizDataTypeEnum(int code, String info)
    {
        this.code = code;
        this.info = info;
    }
}

