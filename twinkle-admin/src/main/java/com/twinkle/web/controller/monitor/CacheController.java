package com.twinkle.web.controller.monitor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.twinkle.common.constant.CacheConstants;
import com.twinkle.common.core.domain.AjaxResultNew;
import com.twinkle.web.domain.assembler.CacheInfoAssembler;
import com.twinkle.web.domain.vo.CacheInfoVO;
import com.twinkle.system.domain.SysCache;

/**
 * 缓存监控
 * 
 * @author twinkle
 */
@RestController
@RequestMapping("/monitor/cache")
public class CacheController
{
    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private final static List<SysCache> caches = new ArrayList<SysCache>();
    {
        caches.add(new SysCache(CacheConstants.LOGIN_TOKEN_KEY, "用户信息"));
        caches.add(new SysCache(CacheConstants.SYS_CONFIG_KEY, "配置信息"));
        caches.add(new SysCache(CacheConstants.SYS_DICT_KEY, "数据字典"));
        caches.add(new SysCache(CacheConstants.CAPTCHA_CODE_KEY, "验证码"));
        caches.add(new SysCache(CacheConstants.REPEAT_SUBMIT_KEY, "防重提交"));
        caches.add(new SysCache(CacheConstants.RATE_LIMIT_KEY, "限流处理"));
        caches.add(new SysCache(CacheConstants.PWD_ERR_CNT_KEY, "密码错误次数"));
        caches.add(new SysCache(CacheConstants.WEIL_CHAIN_SHIP_CODE_CA, "Weilchain CA仓可用发件地址"));
        caches.add(new SysCache(CacheConstants.WEIL_CHAIN_SHIP_CODE_PA, "Weilchain PA仓可用发件地址"));
    }

    @PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    /** @return 原INFO、库大小与命令统计的固定字段视图 */
    @GetMapping()
    public AjaxResultNew<CacheInfoVO> getInfo() throws Exception
    {
        Properties info = (Properties) redisTemplate.execute((RedisCallback<Object>) connection -> connection.info());
        Properties commandStats = (Properties) redisTemplate.execute((RedisCallback<Object>) connection -> connection.info("commandstats"));
        Long dbSize = redisTemplate.execute((RedisCallback<Long>) connection -> connection.dbSize());
        return AjaxResultNew.success(CacheInfoAssembler.view(info, commandStats, dbSize));
    }

    @PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    /** @return 现有缓存名称集合 */
    @GetMapping("/getNames")
    public AjaxResultNew<List<SysCache>> cache()
    {
        return AjaxResultNew.success(caches);
    }

    @PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    /** @param cacheName 缓存前缀 @return 原排序键集合；本次不改变KEYS策略 */
    @GetMapping("/getKeys/{cacheName}")
    public AjaxResultNew<Set<String>> getCacheKeys(@PathVariable String cacheName)
    {
        Set<String> cacheKeys = redisTemplate.keys(cacheName + "*");
        return AjaxResultNew.success(new TreeSet<>(cacheKeys));
    }

    @PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    /** @param cacheName 缓存名称 @param cacheKey 键 @return 原缓存值视图 */
    @GetMapping("/getValue/{cacheName}/{cacheKey}")
    public AjaxResultNew<SysCache> getCacheValue(@PathVariable String cacheName, @PathVariable String cacheKey)
    {
        String cacheValue = redisTemplate.opsForValue().get(cacheKey);
        SysCache sysCache = new SysCache(cacheName, cacheKey, cacheValue);
        return AjaxResultNew.success(sysCache);
    }

    @PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    /** @param cacheName 缓存前缀 @return 原清理结果 */
    @DeleteMapping("/clearCacheName/{cacheName}")
    public AjaxResultNew<Void> clearCacheName(@PathVariable String cacheName)
    {
        Collection<String> cacheKeys = redisTemplate.keys(cacheName + "*");
        redisTemplate.delete(cacheKeys);
        return AjaxResultNew.success();
    }

    @PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    /** @param cacheKey 缓存键 @return 原删除结果 */
    @DeleteMapping("/clearCacheKey/{cacheKey}")
    public AjaxResultNew<Void> clearCacheKey(@PathVariable String cacheKey)
    {
        redisTemplate.delete(cacheKey);
        return AjaxResultNew.success();
    }

    @PreAuthorize("@ss.hasPermi('monitor:cache:list')")
    /** @return 原清理结果；本次不调用此入口或修改删除策略 */
    @DeleteMapping("/clearCacheAll")
    public AjaxResultNew<Void> clearCacheAll()
    {
        Collection<String> cacheKeys = redisTemplate.keys("*");
        redisTemplate.delete(cacheKeys);
        return AjaxResultNew.success();
    }
}

