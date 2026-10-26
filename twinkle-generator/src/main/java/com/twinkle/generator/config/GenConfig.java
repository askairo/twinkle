package com.twinkle.generator.config;

import cn.hutool.core.util.StrUtil;
import com.twinkle.common.config.DevelopmentCondition;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

/**
 * 读取代码生成相关配置
 * 
 * @author twinkle
 */
@Component
@Conditional(DevelopmentCondition.class)
@ConfigurationProperties(prefix = "gen")
@PropertySource(value = { "classpath:generator.yml" })
public class GenConfig
{
    /** 作者 */
    public static String author = "twinkle";

    /** 生成包路径 */
    public static String packageName;

    /** 自动去除表前缀，默认是false */
    public static boolean autoRemovePre;

    /** 表前缀(类名不会包含表前缀) */
    public static String tablePrefix;

    /** @return 显式配置的维护作者，默认twinkle，不读取本机Git身份。 */
    public static String getAuthor()
    {
        return author;
    }

    public static String getPackageName()
    {
        return packageName;
    }

    @Value("${packageName}")
    public void setPackageName(String packageName)
    {
        GenConfig.packageName = packageName;
    }

    public static boolean getAutoRemovePre()
    {
        return autoRemovePre;
    }

    @Value("${autoRemovePre}")
    public void setAutoRemovePre(boolean autoRemovePre)
    {
        GenConfig.autoRemovePre = autoRemovePre;
    }

    public static String getTablePrefix()
    {
        return tablePrefix;
    }

    @Value("${tablePrefix}")
    public void setTablePrefix(String tablePrefix)
    {
        GenConfig.tablePrefix = tablePrefix;
    }

    /**
     * 设置项目明确配置的维护作者，不从Git账号或历史生成记录推断。
     * @param author 项目作者，空白时使用twinkle
     */
    @Value("${author}")
    public void setAuthor(String author)
    {
        GenConfig.author = StrUtil.isBlank(author) ? "twinkle" : author.trim();
    }


}

