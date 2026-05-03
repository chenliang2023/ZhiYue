package com.example.demo.util;

import com.example.demo.entity.Book;
import com.example.demo.entity.Chapter;
import com.example.demo.repository.ChapterRepository;
import com.example.demo.repository.BookRepository;
import nl.siegmann.epublib.domain.Resource;
import nl.siegmann.epublib.domain.Spine;
import nl.siegmann.epublib.domain.TOCReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * EPUB章节处理工具类，负责章节相关的工具方法
 */
@Component
public class EpubChapterUtils {
    
    private static final Logger logger = LoggerFactory.getLogger(EpubChapterUtils.class);
    
    @Autowired
    private ChapterRepository chapterRepository;
    
    @Autowired
    private BookRepository bookRepository;
    
    @Autowired
    private EpubContentProcessor contentProcessor;
    
    /**
     * 获取下一章节的序号
     */
    public static int getNextChapterOrder(String bookId, ChapterRepository chapterRepository) {
        // 获取当前书籍中最大的章节序号
        Integer maxOrder = chapterRepository.findByBookIdOrderByChapterOrder(bookId)
                .stream()
                .mapToInt(Chapter::getChapterOrder)
                .max()
                .orElse(0);
        
        // 返回最大序号+1，确保每本书的章节序号从1开始连续递增
        return maxOrder + 1;
    }
    
    /**
     * 从Spine资源创建章节实体
     */
    public Chapter createChapterFromSpine(String bookId, int chapterOrder, String chapterTitle, 
                                               String cleanText, String cleanHtml, String sourceFile) {
        Chapter chapter = new Chapter();
        chapter.setChapterId(UUID.randomUUID().toString());
        chapter.setBookId(bookId);
        chapter.setChapterTitle(chapterTitle);
        chapter.setChapterOrder(chapterOrder);
        chapter.setLevel(1);
        chapter.setParentId(null);
        chapter.setContentText(cleanText);
        chapter.setContentHtml(cleanHtml);
        chapter.setWordCount(cleanText.length());
        chapter.setSourceFile(sourceFile);
        chapter.setIsLeaf(true);
        
        return chapter;
    }
    
    /**
     * 从TOC引用创建章节实体
     */
    public Chapter createChapterFromTOCReference(TOCReference tocReference, String bookId, String parentId, int level, int chapterOrder, Map<String, String> cssContents, nl.siegmann.epublib.domain.Book epubBook) {
        String chapterId = UUID.randomUUID().toString();
        String chapterTitle = tocReference.getTitle();
        
        // 创建章节实体
        Chapter chapter = new Chapter();
        chapter.setChapterId(chapterId);
        chapter.setBookId(bookId);
        chapter.setChapterTitle(chapterTitle);
        chapter.setChapterOrder(chapterOrder);
        chapter.setLevel(level);
        chapter.setParentId(parentId);
        
        // 尝试获取章节内容
        Resource resource = tocReference.getResource();
        if (resource != null) {
            try {
                String content = new String(resource.getData());
                String cleanText = EpubContentProcessor.extractTextFromHtml(content);
                
                // 如果TOC标题在内容文本的开头，则移除它以避免重复
                if (cleanText.startsWith(chapterTitle)) {
                    cleanText = cleanText.substring(chapterTitle.length()).trim();
                }
                
                String cleanHtml = EpubContentProcessor.cleanHtmlContent(content, cssContents);
                
                // 使用EpubContentProcessor处理图片，传递epubBook对象
                EpubContentProcessor.ImageProcessResult imageResult = contentProcessor.processImagesInHtml(cleanHtml, epubBook);
                String processedHtml = imageResult.getHtml();
                String coverImageUrl = imageResult.getCoverImageUrl();
                
                // 如果找到封面图片，更新书籍的封面URL
                if (coverImageUrl != null && !coverImageUrl.isEmpty()) {
                    Book book = bookRepository.findById(bookId).orElse(null);
                    if (book != null && (book.getCoverUrl() == null || book.getCoverUrl().isEmpty())) {
                        book.setCoverUrl(coverImageUrl);
                        bookRepository.save(book);
                        logger.info("更新书籍封面URL: {}", coverImageUrl);
                    }
                }
                
                logger.debug("章节 {} 处理完成，文本长度: {}, HTML长度: {}", 
                            chapterTitle, cleanText.length(), processedHtml.length());
                
                chapter.setContentText(cleanText);
                chapter.setContentHtml(processedHtml);
                chapter.setWordCount(cleanText.length());
                chapter.setSourceFile(resource.getHref());
                chapter.setIsLeaf(true);
            } catch (Exception e) {
                logger.error("提取章节内容失败: {}", chapterTitle, e);
                chapter.setIsLeaf(false);
            }
        } else {
            // 没有资源，可能是目录容器
            logger.debug("章节 {} 没有关联的资源，可能是目录容器", chapterTitle);
            chapter.setIsLeaf(false);
        }
        
        return chapter;
    }
    
    /**
     * 递归处理TOC引用
     */
    public int processTOCReferencesRecursive(
            List<TOCReference> tocReferences, 
            String bookId, 
            String parentId, 
            int level, 
            Map<String, String> cssContents, 
            int chapterOrder,
            ChapterRepository chapterRepository,
            nl.siegmann.epublib.domain.Book epubBook) {
        
        for (TOCReference tocReference : tocReferences) {
            // 创建章节实体
            Chapter chapter = createChapterFromTOCReference(tocReference, bookId, parentId, level, chapterOrder, cssContents, epubBook);
            
            // 保存章节
            chapterRepository.save(chapter);
            
            // 递增章节序号
            chapterOrder++;
            
            // 递归处理子章节
            List<TOCReference> children = tocReference.getChildren();
            if (children != null && !children.isEmpty()) {
                chapterOrder = processTOCReferencesRecursive(children, bookId, chapter.getChapterId(), level + 1, cssContents, chapterOrder, chapterRepository, epubBook);
            }
        }
        
        return chapterOrder;
    }
    
    /**
     * 处理TOC引用
     */
    public void processTOCReferences(
            List<TOCReference> tocReferences, 
            String bookId, 
            String parentId, 
            int level, 
            Map<String, String> cssContents,
            ChapterRepository chapterRepository,
            nl.siegmann.epublib.domain.Book epubBook) {
        // 只在第一次调用时获取起始顺序
        int chapterOrder = getNextChapterOrder(bookId, chapterRepository);
        processTOCReferencesRecursive(tocReferences, bookId, parentId, level, cssContents, chapterOrder, chapterRepository, epubBook);
    }
}