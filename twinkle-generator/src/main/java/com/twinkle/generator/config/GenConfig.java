package com.twinkle.generator.config;

import cn.hutool.core.util.StrUtil;
import com.twinkle.common.config.DevelopmentCondition;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * 读取代码生成相关配置
 * 
 * @author twinkle
 */
@Slf4j
@Component
@Conditional(DevelopmentCondition.class)
@ConfigurationProperties(prefix = "gen")
@PropertySource(value = { "classpath:generator.yml" })
public class GenConfig
{
    /** 作者 */
    public static String author;

    /** 生成包路径 */
    public static String packageName;

    /** 自动去除表前缀，默认是false */
    public static boolean autoRemovePre;

    /** 表前缀(类名不会包含表前缀) */
    public static String tablePrefix;

    public static String getAuthor()
    {
        return author;
    }

    /**
     * 获取当前登录的git账号信息
     *
     * @return author
     */
    private static String getGitUserName() {
        String author = StrUtil.EMPTY;

        Process process = null;
        try {
            ProcessBuilder processBuilder = new ProcessBuilder("git", "config", "--get", "user.name");
            process = processBuilder.start();

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                author = reader.readLine();
            }

            int exitCode = process.waitFor();
            if (exitCode != 0) {
                log.error("获取git账号失败，命令执行返回非零退出码: {}", exitCode);
            }
        } catch (IOException e) {
            log.error("获取git账号失败", e);
        } catch (InterruptedException e) {
            Thread.currentThread()
                  .interrupt(); // Restore the interrupted status
            log.error("线程被中断", e);
        } finally {
            if (process != null) {
                process.destroy();
            }
        }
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

    @Value("${author}")
    public void setAuthor(String author)
    {
        String currentUser = getGitUserName();
        GenConfig.author = StrUtil.isBlank(currentUser) ?
                author :
                currentUser;
    }


}

