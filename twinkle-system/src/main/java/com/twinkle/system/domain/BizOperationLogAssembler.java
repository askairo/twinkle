package com.twinkle.system.domain;

import com.github.pagehelper.Page;
import com.twinkle.common.utils.bean.BeanUtils;
import com.twinkle.system.domain.vo.BizOperationLogVO;

import java.util.ArrayList;
import java.util.List;

public class BizOperationLogAssembler {

    public static BizOperationLogVO toVO(BizOperationLog entity) {
        if (entity == null) {
            return null;
        }
        BizOperationLogVO vo = new BizOperationLogVO();
        BeanUtils.copyBeanProp(vo, entity);
        return vo;
    }

    public static List<BizOperationLogVO> toVOs(List<BizOperationLog> entities) {
        if (entities == null) {
            return null;
        }
        List<BizOperationLogVO> vos = new ArrayList<BizOperationLogVO>(entities.size());
        for (BizOperationLog entity : entities) {
            vos.add(toVO(entity));
        }
        return vos;
    }
}

