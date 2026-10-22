package com.twinkle.common.enums;

import lombok.Getter;

@Getter
public enum PacketOutboundStatus {
    //Integer	状态: 0-新建(草稿) 1-已获取面单(不再使用) 2-仓库处理中 3-已出库 4-已取消 5-异常
    NEW(0,"新建(草稿)"),

    GET_WAYBILL(1,"已获取面单(不再使用)"),

    PROCESSING(2,"仓库处理中"),

    OUTBOUND(3,"已出库"),

    CANCEL(4,"已取消"),

    ERROR(5,"异常");

    private final int code;
    private final String info;

    PacketOutboundStatus(int code, String info)
    {
        this.code = code;
        this.info = info;
    }

    // 通过code 获取info
    public static String getInfoByCode(int code) {
        for (PacketOutboundStatus bizApplyStatus : PacketOutboundStatus.values()) {
            if (bizApplyStatus.getCode() == code) {
                return bizApplyStatus.getInfo();
            }
        }
        return null;
    }
}

