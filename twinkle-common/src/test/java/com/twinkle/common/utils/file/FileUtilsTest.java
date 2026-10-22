package com.twinkle.common.utils.file;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * FileUtils 工具类单元测试
 */
public class FileUtilsTest {

    /**
     * 测试 extractSafeFileExtension 方法 - 正常文件扩展名
     */
    @Test
    public void testExtractSafeFileExtension_NormalCases() {
        // 测试常见文件扩展名
        assertEquals("jpg", FileUtils.extractSafeFileExtension("image.jpg"));
        assertEquals("png", FileUtils.extractSafeFileExtension("photo.png"));
        assertEquals("gif", FileUtils.extractSafeFileExtension("animation.gif"));
        assertEquals("bmp", FileUtils.extractSafeFileExtension("picture.bmp"));
        assertEquals("pdf", FileUtils.extractSafeFileExtension("document.pdf"));
        assertEquals("txt", FileUtils.extractSafeFileExtension("file.txt"));
        assertEquals("xlsx", FileUtils.extractSafeFileExtension("data.xlsx"));
        assertEquals("docx", FileUtils.extractSafeFileExtension("report.docx"));
    }

    /**
     * 测试 extractSafeFileExtension 方法 - URL 格式的文件
     */
    @Test
    public void testExtractSafeFileExtension_UrlCases() {
        // 测试 URL 中的文件扩展名
        assertEquals("jpg", FileUtils.extractSafeFileExtension("https://example.com/image.jpg"));
        assertEquals("png", FileUtils.extractSafeFileExtension("http://oss.aliyun.com/file/photo.png"));
        assertEquals("pdf", FileUtils.extractSafeFileExtension("/profile/upload/2024/document.pdf"));
        assertEquals("xlsx", FileUtils.extractSafeFileExtension("C:\\Users\\data\\report.xlsx"));
    }

    /**
     * 测试 extractSafeFileExtension 方法 - 带参数的 URL（应过滤参数）
     */
    @Test
    public void testExtractSafeFileExtension_UrlWithParameters() {
        // 测试 URL 参数被过滤
        assertEquals("jpg", FileUtils.extractSafeFileExtension("image.jpg?width=100&height=200"));
        assertEquals("png", FileUtils.extractSafeFileExtension("photo.png?v=1.0.2"));
        assertEquals("gif", FileUtils.extractSafeFileExtension("animation.gif?t=1234567890"));
        assertEquals("pdf", FileUtils.extractSafeFileExtension("document.pdf?download=true"));
        assertEquals("png", FileUtils.extractSafeFileExtension("photo.png#version.2"));
        assertEquals("", FileUtils.extractSafeFileExtension("https://example.com/no-extension"));
    }

    /**
     * 测试 extractSafeFileExtension 方法 - 包含异常符号的情况（如%22）
     */
    @Test
    public void testExtractSafeFileExtension_WithSpecialCharacters() {
        // 测试过滤异常符号
        assertEquals("jpg", FileUtils.extractSafeFileExtension("image.jpg%22"));
        assertEquals("png", FileUtils.extractSafeFileExtension("photo.png%20"));
        assertEquals("gif", FileUtils.extractSafeFileExtension("animation.gif%2F"));
        assertEquals("pdf", FileUtils.extractSafeFileExtension("document.pdf%3F"));
        
        // 测试中间有特殊字符的情况（应该只取第一个字母数字段）
        assertEquals("jpg", FileUtils.extractSafeFileExtension("image.jpg%22suffix"));
        assertEquals("png", FileUtils.extractSafeFileExtension("photo.png_test"));
    }

    /**
     * 测试 extractSafeFileExtension 方法 - 无扩展名的情况
     */
    @Test
    public void testExtractSafeFileExtension_NoExtension() {
        // 测试没有扩展名的情况
        assertEquals("", FileUtils.extractSafeFileExtension("filename"));
        assertEquals("", FileUtils.extractSafeFileExtension("path/to/file"));
        assertEquals("", FileUtils.extractSafeFileExtension(""));
        assertEquals("", FileUtils.extractSafeFileExtension(null));
    }

