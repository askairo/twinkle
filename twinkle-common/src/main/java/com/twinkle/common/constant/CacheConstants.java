package com.twinkle.common.constant;

/**
 * 缓存的key 常量
 * 
 * @author twinkle
 */
public class CacheConstants
{
    /**
     * 登录用户 redis key
     */
    public static final String LOGIN_TOKEN_KEY = "login_tokens:";

    /**
     * 验证码 redis key
     */
    public static final String CAPTCHA_CODE_KEY = "captcha_codes:";

    /**
     * 参数管理 cache key
     */
    public static final String SYS_CONFIG_KEY = "sys_config:";

    /**
     * 字典管理 cache key
     */
    public static final String SYS_DICT_KEY = "sys_dict:";

    /**
     * 防重提交 redis key
     */
    public static final String REPEAT_SUBMIT_KEY = "repeat_submit:";

    /**
     * 限流 redis key
     */
    public static final String RATE_LIMIT_KEY = "rate_limit:";

    /**
     * 登录账户密码错误次数 redis key
     */
    public static final String PWD_ERR_CNT_KEY = "pwd_err_cnt:";

    /**
     * 掩码
     */
    public static final String MASK = "mask";

    /**
     * 钉钉token
     */
    public static final String DING_TALK_TOKEN = "ding_talk_token";

    /**
     * USPS token
     */
    public static final String USPS_TOKEN = "usps_token";

    /**
     * Fedex轨迹token
     */
    public static final String FEDEX_TRACKING_TOKEN = "fedex_tracking_token";

    /**
     * Weilchain CA仓可用发件地址
     */
    public static final String WEIL_CHAIN_SHIP_CODE_CA = "WeilChainShipCodeCA";
    /**
     * Weilchain PA仓可用发件地址
     */

    public static final String WEIL_CHAIN_SHIP_CODE_PA = "WeilChainShipCodePA";
}

