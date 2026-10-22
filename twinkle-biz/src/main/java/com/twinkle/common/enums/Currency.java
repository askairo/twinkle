package com.twinkle.common.enums;

public enum Currency {
    USD("USD", "美元"), EUR("EUR", "欧元"),
    CNY("CNY", "人民币");
    private String code;
    private String name;

    private Currency(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }


}

