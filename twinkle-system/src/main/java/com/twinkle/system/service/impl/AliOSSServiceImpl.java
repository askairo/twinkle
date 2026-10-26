package com.twinkle.system.service.impl;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.GeneratePresignedUrlRequest;
import com.aliyun.oss.model.OSSObject;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyun.oss.model.PutObjectRequest;
import com.twinkle.common.config.AliOSSConfig;
import com.twinkle.common.server.OSSService;
import com.twinkle.common.utils.StringUtils;
import com.twinkle.common.utils.file.FileUtils;
import com.twinkle.common.config.AliOSSConfig;
import com.twinkle.common.server.OSSService;
import io.minio.messages.Item;
import lombok.SneakyThrows;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLDecoder;
import java.util.*;
import java.util.List;


@Service("aliOSSService")
@ConditionalOnProperty(name = "oss.provider", havingValue = "ali", matchIfMissing = true)
public class AliOSSServiceImpl implements OSSService {
    private static final Logger log = LoggerFactory.getLogger(AliOSSServiceImpl.class);
    @Autowired
    private AliOSSConfig ossConfig;

    /******************************  Operate Bucket Start  ******************************/

    /**
     * 启动SpringBoot容器的时候初始化Bucket
     * 如果没有Bucket则创建
     *
     * @param bucketName
     */
    @SneakyThrows(Exception.class)
    private void createBucket(String bucketName) {
        OSS ossClient = getOSSClient();
        if (!ossClient.doesBucketExist(bucketName)) {
            ossClient.createBucket(bucketName);
            // 设置Bucket的ACL
            ossClient.setBucketAcl(bucketName, com.aliyun.oss.model.CannedAccessControlList.Private);
        }
    }

    /**
     * 根据文件前置查询文件
     *
     * @param bucketName 存储桶
     * @param prefix     前缀
     * @param recursive  是否使用递归查询
     * @return MinioItem 列表
     */
    @SneakyThrows(Exception.class)
    public List<Item> getAllObjectsByPrefix(String bucketName,
                                            String prefix,
                                            boolean recursive) {
        List<Item> list = new ArrayList<>();

        return list;
    }

    /**
     * 打开对象流，将客户端生命周期绑定到返回流，不能在调用方读取前关闭连接。
     * @param bucketName 私有存储桶
     * @param objectName 对象标识
     * @return 调用方必须关闭的对象流，关闭时同时释放客户端
     */
    @Override
    public InputStream openObjectStream(String bucketName, String objectName) {
        OSS ossClient = getOSSClient();
        try {
            InputStream content = ossClient.getObject(bucketName, objectName).getObjectContent();
            if (content == null) {
                throw new IllegalStateException("文件读取流为空，请检查对象是否有效。");
            }
            return new FilterInputStream(content) {
                private boolean closed;

                /** 关闭对象流后释放客户端；重复关闭不会再次释放资源。 */
                @Override
                public synchronized void close() throws IOException {
                    if (closed) return;
                    closed = true;
                    try (Closeable releaseClient = ossClient::shutdown) {
                        super.close();
                    }
                }
            };
        } catch (RuntimeException | Error failure) {
            try {
                ossClient.shutdown();
            } catch (RuntimeException shutdownFailure) {
                failure.addSuppressed(shutdownFailure);
            }
            throw failure;
        }
    }

