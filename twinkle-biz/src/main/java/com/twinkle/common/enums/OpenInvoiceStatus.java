package com.twinkle.common.enums;

public enum OpenInvoiceStatus {
    ALL("all", "待审批"),
    PART("part", "待签约"),
    NOBE("none", "已作废");
    private final String code;
    private final String desc;

    OpenInvoiceStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return this.code;
    }

    public String getDesc() {
        return this.desc;
    }

    // 通过code 获取desc
    public static String getDsecByCode(String code) {
        for (OpenInvoiceStatus orderStatus : OpenInvoiceStatus.values()) {
            if (orderStatus.getCode().equals(code)) {
                return orderStatus.getDesc();
            }
        }
        return null;
    }
}