    /**
     * 测试 extractSafeFileExtension 方法 - 空字符串和 null
     */
    @Test
    public void testExtractSafeFileExtension_EmptyAndNull() {
        assertEquals("", FileUtils.extractSafeFileExtension(""));
        assertEquals("", FileUtils.extractSafeFileExtension(null));
        assertEquals("", FileUtils.extractSafeFileExtension("   "));
    }

    /**
     * 测试 extractSafeFileExtension 方法 - 多个点号的情况
     */
    @Test
    public void testExtractSafeFileExtension_MultipleDots() {
        // 测试多个点号，应取最后一个点号后的内容
        assertEquals("gz", FileUtils.extractSafeFileExtension("archive.tar.gz"));
        assertEquals("jpg", FileUtils.extractSafeFileExtension("my.photo.jpg"));
        assertEquals("pdf", FileUtils.extractSafeFileExtension("test.file.name.pdf"));
    }

    /**
     * 测试 extractSafeFileExtension 方法 - 扩展名包含空格的情况
     */
    @Test
    public void testExtractSafeFileExtension_WithSpaces() {
        // 测试扩展名前后有空格的情况
        assertEquals("jpg", FileUtils.extractSafeFileExtension("image. jpg"));
        assertEquals("png", FileUtils.extractSafeFileExtension("photo.png "));
        assertEquals("gif", FileUtils.extractSafeFileExtension("animation. gif "));
    }

    /**
     * 测试 extractSafeFileExtension 方法 - 非法扩展名（非字母数字）
     */
    @Test
    public void testExtractSafeFileExtension_InvalidExtension() {
        // 测试扩展名包含非字母数字字符，应该返回空或仅字母数字部分
        assertEquals("", FileUtils.extractSafeFileExtension("file.%E2%80%8B"));
        assertEquals("", FileUtils.extractSafeFileExtension("file.."));
        assertEquals("jpg", FileUtils.extractSafeFileExtension("file.jpg!"));
    }

    /**
     * 测试 extractSafeFileExtension 方法 - 中文文件名
     */
    @Test
    public void testExtractSafeFileExtension_ChineseFilename() {
        // 测试中文文件名的扩展名
        assertEquals("jpg", FileUtils.extractSafeFileExtension("图片.jpg"));
        assertEquals("png", FileUtils.extractSafeFileExtension("照片.png"));
        assertEquals("pdf", FileUtils.extractSafeFileExtension("文档.pdf"));
        assertEquals("xlsx", FileUtils.extractSafeFileExtension("数据表格.xlsx"));
    }

    /**
     * 测试 extractSafeFileExtension 方法 - 大小写混合扩展名
     */
    @Test
    public void testExtractSafeFileExtension_MixedCase() {
        // 测试大小写混合的扩展名
        assertEquals("JPG", FileUtils.extractSafeFileExtension("image.JPG"));
        assertEquals("Png", FileUtils.extractSafeFileExtension("photo.Png"));
        assertEquals("PDF", FileUtils.extractSafeFileExtension("document.PDF"));
        assertEquals("Txt", FileUtils.extractSafeFileExtension("file.Txt"));
    }

    /**
     * 测试 extractSafeFileExtension 方法 - 边界情况
     */
    @Test
    public void testExtractSafeFileExtension_EdgeCases() {
        // 测试以点开头的情况
        assertEquals("hidden", FileUtils.extractSafeFileExtension(".hidden"));
        
        // 测试只有点号的情况
        assertEquals("", FileUtils.extractSafeFileExtension("file."));
        assertEquals("", FileUtils.extractSafeFileExtension("."));
        
        // 测试多个连续点号
        assertEquals("", FileUtils.extractSafeFileExtension("file..."));
        assertEquals("jpg", FileUtils.extractSafeFileExtension("file..jpg"));
    }
}

