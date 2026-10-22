package com.twinkle.system.service;

import com.twinkle.system.domain.vo.BizFile;
import com.twinkle.system.domain.vo.FileUploadRecordVo;
import io.minio.ObjectWriteResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

public interface IFileManager {
    /**
     *
     * @param file 文件对象
     * @return 文件ID
     */
    public String upload(MultipartFile file);

    /**
     *
     * @param bizFile 文件对象
     * @return 文件ID
     */
    public String upload(BizFile bizFile);

    /**
     *
     * @param fileUrl 文件对象
     * @return 文件ID
     */
    public String uploadByUrl(String fileUrl);

    public String uploadByUrl(String fileUrl,String fileName,String fileType);

    /**
     *
     * @param imageBase64 图片Base64
     * @param imageName 图片名称
     * @return 文件ID
     */
    public String uploadImage(String imageBase64, String imageName) ;
    /**
     *
     * @param inputStream 文件输入流
     * @param fileName 文件名称
     * @return 文件ID
     */
    public String upload(InputStream inputStream,String fileName);

    /**
     * 初始化分片上传
     *
     * @param fileName 文件名
     * @return 文件ID
     */
    String initMultipartUpload(String fileName);

    /**
     * 分片上传
     *
     * @param fileId 文件ID
     * @param partBytes 文件分片
     */
    void uploadPart(String fileId, byte[] partBytes);

    /**
     * 完成分片上传
     *
     * @param fileId 文件ID
     * @return 文件ID
     */
    String completeMultipartUpload(String fileId);

    /**
     * 中止分片上传
     * @param fileId 文件ID
     */
    void abortMultipartUpload(String fileId);

    /**
     *
     * @param fileId 文件ID
     */
    public Boolean removeFile(String fileId);

    /**
     *  获取文件外链
     * @param fileID 文件名
     * @param expires 有效期 单位：分钟
     * @return
     */
    public String getPresignedFileUrl(String fileID,Integer expires);

    /**
     * 获取文件外链 有效期默认60分钟
     * @param fileID 文件名
     * @return
     */
    public String getPresignedFileUrl(String fileID);

    /**
     *
     * @param fileId 文件ID
     * @return InputStream 输入流
     */
    public FileUploadRecordVo download(String fileId);

    /**
     *
     * @param fileId 文件ID
     * @return InputStream 文件输出流
     */
    public InputStream getObject(String fileId);

    /**
     * 获取图片base64编码
     * @param fileId 文件ID
     * @return 图片base64编码
     */
    public String getImageBase64(String fileId);

    /**
     * 获取文件base64编码
     * @param fileId 文件ID
     * @return 不包含头部data的图片base64编码
     */
    public String getFileBase64NoTop(String fileId);

    }

