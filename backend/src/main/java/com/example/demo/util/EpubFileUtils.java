package com.example.demo.util;

import nl.siegmann.epublib.domain.Author;
import nl.siegmann.epublib.domain.Resource;
import nl.siegmann.epublib.domain.Spine;
import nl.siegmann.epublib.domain.TOCReference;
import nl.siegmann.epublib.epub.EpubReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * EPUB文件处理工具类，负责EPUB文件的读取和基本操作
 */
public class EpubFileUtils {
    
    private static final Logger logger = LoggerFactory.getLogger(EpubFileUtils.class);
    
    /**
     * 读取EPUB文件
     */
    public static nl.siegmann.epublib.domain.Book readEpubFile(MultipartFile file) throws IOException {
        return new EpubReader().readEpub(file.getInputStream());
    }
    
    /**
     * 从File对象创建MultipartFile
     */
    public static MultipartFile createMultipartFileFromFile(File file) throws IOException {
        byte[] fileContent = Files.readAllBytes(file.toPath());
        return new CustomMultipartFile(
            fileContent, 
            file.getName(), 
            "application/epub+zip"
        );
    }
    
    /**
     * 获取EPUB文件的作者信息
     */
    public static String getAuthorName(nl.siegmann.epublib.domain.Book epubBook) {
        List<Author> authors = epubBook.getMetadata().getAuthors();
        if (authors != null && !authors.isEmpty()) {
            return authors.get(0).getFirstname() + " " + authors.get(0).getLastname();
        }
        return "未知作者";
    }
    
    /**
     * 处理EPUB文件中的CSS资源
     */
    public static Map<String, String> processCssResources(nl.siegmann.epublib.domain.Book epubBook) {
        Map<String, Resource> resources = getAllResources(epubBook);
        Map<String, String> cssContents = new HashMap<>();
        
        for (Map.Entry<String, Resource> entry : resources.entrySet()) {
            String href = entry.getKey();
            Resource resource = entry.getValue();
            
            if (href != null && href.toLowerCase().endsWith(".css")) {
                try {
                    String cssContent = new String(resource.getData());
                    cssContents.put(href, cssContent);
                    logger.info("找到CSS资源: {}, 大小: {} 字节", href, cssContent.length());
                } catch (Exception e) {
                    logger.error("处理CSS资源失败: {}", href, e);
                }
            }
        }
        
        return cssContents;
    }
    
    /**
     * 从字节数组创建MultipartFile
     */
    public static MultipartFile createMultipartFileFromBytes(byte[] fileContent, String fileName) {
        return new CustomMultipartFile(fileContent, fileName, "application/epub+zip");
    }
    
    /**
     * 获取EPUB文件的作者信息
     */
    public static String getAuthorFromEpub(nl.siegmann.epublib.domain.Book epubBook) {
        List<Author> authors = epubBook.getMetadata().getAuthors();
        if (authors != null && !authors.isEmpty()) {
            return authors.get(0).getFirstname() + " " + authors.get(0).getLastname();
        }
        return "未知作者";
    }
    
    /**
     * 获取EPUB文件的总章节数
     */
    public static int getTotalChaptersFromEpub(nl.siegmann.epublib.domain.Book epubBook) {
        return epubBook.getSpine().size();
    }
    
    /**
     * 获取EPUB文件的目录结构
     */
    public static List<TOCReference> getTOCReferences(nl.siegmann.epublib.domain.Book epubBook) {
        return epubBook.getTableOfContents().getTocReferences();
    }
    
    /**
     * 获取EPUB文件的Spine结构
     */
    public static Spine getSpineFromEpub(nl.siegmann.epublib.domain.Book epubBook) {
        return epubBook.getSpine();
    }
    
    /**
     * 获取EPUB文件的所有资源
     */
    public static Map<String, Resource> getAllResources(nl.siegmann.epublib.domain.Book epubBook) {
        return epubBook.getResources().getResourceMap();
    }
    
    /**
     * 获取EPUB文件中的CSS资源
     */
    public static Map<String, String> extractCssResources(nl.siegmann.epublib.domain.Book epubBook) {
        Map<String, Resource> resources = getAllResources(epubBook);
        Map<String, String> cssContents = new HashMap<>();
        
        for (Map.Entry<String, Resource> entry : resources.entrySet()) {
            String href = entry.getKey();
            Resource resource = entry.getValue();
            
            if (href != null && href.toLowerCase().endsWith(".css")) {
                try {
                    String cssContent = new String(resource.getData());
                    cssContents.put(href, cssContent);
                    logger.info("找到CSS资源: {}, 大小: {} 字节", href, cssContent.length());
                } catch (Exception e) {
                    logger.error("处理CSS资源失败: {}", href, e);
                }
            }
        }
        
        return cssContents;
    }
    
    /**
     * 从资源中提取文本内容
     */
    public static String extractTextFromResource(Resource resource) throws IOException {
        return new String(resource.getData());
    }
    
    /**
     * 自定义的MultipartFile实现，用于将File转换为MultipartFile
     */
    public static class CustomMultipartFile implements MultipartFile {
        private final byte[] fileContent;
        private final String fileName;
        private final String contentType;
        
        public CustomMultipartFile(byte[] fileContent, String fileName, String contentType) {
            this.fileContent = fileContent;
            this.fileName = fileName;
            this.contentType = contentType;
        }
        
        @Override
        public String getName() {
            return fileName;
        }
        
        @Override
        public String getOriginalFilename() {
            return fileName;
        }
        
        @Override
        public String getContentType() {
            return contentType;
        }
        
        @Override
        public boolean isEmpty() {
            return fileContent == null || fileContent.length == 0;
        }
        
        @Override
        public long getSize() {
            return fileContent.length;
        }
        
        @Override
        public byte[] getBytes() throws IOException {
            return fileContent;
        }
        
        @Override
        public ByteArrayInputStream getInputStream() throws IOException {
            return new ByteArrayInputStream(fileContent);
        }
        
        @Override
        public void transferTo(java.io.File dest) throws IOException, IllegalStateException {
            try (java.io.FileOutputStream fos = new java.io.FileOutputStream(dest)) {
                fos.write(fileContent);
            }
        }
    }
}