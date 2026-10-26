package com.twinkle.common.enums;
/**
 * 是与否枚举
 *
 * @author twinkle
 * @date 2026-10-26
 */
public enum CommonStatus {

    SUCCESS(0, "成功"),
    FAILURE(1, "失败");

    public static final int SUCCESS_CODE = 0;
    public static final String SUCCESS_DESC = "成功";
    public static final int FAILURE_CODE = 1;
    public static final String FAILURE_DESC = "失败";

    private int code;
    private String desc;

    CommonStatus(int code, String desc)
    {
        this.code = code;
        this.desc = desc;
    }

    public int getCode()
    {
        return code;
    }

    public String getDesc()
    {
        return desc;
    }

    public static CommonStatus getByCode(int code)
    {
        for (CommonStatus status : CommonStatus.values())
        {
            if (status.getCode() == code)
            {
                return status;
            }
        }
        return null;
    }


}

