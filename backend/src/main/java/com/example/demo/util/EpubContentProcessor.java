package com.example.demo.util;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.ObjectMetadata;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Attribute;
import org.jsoup.nodes.Attributes;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * EPUB内容处理工具类，负责HTML内容的清理和转换
 */
@Component
public class EpubContentProcessor {
    
    private static final Logger logger = LoggerFactory.getLogger(EpubContentProcessor.class);
    
    @Value("${aliyun.oss.endpoint}")
    private String endpoint;
    
    @Value("${aliyun.oss.access-key-id}")
    private String accessKeyId;
    
    @Value("${aliyun.oss.access-key-secret}")
    private String accessKeySecret;
    
    @Value("${aliyun.oss.bucket-name}")
    private String bucketName;
    
    /**
     * 从HTML内容中提取纯文本
     */
    public static String extractTextFromHtml(String html) {
        if (html == null || html.trim().isEmpty()) {
            return "";
        }
        Document doc = Jsoup.parse(html);
        return doc.text();
    }
    
    /**
     * 从HTML内容中提取标题
     */
    public static String extractTitleFromHtml(String html) {
        if (html == null || html.trim().isEmpty()) {
            return "未命名章节";
        }
        Document doc = Jsoup.parse(html);
        Elements titleElements = doc.select("h1, h2, h3, title");
        if (!titleElements.isEmpty()) {
            return titleElements.first().text();
        }
        return "未命名章节";
    }
    
    /**
     * 清理HTML内容，移除不安全的标签和属性
     */
    public static String cleanHtmlContent(String html) {
        return cleanHtmlContent(html, null);
    }
    
    /**
     * 清理HTML内容，移除不安全的标签和属性，并处理外部CSS
     */
    public static String cleanHtmlContent(String html, Map<String, String> cssContents) {
        if (html == null || html.trim().isEmpty()) {
            return "";
        }
        
        Document doc = Jsoup.parse(html);
        
        // 移除脚本标签
        doc.select("script").remove();
        
        // 移除可能的安全风险标签
        doc.select("iframe, object, embed, form, input, button, select, textarea").remove();
        
        // 处理外部CSS链接
        if (cssContents != null && !cssContents.isEmpty()) {
            Elements linkElements = doc.select("link[rel=stylesheet]");
            for (Element link : linkElements) {
                String href = link.attr("href");
                if (cssContents.containsKey(href)) {
                    // 将外部CSS转换为内联样式
                    Element style = doc.createElement("style");
                    style.text(cssContents.get(href));
                    link.replaceWith(style);
                    logger.debug("将外部CSS {} 转换为内联样式", href);
                }
            }
        }
        
        // 禁用超链接，将其转换为普通文本
        Elements aElements = doc.select("a[href]");
        for (Element link : aElements) {
            // 获取链接文本
            String linkText = link.text();
            // 创建新的span元素替换链接
            Element span = doc.createElement("span");
            span.text(linkText);
            // 移除硬编码的黑色样式，让文本使用默认样式
            // 替换原链接元素
            link.replaceWith(span);
        }
        
        // 移除有安全风险的属性，保留其他所有属性包括style
        Elements elements = doc.select("*");
        for (Element element : elements) {
            if (element == null) {
                continue;
            }
            
            // 移除有安全风险的属性
            element.removeAttr("onclick");
            element.removeAttr("onload");
            element.removeAttr("onerror");
            element.removeAttr("onmouseover");
            element.removeAttr("onmouseout");
            element.removeAttr("javascript:");
        }
        
        // 如果body为空或者没有内容，返回原始文本内容
        if (doc.body() == null || doc.body().html().trim().isEmpty()) {
            return "<p>" + doc.text() + "</p>";
        }
        
        return doc.body().html();
    }
    
    /**
     * 移除TOC标题在内容文本中的重复
     */
    public static String removeDuplicateTitle(String contentText, String chapterTitle) {
        if (contentText != null && chapterTitle != null && contentText.startsWith(chapterTitle)) {
            return contentText.substring(chapterTitle.length()).trim();
        }
        return contentText;
    }
    
