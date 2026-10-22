package com.twinkle.common.utils.uuid;

import com.twinkle.common.utils.DateUtils;

/**
 * ID生成器工具类
 * 
 * @author twinkle
 */
public class IdUtils
{
    /**
     * 获取随机UUID
     * 
     * @return 随机UUID
     */
    public static String randomUUID()
    {
        return UUID.randomUUID().toString();
    }

    /**
     * 简化的UUID，去掉了横线
     * 
     * @return 简化的UUID，去掉了横线
     */
    public static String simpleUUID()
    {
        return UUID.randomUUID().toString(true);
    }

    /**
     * 获取随机UUID，使用性能更好的ThreadLocalRandom生成UUID
     * 
     * @return 随机UUID
     */
    public static String fastUUID()
    {
        return UUID.fastUUID().toString();
    }

    /**
     * 简化的UUID，去掉了横线，使用性能更好的ThreadLocalRandom生成UUID
     * 
     * @return 简化的UUID，去掉了横线
     */
    public static String fastSimpleUUID()
    {
        return UUID.fastUUID().toString(true);
    }

    /**
     * 生成文件ID
     * 包含日期的三级目录
     *
     * @return 文件id
     */
    public static String generateFileId() {
        return IdUtils.generateFilePrefix() + IdUtils.fastUUID();
    }

    /**
     * 生成文件前缀
     * 包含日期的三级目录
     *
     * @return prefix
     */
    public static String generateFilePrefix() {
        return DateUtils.dateTimeNow(DateUtils.YYYY) + "/" + DateUtils.dateTimeNow(DateUtils.YYYY_MM) + "/" + DateUtils.dateTimeNow(DateUtils.YYYY_MM_DD) + "/";
    }
}

