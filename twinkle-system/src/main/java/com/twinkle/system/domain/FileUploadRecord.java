package com.twinkle.system.domain;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.twinkle.common.core.domain.BaseEntity;

/**
 * 系统文件上传记录对象 sys_file_upload_record
 * 
 * @author twinkle
 * @date 2026-10-26
 */
@Data
@ExcelIgnoreUnannotated
public class FileUploadRecord extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 文件ID */
    @ExcelProperty("文件ID")
    private String fileId;

    /** 文件名称 */
    @ExcelProperty("文件名称")
    private String fileName;

    /** 存储桶 */
    @ExcelProperty("存储桶")
    private String bucketName;

    /** 是否删除 */
    @ExcelProperty("是否删除")
    private Integer isDel;
    /**文件类型
     * */
    private String contentType;


    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("fileId", getFileId())
            .append("fileName", getFileName())
            .append("bucketName", getBucketName())
            .append("isDel", getIsDel())
            .append("createTime", getCreateTime())
            .append("createBy", getCreateBy())
            .append("updateTime", getUpdateTime())
            .append("updateBy", getUpdateBy())
            .toString();
    }
}

