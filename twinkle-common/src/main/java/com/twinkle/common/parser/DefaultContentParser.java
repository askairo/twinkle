package com.twinkle.common.parser;

import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.extension.service.IService;
import com.twinkle.common.annotation.EnableOperateLog;
import com.twinkle.common.utils.bean.ReflectionUtils;
import org.aspectj.lang.JoinPoint;
import org.springframework.stereotype.Component;


@Component
public class DefaultContentParser implements ContentParser {

    @Override
    public Object getOldResult(JoinPoint joinPoint, EnableOperateLog enableOperateLog) {
        Object info = joinPoint.getArgs()[0];
        if (info instanceof Long) {
            Long id = (Long) info;
            Class cls = enableOperateLog.serviceClass();
            IService service = (IService) SpringUtil.getBean(cls);
            Object result = service.getById(id);
            return result;
        }else {
            Long id = (Long) ReflectionUtils.getFieldValue(info, "id");
            Class cls = enableOperateLog.serviceClass();
            IService service = (IService) SpringUtil.getBean(cls);
            Object result = service.getById(id);
            return result;
        }
    }

    @Override
    public Object getNewResult(JoinPoint joinPoint, EnableOperateLog enableOperateLog) {
        return getOldResult(joinPoint, enableOperateLog);
    }

}