    /**
     * 使用MultipartFile进行文件上传
     *
     * @param bucketName  存储桶
     * @param file        文件名
     * @param objectName  对象名
     * @param contentType 类型
     * @return
     */
    @Override
    public void uploadFile(String bucketName, MultipartFile file, String objectName, String contentType) {
        try (InputStream inputStream = file.getInputStream()) {
            uploadFile(bucketName, objectName, file.getOriginalFilename(), inputStream);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 使用MultipartFile进行文件上传
     *
     * @param bucketName 存储桶
     * @param url        文件url
     * @param objectName 对象名
     * @return
     */
    @Override
    @SneakyThrows(Exception.class)
    public void uploadFileUrl(String bucketName, String url, String objectName) {
        URLConnection urlConnection = new URL(url).openConnection();
        InputStream inputStream = urlConnection.getInputStream();
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int nRead;
        byte[] data = new byte[1024];
        int totalLen = 0;
        while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
            totalLen += nRead;
            buffer.write(data, 0, nRead);
        }
        InputStream inputStream1 = new ByteArrayInputStream(buffer.toByteArray());
        try {
            OSS ossClient = getOSSClient();
            ossClient.putObject(bucketName, objectName, inputStream1);
        } catch (Exception e) {
            log.error("上传文件报错", e);
            throw new RuntimeException(e);
        } finally {
            inputStream1.close();
            inputStream.close();
        }
    }

    @Override
    public void uploadFile(String bucketName, String objectName, String originalFileName, InputStream inputStream) {
        try {
            OSS ossClient = getOSSClient();
            // 创建PutObjectRequest
            PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, objectName, inputStream);
            // 设置Content-Disposition，以便在下载时使用原始文件名
            ObjectMetadata metadata = new ObjectMetadata();
            String encodedFileName = FileUtils.percentEncode(originalFileName);
            metadata.setContentDisposition("attachment; filename=\"" + encodedFileName + "\"");
            putObjectRequest.setMetadata(metadata);
            // 上传文件
            ossClient.putObject(putObjectRequest);
            ossClient.shutdown();
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
    }


    /**
     * 获取文件外链
     *
     * @param bucketName 存储桶
     * @param objectName 文件名
     * @param expires    过期时间 （外链有效时间（单位：分钟））getObject
     * @return url
     */
    @SneakyThrows(Exception.class)
    public String getPresignedObjectUrl(String bucketName, String objectName, Integer expires) {
        // 设置过期时间
        Date expiration = new Date(new Date().getTime() + 60L * 1000 * expires);
        // 创建GeneratePresignedUrlRequest
        GeneratePresignedUrlRequest request = new GeneratePresignedUrlRequest(bucketName, objectName);
        request.setExpiration(expiration);
        OSS ossClient = getOSSClient(ossConfig.getEndpointPublic());
        // 生成预签名URL
        URL url = ossClient.generatePresignedUrl(request);
        ossClient.shutdown();
        return url.toString();
    }

    /**
     * 获得文件外链，默认有效期：24小时
     *
     * @param bucketName 桶名
     * @param objectName 文件名
     * @return url
     */
    @SneakyThrows(Exception.class)
    public String getPresignedObjectUrl(String bucketName, String objectName) {
        return getPresignedObjectUrl(bucketName, objectName, 1);
    }

    /**
     * 将URLDecoder编码转成UTF8
     *
     * @param str
     * @return
     * @throws UnsupportedEncodingException
     */
    public String getUtf8ByURLDecoder(String str) throws UnsupportedEncodingException {
        String url = str.replaceAll("%(?![0-9a-fA-F]{2})", "%25");
        return URLDecoder.decode(url, "UTF-8");
    }

    @Override
    public OSS getOSSClient() {
        return new OSSClientBuilder().build(ossConfig.getEndpoint(), ossConfig.getAccessKey(),
                ossConfig.getSecretKey());
    }

    @Override
    public OSS getOSSClient(String endpoint) {
        return new OSSClientBuilder().build(endpoint, ossConfig.getAccessKey(),
                                            ossConfig.getSecretKey());
    }

    @Override
    public String getImageBase64(String bucketName, String objectName) {
        OSSObject ossObject = getOSSClient().getObject(bucketName, objectName);
        String contentType = ossObject.getObjectMetadata().getContentType();
        String fileExtension = StringUtils.substringAfterLast(contentType, "/");
        try(InputStream inputStream = ossObject.getObjectContent()){
            BufferedImage image = ImageIO.read(inputStream);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            if (fileExtension.equalsIgnoreCase("jpg") || fileExtension.equalsIgnoreCase("jpeg")) { //重画一下，要么会变色
                BufferedImage tag;
                tag = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_BGR);
                Graphics g = tag.getGraphics();
                g.drawImage(image, 0, 0, null);
                g.dispose();
                image = tag;
            }
            ImageIO.write(image, fileExtension, baos);
            byte[] imageData = baos.toByteArray();
            return "data:"+contentType+";base64,"+Base64.getEncoder().encodeToString(imageData);
        } catch (IOException e) {
            log.error("ossObject:"+ossObject+"  bucketName:"+bucketName+" objectName:"+objectName+" contentType:"+contentType+" fileExtension:"+fileExtension+" 获取图片base64失败", e);
            throw new RuntimeException(e);
        }
    }
    @Override
    public String getFileBase64NoTop(String bucketName, String objectName) {
        OSSObject ossObject = getOSSClient().getObject(bucketName, objectName);
        String contentType = ossObject.getObjectMetadata().getContentType();
        String fileExtension = StringUtils.substringAfterLast(contentType, "/");

        try (InputStream inputStream = ossObject.getObjectContent()) {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int bytesRead;

            // 循环读取InputStream中的数据，直到没有更多数据可读
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                byteArrayOutputStream.write(buffer, 0, bytesRead);
            }

            // 将ByteArrayOutputStream中的数据转换为字节数组
            byte[] byteArray = byteArrayOutputStream.toByteArray();

            // 使用Base64编码字节数组
            return Base64.getEncoder().encodeToString(byteArray);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public void renameFileId(String oldFileId, String newFileId) {
        OSS ossClient = getOSSClient();
        try {
            // 1. 复制对象：将旧文件名的内容复制到新文件名
            ossClient.copyObject(ossConfig.getBucketName(), oldFileId, ossConfig.getBucketName(), newFileId);

            // 2. 删除原对象
            ossClient.deleteObject(ossConfig.getBucketName(), oldFileId);

            log.info("文件重命名成功：{} -> {}", oldFileId, newFileId);
        } catch (Exception e) {
            log.error("文件重命名失败：{} -> {}", oldFileId, newFileId, e);
            throw new RuntimeException("文件重命名失败：" +oldFileId, e);
        } finally {
            ossClient.shutdown();
        }
    }
}

