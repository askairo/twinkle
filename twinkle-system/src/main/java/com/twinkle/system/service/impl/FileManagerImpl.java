package com.twinkle.system.service.impl;

import com.aliyun.oss.OSS;
import com.aliyun.oss.model.*;
import com.twinkle.common.config.AliOSSConfig;
import com.twinkle.common.server.OSSService;
import com.twinkle.common.utils.DateUtils;
import com.twinkle.common.utils.SecurityUtils;
import com.twinkle.common.utils.file.FileUtils;
import com.twinkle.common.utils.uuid.IdUtils;
import com.twinkle.system.domain.FileUploadRecord;
import com.twinkle.system.domain.vo.BizFile;
import com.twinkle.system.domain.vo.FileUploadRecordVo;
import com.twinkle.system.service.IFileManager;
import com.twinkle.system.service.IFileUploadRecordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


@Service
public class FileManagerImpl implements IFileManager {
    private static final Logger log = LoggerFactory.getLogger(FileManagerImpl.class);
    private static final Map<String, MultipartUploadContext> MULTIPART_CONTEXT = new ConcurrentHashMap<>();
    @Autowired
    private OSSService ossService;
    @Autowired
    private IFileUploadRecordService fileUploadRecordService;
    @Autowired
    private AliOSSConfig ossConfig;
    public static final Integer EXPIRES = 5*365*24*60;

