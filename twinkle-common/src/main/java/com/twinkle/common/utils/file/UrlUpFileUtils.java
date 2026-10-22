package com.twinkle.common.utils.file;

import cn.hutool.core.collection.CollectionUtil;
import org.ehcache.impl.internal.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

public class UrlUpFileUtils {
    private static final Logger log = LoggerFactory.getLogger(UrlUpFileUtils.class);

    private static final int codes = Runtime.getRuntime().availableProcessors();
    // 2. 启动线程池,核心线程数为cpu核数最大为系统的cpu两倍
    private static ThreadPoolExecutor executorService = new ThreadPoolExecutor(codes, codes*2, 10000L, TimeUnit.MILLISECONDS,
            new LinkedBlockingQueue<>(100), new ThreadPoolExecutor.AbortPolicy());
    /**
     * 调用bean上带有参数的方法
     *
     * @param bean  bean的名称
     * @param methodName 要调用的方法名称
     * @param params     方法的参数数组
     * @param types      方法的参数类型数组（可选，如果提供了params则不需要）
     * @return 方法的返回值（如果有的话）
     */
    private static Object invokeMethodWithParams(Object bean, String methodName, Object[] params, Class<?>[] types) {
        // 使用反射调用方法
        try {
            // 如果没有提供types，则尝试从params推断
            if (types == null && params != null) {
                types = new Class<?>[params.length];
                for (int i = 0; i < params.length; i++) {
                    types[i] = params[i].getClass();
                }
            }
            // 获取要调用的方法
            Method method = bean.getClass().getMethod(methodName, types);
            // 调用方法
            return method.invoke(bean, params);

        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException("Failed to invoke method: " + methodName, e);
        }
    }

    //上传文件，需要传url的集合和操作文件的bean
    public static Map UrlUpFile(List<String> imageLinks, Object bean) {
        //由于静态线程池关闭后，再次提交无法开启任务，所以每次提交都创建新的线程池，任务完成后进行关闭
//        ThreadPoolExecutor executorService = new ThreadPoolExecutor(5, codes*2, 30000L, TimeUnit.MILLISECONDS,
//                new LinkedBlockingQueue<>(100), new ThreadPoolExecutor.AbortPolicy());
        // 启动多个线程进行图片上传
        Map<String,Object> map = new ConcurrentHashMap();
        log.info("新品开发计划图片上传开始");
        //CountDownLatch latch = new CountDownLatch(imageLinks.size());
        List<Future<Map>> futures = new ArrayList<>();
        for (int i = 0; i < imageLinks.size(); i++) {
            final int index = i;
            String[] params = {imageLinks.get(index)};
            Future<Map> future = executorService.submit(() -> {
                Map<String,Object> m = new ConcurrentHashMap();
                Object fileId = null;
                try {
                    // 根据图片链接上传图片到 OSS
                    fileId =invokeMethodWithParams(bean,"uploadByUrl",params,null);

                } catch (Exception e) {
                    log.info("新品开发计划图片上传失败");
                }
                if(fileId!=null){
                    m.put(imageLinks.get(index),fileId);
                }
                return m;
            });
            futures.add(future);
        }

        //设置线程监控上面的线程池，90秒后终止所有的任务
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        scheduler.schedule(() -> {
            for (Future<Map> future : futures) {
                future.cancel(true);
                if(!future.isCancelled()){
                    future.cancel(true);
                }
            }

        }, 90000l, TimeUnit.MILLISECONDS);
        for (Future<Map> future : futures) {
            try {
                if(!future.isCancelled()){
                    map.putAll(future.get(20000l,TimeUnit.MILLISECONDS));
                }
                 // 如果需要结果，可以在这里等待，但通常不推荐在提交后立即等待
            } catch (InterruptedException | ExecutionException |CancellationException e) {
                log.info("新品开发计划解析图片失败,单个超过20秒");

            } catch (TimeoutException e) {
                log.info("新品开发计划解析图片失败,单个超过20秒");
                //throw new RuntimeException(e);
            }
        }
        log.info("新品开发计划图片上传结束");
//        executorService.shutdownNow();
        scheduler.shutdown();
        return map;
    }

    public static <T> void uploadPicFile(
            List<T> items,
            Function<T, String> getPicUrl,
            BiConsumer<T, String> setPicUrl,
            Object bean) {

        List<String> validUrls = items.stream()
                                      .map(getPicUrl)
                                      .filter(Objects::nonNull)
                                      .filter(url -> url.startsWith("http"))
                                      .collect(Collectors.toList());
        if (CollectionUtil.isEmpty(validUrls)) {
            return;
        }

        Map<String, Object> uploadedFiles = UrlUpFile(validUrls, bean);
        if (CollectionUtil.isEmpty(uploadedFiles)) {
            return;
        }

        items.forEach(item ->
                              Optional.ofNullable(uploadedFiles.get(getPicUrl.apply(item)))
                                      .map(String.class::cast)
                                      .ifPresent(newUrl -> setPicUrl.accept(item, newUrl))
        );
    }
}

