package com.twinkle.system.domain.assembler;

import com.github.pagehelper.Page;
import com.twinkle.system.domain.RequestRecord;
import com.twinkle.system.domain.dto.RequestRecordDTO;
import com.twinkle.system.domain.vo.RequestRecordExportVO;
import com.twinkle.system.domain.vo.RequestRecordVO;
import org.springframework.beans.BeanUtils;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 请求记录 Assembler
 * 
 * @author jackyfan
 * @date 2024-11-05
 */
public class RequestRecordAssembler {

    /**
     * 请求记录Entity TO DTO
     *
     * @param  requestRecord Entity
     * @return requestRecordDTO DTO
     */
    public static RequestRecordDTO toDTO(RequestRecord requestRecord) {
        if (requestRecord == null) {
            return null;
        }
        RequestRecordDTO requestRecordDTO = new RequestRecordDTO();
        BeanUtils.copyProperties(requestRecord, requestRecordDTO);
        return requestRecordDTO;
    }

    /**
     * 请求记录DTO TO Entity
     *
     * @param  requestRecordDTO DTO
     * @return requestRecord Entity
     */
    public static RequestRecord toEntity(RequestRecordDTO requestRecordDTO) {
        if (requestRecordDTO == null) {
            return null;
        }
        RequestRecord requestRecord = RequestRecord.builder().build();
        BeanUtils.copyProperties(requestRecordDTO, requestRecord);
        return requestRecord;
    }

    /**
     * 请求记录Entity TO VO
     *
     * @param  requestRecord Entity
     * @return requestRecordVO VO
     */
    public static RequestRecordVO toVO(RequestRecord requestRecord) {
        if (requestRecord == null) {
            return null;
        }
        RequestRecordVO requestRecordVO = new RequestRecordVO();
        BeanUtils.copyProperties(requestRecord, requestRecordVO);
        return requestRecordVO;
    }

    /**
     * 请求记录Entity TO VO
     *
     * @param  requestRecords Entity集合
     * @return requestRecordVOs VO集合
     */
    public static List<RequestRecordVO> toVOs(List<RequestRecord> requestRecords) {
        if (CollectionUtils.isEmpty(requestRecords)) {
            return Collections.emptyList();
        }
        List<RequestRecordVO> requestRecordVOs = new ArrayList<RequestRecordVO>(requestRecords.size());
        for (RequestRecord entity : requestRecords) {
            requestRecordVOs.add(toVO(entity));
        }
        /*判断是否为“分页”对象，需要将分页信息返回*/
        if (requestRecords instanceof Page) {
            Page tempPage = (Page) requestRecords;
            tempPage.clear();
            tempPage.addAll(requestRecordVOs);
            return tempPage;
        }
        return requestRecordVOs;
    }

    /**
     * 请求记录Entity TO ExportVO
     *
     * @param  requestRecord Entity
     * @return requestRecordExportVO ExportVO
     */
    public static RequestRecordExportVO toExportVO(RequestRecord requestRecord) {
        if (requestRecord == null) {
            return null;
        }
        RequestRecordExportVO requestRecordExportVO = new RequestRecordExportVO();
        BeanUtils.copyProperties(requestRecord, requestRecordExportVO);
        return requestRecordExportVO;
    }

    /**
     * 请求记录Entity TO ExportVO
     *
     * @param  requestRecords Entity集合
     * @return requestRecordExportVOs ExportVO集合
     */
    public static List<RequestRecordExportVO> toExportVOs(List<RequestRecord> requestRecords) {
        if (CollectionUtils.isEmpty(requestRecords)) {
            return Collections.emptyList();
        }
        List<RequestRecordExportVO> requestRecordExportVOs = new ArrayList<RequestRecordExportVO>(requestRecords.size());
        for (RequestRecord entity : requestRecords) {
            requestRecordExportVOs.add(toExportVO(entity));
        }
        return requestRecordExportVOs;
    }
}