    public String upload(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {
            String fileName = file.getOriginalFilename();
            String contentType = file.getContentType();
            BizFile bizFile =
                    BizFile.builder().fileName(fileName).contentType(contentType).inputStream(inputStream).build();
            return this.upload(bizFile);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public String upload(BizFile bizFile) {
        //原始文件名
        String fileName = bizFile.getFileName();
        String fileExtension = FileUtils.extractSafeFileExtension(fileName);
        String fileId = IdUtils.generateFileId() + "." + fileExtension;
        /*上传文件到OSS服务器*/
        ossService.uploadFile(ossConfig.getBucketName(), fileId, fileName, bizFile.getInputStream());
        String createBy = "admin";
        try {
            if (SecurityUtils.getUsername() != null) {
                createBy = SecurityUtils.getUsername();
            }
        } catch (Exception e) {
            log.warn("获取当前用户名失败，使用默认用户名amdin。");
        }
        /*新增文件上传记录*/
        FileUploadRecord fileUploadRecord = new FileUploadRecord();
        fileUploadRecord.setFileId(fileId);
        fileUploadRecord.setFileName(fileName);
        fileUploadRecord.setCreateBy(createBy);
        fileUploadRecord.setBucketName(ossConfig.getBucketName());
        fileUploadRecord.setContentType(bizFile.getContentType());
        fileUploadRecordService.insertFileUploadRecord(fileUploadRecord);
        return fileId;
    }

    public String uploadByUrl(String fileUrl) {
        //原始文件名
        String fileExtension = FileUtils.extractSafeFileExtension(fileUrl);
        return uploadByUrl(fileUrl, fileUrl,fileExtension);
    }
    public String uploadByUrl(String fileUrl,String fileName,String fileType){
        //原始文件名
        String fileId = IdUtils.generateFileId()+ "." + fileType;
        /*上传文件到minio服务器*/
        ossService.uploadFileUrl(ossConfig.getBucketName(), fileUrl, fileId);
        String createBy = "admin";
        try {
            if (SecurityUtils.getUsername() != null) {
                createBy = SecurityUtils.getUsername();
            }
        } catch (Exception ignored) {

        }

        /*新增文件上传记录*/
        FileUploadRecord fileUploadRecord = new FileUploadRecord();
        fileUploadRecord.setFileId(fileId);
        fileUploadRecord.setFileName(fileName);
        fileUploadRecord.setCreateBy(createBy);
        fileUploadRecord.setBucketName(ossConfig.getBucketName());
        fileUploadRecordService.insertFileUploadRecord(fileUploadRecord);
        return fileId;
    }


    @Override
    public String uploadImage(String imageBase64, String imageName) {
        return "未实现";
    }

    /**
     * @param inputStream 调用方负责关闭的生成文件流
     * @param fileName 原始名称，用于记录MIME和下载名称
     * @return 私有文件标识
     */
    @Override
    public String upload(InputStream inputStream, String fileName) {
        // 生成文件id
        String fileExtension = FileUtils.extractSafeFileExtension(fileName);
        String fileId = IdUtils.generateFileId()+ "." + fileExtension;

        // 上传文件到oss服务器
        ossService.uploadFile(ossConfig.getBucketName(), fileId, fileName, inputStream);

        // 新增文件上传记录
        FileUploadRecord fileUploadRecord = new FileUploadRecord();
        fileUploadRecord.setFileId(fileId);
        fileUploadRecord.setFileName(fileName);
        fileUploadRecord.setCreateBy(SecurityUtils.getUsername());
        fileUploadRecord.setContentType(org.springframework.http.MediaTypeFactory.getMediaType(fileName).map(Object::toString).orElse("application/octet-stream"));
        fileUploadRecord.setBucketName(ossConfig.getBucketName());
        fileUploadRecordService.insertFileUploadRecord(fileUploadRecord);
        return fileId;
    }



    @Override
    public String initMultipartUpload(String fileName) {
        String fileExtension = FileUtils.extractSafeFileExtension(fileName);
        String fileId = IdUtils.generateFileId() + "." + fileExtension;
        String bucketName = ossConfig.getBucketName();

        OSS ossClient = ossService.getOSSClient();
        try {
            InitiateMultipartUploadRequest initRequest = new InitiateMultipartUploadRequest(bucketName, fileId);
            InitiateMultipartUploadResult initResult = ossClient.initiateMultipartUpload(initRequest);
            MultipartUploadContext context = new MultipartUploadContext(fileName, bucketName, initResult.getUploadId());
            MULTIPART_CONTEXT.put(fileId, context);
            return fileId;
        } finally {
            ossClient.shutdown();
        }
    }

    @Override
    public void uploadPart(String fileId, byte[] partBytes) {
        MultipartUploadContext context = MULTIPART_CONTEXT.get(fileId);
        if (context == null) {
            throw new IllegalStateException("multipart upload not initialized: " + fileId);
        }
        if (partBytes == null || partBytes.length == 0) {
            throw new IllegalArgumentException("partBytes must not be empty");
        }

        OSS ossClient = ossService.getOSSClient();
        try (ByteArrayInputStream is = new ByteArrayInputStream(partBytes)) {
            UploadPartRequest request = new UploadPartRequest();
            request.setBucketName(context.bucketName);
            request.setKey(fileId);
            request.setUploadId(context.uploadId);
            request.setInputStream(is);
            request.setPartSize(partBytes.length);
            request.setPartNumber(context.nextPartNumber++);
            UploadPartResult result = ossClient.uploadPart(request);
            context.partETags.add(result.getPartETag());
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            ossClient.shutdown();
        }
    }

    @Override
    public String completeMultipartUpload(String fileId) {
        MultipartUploadContext context = MULTIPART_CONTEXT.remove(fileId);
        if (context == null) {
            throw new IllegalStateException("multipart upload not initialized: " + fileId);
        }

        OSS ossClient = ossService.getOSSClient();
        try {
            CompleteMultipartUploadRequest completeRequest =
                    new CompleteMultipartUploadRequest(context.bucketName, fileId, context.uploadId, context.partETags);
            ossClient.completeMultipartUpload(completeRequest);
            insertFileUploadRecord(fileId, context.fileName, context.bucketName);
            return fileId;
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            ossClient.shutdown();
        }
    }

    @Override
    public void abortMultipartUpload(String fileId) {
        MultipartUploadContext context = MULTIPART_CONTEXT.remove(fileId);
        if (context == null) {
            return;
        }

        OSS ossClient = ossService.getOSSClient();
        try {
            ossClient.abortMultipartUpload(new AbortMultipartUploadRequest(context.bucketName, fileId, context.uploadId));
        } finally {
            ossClient.shutdown();
        }
    }
    @Override
    public Boolean removeFile(String fileId) {
        fileUploadRecordService.deleteFileUploadRecordByFileId(fileId);
        return true;
    }

    @Override
    public String getPresignedFileUrl(String fileID, Integer expires) {
        return ossService.getPresignedObjectUrl(ossConfig.getBucketName(), fileID, expires);
    }

    @Override
    public String getPresignedFileUrl(String fileID) {
        return getPresignedFileUrl(fileID, 60);
    }

    @Override
    public FileUploadRecordVo download(String fileId) {
        FileUploadRecord fileUploadRecord = fileUploadRecordService.selectFileUploadRecordByFileId(fileId);
        String fileName = fileId, contentType = null, bucketName = ossConfig.getBucketName();
        if (fileUploadRecord != null && fileUploadRecord.getFileName() != null) {
            fileName = fileUploadRecord.getFileName();
        }
        if (fileUploadRecord != null && fileUploadRecord.getContentType() != null) {
            contentType = fileUploadRecord.getContentType();
        }
        if (fileUploadRecord != null && fileUploadRecord.getBucketName() != null) {
            bucketName = fileUploadRecord.getBucketName();
        }
        FileUploadRecordVo fileUploadRecordVo = new FileUploadRecordVo();
        fileUploadRecordVo.setFileName(fileName);
        fileUploadRecordVo.setContentType(contentType);
        fileUploadRecordVo.setBucketName(bucketName);
        return fileUploadRecordVo;
    }

    /**
     * 经存储提供者打开流；业务读取授权由上层文件AppService检查。
     * @param fileId 对象标识
     * @return 由调用方关闭的对象流
     */
    @Override
    public InputStream getObject(String fileId) {
        return ossService.openObjectStream(ossConfig.getBucketName(), fileId);
    }

    @Override
    public String getImageBase64(String fileId) {
        return ossService.getImageBase64(ossConfig.getBucketName(), fileId);
    }

    @Override
    public String getFileBase64NoTop(String fileId) {
        return ossService.getFileBase64NoTop(ossConfig.getBucketName(), fileId);
    }

    private String generateFileId() {
        return DateUtils.dateTimeNow(DateUtils.YYYY) + "/" + DateUtils.dateTimeNow(DateUtils.YYYY_MM) + "/" + DateUtils.dateTimeNow(DateUtils.YYYY_MM_DD) + "/" + IdUtils.fastUUID();
    }

    private void insertFileUploadRecord(String fileId, String fileName, String bucketName) {
        FileUploadRecord fileUploadRecord = new FileUploadRecord();
        fileUploadRecord.setFileId(fileId);
        fileUploadRecord.setFileName(fileName);
        fileUploadRecord.setCreateBy(SecurityUtils.getUsername());
        fileUploadRecord.setBucketName(bucketName);
        fileUploadRecordService.insertFileUploadRecord(fileUploadRecord);
    }

    private static class MultipartUploadContext {
        private final String fileName;
        private final String bucketName;
        private final String uploadId;
        private final List<PartETag> partETags = new ArrayList<>();
        private int nextPartNumber = 1;

        private MultipartUploadContext(String fileName, String bucketName, String uploadId) {
            this.fileName = fileName;
            this.bucketName = bucketName;
            this.uploadId = uploadId;
        }
    }
}

