package com.twinkle.system.service.impl;

import java.util.List;
import com.twinkle.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.twinkle.system.mapper.FileUploadRecordMapper;
import com.twinkle.system.domain.FileUploadRecord;
import com.twinkle.system.service.IFileUploadRecordService;

/**
 * 系统文件上传记录Service业务层处理
 * 
 * @author jackyfan
 * @date 2024-07-06
 */
@Service
public class FileUploadRecordServiceImpl implements IFileUploadRecordService 
{
    @Autowired
    private FileUploadRecordMapper fileUploadRecordMapper;

    /**
     * 查询系统文件上传记录
     * 
     * @param id 系统文件上传记录主键
     * @return 系统文件上传记录
     */
    @Override
    public FileUploadRecord selectFileUploadRecordById(Long id)
    {
        return fileUploadRecordMapper.selectFileUploadRecordById(id);
    }

    /**
     * 查询系统文件上传记录列表
     * 
     * @param fileUploadRecord 系统文件上传记录
     * @return 系统文件上传记录
     */
    @Override
    public List<FileUploadRecord> selectFileUploadRecordList(FileUploadRecord fileUploadRecord)
    {
        return fileUploadRecordMapper.selectFileUploadRecordList(fileUploadRecord);
    }

    /**
     * 新增系统文件上传记录
     * 
     * @param fileUploadRecord 系统文件上传记录
     * @return 结果
     */
    @Override
    public int insertFileUploadRecord(FileUploadRecord fileUploadRecord)
    {
        fileUploadRecord.setCreateTime(DateUtils.getNowDate());
        return fileUploadRecordMapper.insertFileUploadRecord(fileUploadRecord);
    }

    /**
     * 修改系统文件上传记录
     * 
     * @param fileUploadRecord 系统文件上传记录
     * @return 结果
     */
    @Override
    public int updateFileUploadRecord(FileUploadRecord fileUploadRecord)
    {
        fileUploadRecord.setUpdateTime(DateUtils.getNowDate());
        return fileUploadRecordMapper.updateFileUploadRecord(fileUploadRecord);
    }

    /**
     * 批量删除系统文件上传记录
     * 
     * @param ids 需要删除的系统文件上传记录主键
     * @return 结果
     */
    @Override
    public int deleteFileUploadRecordByIds(Long[] ids)
    {
        return fileUploadRecordMapper.deleteFileUploadRecordByIds(ids);
    }

    /**
     * 删除系统文件上传记录信息
     * 
     * @param id 系统文件上传记录主键
     * @return 结果
     */
    @Override
    public int deleteFileUploadRecordById(Long id)
    {
        return fileUploadRecordMapper.deleteFileUploadRecordById(id);
    }

    @Override
    public int deleteFileUploadRecordByFileId(String fileId) {
        return 0;
    }

    @Override
    public FileUploadRecord selectFileUploadRecordByFileId(String fileId) {
        return fileUploadRecordMapper.selectFileUploadRecordByFileId(fileId);
    }
}