    /**
     * 检查标签是否被允许
     */
    public static boolean isAllowedTag(String tag) {
        String[] allowedTags = {
            "html", "head", "title", "meta", "link", "style",
            "body", "section", "nav", "article", "aside", "header", "footer",
            "h1", "h2", "h3", "h4", "h5", "h6",
            "p", "br", "hr",
            "ul", "ol", "li", "dl", "dt", "dd",
            "div", "span",
            "a", "img",
            "table", "thead", "tbody", "tfoot", "tr", "th", "td", "caption", "colgroup", "col",
            "blockquote", "pre", "code",
            "em", "strong", "i", "b", "u", "s", "strike", "del", "ins", "small", "sub", "sup",
            "figure", "figcaption"
        };
        
        for (String allowedTag : allowedTags) {
            if (allowedTag.equalsIgnoreCase(tag)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 检查属性是否被允许
     */
    public static boolean isAllowedAttribute(String attr) {
        String[] allowedAttributes = {
            "id", "class", "style",
            "href", "title", "alt", "src", "width", "height",
            "colspan", "rowspan", "align", "valign",
            "type", "value", "name", "placeholder", "disabled", "checked", "selected",
            "data-*"
        };
        
        for (String allowedAttr : allowedAttributes) {
            if (allowedAttr.equalsIgnoreCase(attr)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 处理HTML中的图片，上传到阿里云OSS并替换src
     * @param html HTML内容
     * @param epubBook EPUB书籍对象，用于获取资源
     * @return 处理后的HTML内容和封面图片URL
     */
    public ImageProcessResult processImagesInHtml(String html, nl.siegmann.epublib.domain.Book epubBook) {
        if (html == null || html.trim().isEmpty()) {
            return new ImageProcessResult(html, null);
        }
        
        Document doc = Jsoup.parse(html);
        Elements imgElements = doc.select("img");
        String coverImageUrl = null;
        
        // 需要删除的图片元素列表
        List<Element> elementsToRemove = new ArrayList<>();
        
        for (Element img : imgElements) {
            String src = img.attr("src");
            if (src == null || src.trim().isEmpty()) {
                elementsToRemove.add(img);
                continue;
            }
            
            try {
                String newSrc = uploadImageToOss(src, epubBook);
                if (newSrc == null) {
                    // 如果上传失败，标记为需要删除
                    elementsToRemove.add(img);
                } else {
                    img.attr("src", newSrc);
                    
                    // 为图片添加CSS样式，设置最大宽度和高度为80%
                    String existingStyle = img.attr("style");
                    if (existingStyle == null || existingStyle.trim().isEmpty()) {
                        img.attr("style", "max-width: 80%; max-height: 80%;");
                    } else {
                        // 如果已有样式，追加新样式
                        img.attr("style", existingStyle + "; max-width: 80%; max-height: 80%;");
                    }
                    
                    // 第一个图片作为封面
                    if (coverImageUrl == null) {
                        coverImageUrl = newSrc;
                    }
                }
            } catch (Exception e) {
                logger.error("上传图片到OSS失败: {}", e.getMessage());
                // 上传失败，标记为需要删除
                elementsToRemove.add(img);
            }
        }
        
        // 删除标记的图片元素
        for (Element img : elementsToRemove) {
            String src = img.attr("src");
            logger.warn("删除无法处理的图片标签: {}", src);
            img.remove();
        }
        
        return new ImageProcessResult(doc.body().html(), coverImageUrl);
    }
    
    /**
     * 处理HTML中的图片，上传到阿里云OSS并替换src（重载方法，不传递epubBook）
     * @param html HTML内容
     * @return 处理后的HTML内容和封面图片URL
     */
    public ImageProcessResult processImagesInHtml(String html) {
        return processImagesInHtml(html, null);
    }
    
    /**
     * 上传图片到阿里云OSS
     * @param imageSrc 图片src，可能是base64编码或相对路径
     * @param epubBook EPUB书籍对象，用于获取资源
     * @return OSS图片URL，如果找不到图片则返回null
     */
    private String uploadImageToOss(String imageSrc, nl.siegmann.epublib.domain.Book epubBook) throws IOException {
        byte[] imageBytes;
        String fileExtension;
        
        if (imageSrc.startsWith("data:image/")) {
            // 处理base64编码的图片
            String base64Data = imageSrc.substring(imageSrc.indexOf(',') + 1);
            imageBytes = Base64.getDecoder().decode(base64Data);
            
            // 从data URL中提取文件扩展名
            String mimeType = imageSrc.substring(5, imageSrc.indexOf(';'));
            fileExtension = mimeType.replace("image/", "");
        } else {
            // 处理相对路径图片 - 从EPUB资源中读取
            if (imageSrc.startsWith("http://") || imageSrc.startsWith("https://")) {
                // 已经是完整的URL，直接返回
                return imageSrc;
            }
            
            // 尝试从EPUB资源中获取图片
            if (epubBook != null) {
                // 首先尝试直接获取
                nl.siegmann.epublib.domain.Resource resource = epubBook.getResources().getByHref(imageSrc);
                
                if (resource == null) {
                    // 如果直接获取失败，尝试递归查找
                    resource = findResourceRecursively(epubBook, imageSrc);
                }
                
                if (resource != null) {
                    imageBytes = resource.getData();
                    // 从文件名中提取扩展名
                    int dotIndex = imageSrc.lastIndexOf('.');
                    if (dotIndex > 0) {
                        fileExtension = imageSrc.substring(dotIndex + 1);
                    } else {
                        // 默认扩展名
                        fileExtension = "jpg";
                    }
                    logger.info("从EPUB资源中读取图片: {}", imageSrc);
                } else {
                    logger.warn("无法在EPUB资源中找到图片: {}", imageSrc);
                    return null; // 返回null表示找不到图片
                }
            } else {
                // 没有提供epubBook，无法处理相对路径
                logger.warn("未提供EPUB书籍对象，无法处理相对路径图片: {}", imageSrc);
                return null;
            }
        }
        
        // 生成唯一文件名
        String fileName = "epub-images/" + UUID.randomUUID().toString() + "." + fileExtension;
        
        // 创建OSS客户端
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
        
        try {
            // 设置元数据
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(imageBytes.length);
            metadata.setContentType("image/" + fileExtension);
            
            // 上传文件
            ossClient.putObject(bucketName, fileName, new ByteArrayInputStream(imageBytes), metadata);
            
            // 返回文件的公共访问URL
            return "https://" + bucketName + "." + endpoint + "/" + fileName;
        } finally {
            // 关闭OSS客户端
            ossClient.shutdown();
        }
    }
    
    /**
     * 递归查找EPUB资源中的图片
     * @param epubBook EPUB书籍对象
     * @param imageSrc 图片路径
     * @return 找到的资源，如果找不到则返回null
     */
    private nl.siegmann.epublib.domain.Resource findResourceRecursively(nl.siegmann.epublib.domain.Book epubBook, String imageSrc) {
        // 提取文件名
        String fileName = imageSrc.substring(imageSrc.lastIndexOf('/') + 1);
        logger.info("尝试递归查找图片文件: {}", fileName);
        
        // 遍历所有资源，查找匹配的文件名
        for (nl.siegmann.epublib.domain.Resource resource : epubBook.getResources().getAll()) {
            if (resource.getHref() != null) {
                String resourceFileName = resource.getHref().substring(resource.getHref().lastIndexOf('/') + 1);
                if (resourceFileName.equals(fileName)) {
                    logger.info("找到匹配的图片资源: {}", resource.getHref());
                    return resource;
                }
            }
        }
        
        logger.warn("递归查找未找到图片: {}", fileName);
        return null;
    }
    
    /**
     * 上传图片到阿里云OSS（重载方法，不传递epubBook）
     * @param imageSrc 图片src，可能是base64编码或相对路径
     * @return OSS图片URL
     */
    private String uploadImageToOss(String imageSrc) throws IOException {
        return uploadImageToOss(imageSrc, null);
    }
    
    /**
     * 图片处理结果类
     */
    public static class ImageProcessResult {
        private final String html;
        private final String coverImageUrl;
        
        public ImageProcessResult(String html, String coverImageUrl) {
            this.html = html;
            this.coverImageUrl = coverImageUrl;
        }
        
        public String getHtml() {
            return html;
        }
        
        public String getCoverImageUrl() {
            return coverImageUrl;
        }
    }
}