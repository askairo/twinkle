package com.twinkle.system.service;

import java.util.List;
import com.twinkle.system.domain.FileUploadRecord;

/**
 * 系统文件上传记录Service接口
 * 
 * @author jackyfan
 * @date 2024-07-06
 */
public interface IFileUploadRecordService 
{
    /**
     * 查询系统文件上传记录
     * 
     * @param id 系统文件上传记录主键
     * @return 系统文件上传记录
     */
    public FileUploadRecord selectFileUploadRecordById(Long id);

    /**
     * 查询系统文件上传记录列表
     * 
     * @param fileUploadRecord 系统文件上传记录
     * @return 系统文件上传记录集合
     */
    public List<FileUploadRecord> selectFileUploadRecordList(FileUploadRecord fileUploadRecord);

    /**
     * 新增系统文件上传记录
     * 
     * @param fileUploadRecord 系统文件上传记录
     * @return 结果
     */
    public int insertFileUploadRecord(FileUploadRecord fileUploadRecord);

    /**
     * 修改系统文件上传记录
     * 
     * @param fileUploadRecord 系统文件上传记录
     * @return 结果
     */
    public int updateFileUploadRecord(FileUploadRecord fileUploadRecord);

    /**
     * 批量删除系统文件上传记录
     * 
     * @param ids 需要删除的系统文件上传记录主键集合
     * @return 结果
     */
    public int deleteFileUploadRecordByIds(Long[] ids);

    /**
     * 删除系统文件上传记录信息
     * 
     * @param id 系统文件上传记录主键
     * @return 结果
     */
    public int deleteFileUploadRecordById(Long id);

    /**
     *
     * @param fileId
     * @return
     */
    public int deleteFileUploadRecordByFileId(String fileId);

    /**
     * 查询系统文件上传记录
     *
     * @param fileId 系统文件上传记录主键
     * @return 系统文件上传记录
     */
    public FileUploadRecord selectFileUploadRecordByFileId(String fileId);

}

