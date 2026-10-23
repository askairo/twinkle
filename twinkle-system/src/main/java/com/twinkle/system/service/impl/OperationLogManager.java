package com.twinkle.system.service.impl;

import cn.hutool.core.bean.BeanUtil;
import tools.jackson.databind.json.JsonMapper;
import com.twinkle.common.annotation.EnableOperateLog;
import com.twinkle.common.enums.BusinessType;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.system.domain.BizOperationLog;
import com.twinkle.system.service.IBizOperationLogService;
import com.twinkle.system.service.IOperationLogManager;
import com.twinkle.system.service.ISysDictDataService;
import com.twinkle.system.service.OperateLogUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class OperationLogManager implements IOperationLogManager {
    private static final Logger logger = LoggerFactory.getLogger(OperationLogManager.class);
    @Autowired
    private IBizOperationLogService operationLogService;
    @Autowired
    private ISysDictDataService sysDictDataService;

    @Override
    public void recordOperationLog(Object oldResult, Object newResult, EnableOperateLog enableOperateLog) {
        //1.解析操作内容
        Map<String, Object> updateMap = BeanUtil.beanToMap(newResult,false,false);
        Map<String, Object> oldMapResult = OperateLogUtil.parse(oldResult);
        Map<String, Object> newMapResult = OperateLogUtil.parse(newResult);
        logger.info("oldMapResult:{}", oldMapResult);
        logger.info("newMapResult:{}", newMapResult);
        //2.生成操作内容
        String content = this.makeContent(oldMapResult, newMapResult, enableOperateLog);
        logger.info(content);
        if (!StringUtils.isEmpty(content)) {
            //构建日志对象
            BizOperationLog operationLog = buildOperationLog(updateMap, enableOperateLog, content,oldResult);
            //3.保存数据库
            operationLogService.insertBizOperationLog(operationLog);
        }
    }


    private String makeContent(Map<String, Object> oldResult, Map<String, Object> newResult,
                               EnableOperateLog enableOperateLog) {
        /*修改操作*/
        if (enableOperateLog.operateType().equals(BusinessType.UPDATE)) {
            return OperateLogUtil.compare(oldResult, newResult).toString();
            /*新增操作*/
        } else if (enableOperateLog.operateType().equals(BusinessType.INSERT)) {
            return this.create(newResult);
        }else if (enableOperateLog.operateType().equals(BusinessType.DELETE)) {
            // 对于删除操作，记录删除的对象信息
            return "删除内容: " + this.create(oldResult);
        }
        return "无法知道操作类型";
    }

    private String create(Map<String, Object> newResult) {
        StringBuilder result = new StringBuilder();
        for (String key : newResult.keySet()) {
            if (newResult.get(key) instanceof Map) {
                result.append(this.create((Map<String, Object>) newResult.get(key)));
            } else {
                result.append(key).append("[").append(newResult.get(key)).append("],");
            }
        }
        return result.toString();
    }

    /**
     * Converts an operation snapshot using Jackson 3.
     * @param obj snapshot object
     * @return string-valued snapshot fields
     */
    private Map<String, String> objectToMap(Object obj) {
        Map<String, String> convertedMap = new HashMap<>();
        try {
            JsonMapper objectMapper = JsonMapper.builder().build();
            Map<String, Object> originalMap = objectMapper.convertValue(obj,
                    objectMapper.getTypeFactory().constructMapType(Map.class, String.class, Object.class));
            Object value;
            for (String key : originalMap.keySet()) {
                value = originalMap.get(key);
                if (value != null) {
                    convertedMap.put(key, value.toString());
                }
            }
        } catch (Exception e) {
            logger.error(e.getMessage());
        }
        return convertedMap;
    }

    private BizOperationLog buildOperationLog(Map<String, Object> result,
                                              EnableOperateLog enableOperateLog,
                                              String content,Object oldResult) {
        long id =0;
        if(result!=null){
            id = Optional.ofNullable(result.get("id"))
                         .filter(idObj -> idObj instanceof Number)
                         .map(idObj -> ((Number) idObj).longValue())
                         .orElse(0L);
        }
        Long masterId = OperateLogUtil.getMasterId(oldResult);
        //添加明细实体的日志
        if(masterId!=null&&masterId!=0L){
            id = masterId;
        }

        return BizOperationLog.builder().bizModel(enableOperateLog.bizModel()).bizId(id)
                              .operateType(enableOperateLog.operateType().ordinal())
                              .operator(SecurityUtils.getUsername()).operatorName(SecurityUtils.getNickName())
                              .operatorId(SecurityUtils.getUserId()).content(content).build();
    }
}

