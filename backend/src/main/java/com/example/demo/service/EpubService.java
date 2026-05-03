package com.example.demo.service;

import com.example.demo.entity.Book;
import com.example.demo.entity.Chapter;
import com.example.demo.repository.BookRepository;
import com.example.demo.repository.ChapterRepository;
import com.example.demo.util.EpubFileUtils;
import com.example.demo.util.EpubContentProcessor;
import com.example.demo.util.EpubChapterUtils;
import nl.siegmann.epublib.domain.Author;
import nl.siegmann.epublib.domain.Resource;
import nl.siegmann.epublib.domain.Spine;
import nl.siegmann.epublib.domain.TOCReference;
import nl.siegmann.epublib.epub.EpubReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.File;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class EpubService {
    
    private static final Logger logger = LoggerFactory.getLogger(EpubService.class);
    
    @Autowired
    private BookRepository bookRepository;
    
    @Autowired
    private ChapterRepository chapterRepository;
    
    @Autowired
    private BookService bookService;
    
    @Autowired
    private EpubContentProcessor contentProcessor;
    
    @Autowired
    private EpubChapterUtils epubChapterUtils;
    
    @Value("${epub.storage.path:books}")
    private String epubStoragePath;
    
    @PostConstruct
    public void init() {
        logger.info("开始初始化EPUB解析服务...");
        loadEpubFiles();
        logger.info("EPUB解析服务初始化完成");
    }
    
    private void loadEpubFiles() {
        File booksDir = new File(epubStoragePath);
        if (!booksDir.exists() || !booksDir.isDirectory()) {
            logger.warn("EPUB存储目录不存在: {}", epubStoragePath);
            return;
        }
        
        File[] epubFiles = booksDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".epub"));
        if (epubFiles == null || epubFiles.length == 0) {
            logger.info("未找到EPUB文件");
            return;
        }
        
        for (File epubFile : epubFiles) {
            try {
                // 使用工具类创建MultipartFile
                MultipartFile multipartFile = EpubFileUtils.createMultipartFileFromFile(epubFile);
                
                // 调用importEpub方法处理文件
                importEpub(multipartFile);
            } catch (Exception e) {
                logger.error("处理EPUB文件失败: {}", epubFile.getName(), e);
            }
        }
    }
    
    public Book importEpub(MultipartFile file) throws java.io.IOException {
        logger.info("开始导入EPUB文件: {}", file.getOriginalFilename());
        
        // 检查是否已存在同名书籍
        String fileName = file.getOriginalFilename();
        if (bookRepository.findByTitle(fileName).isPresent()) {
            logger.info("已存在同名书籍，跳过导入: {}", fileName);
            return null;
        }
        
        // 创建书籍实体
        Book bookEntity = new Book();
        bookEntity.setBookId(UUID.randomUUID().toString());
        bookEntity.setTitle(fileName);
        
        // 使用工具类获取EPUB元数据
        try {
            nl.siegmann.epublib.domain.Book epubBook = EpubFileUtils.readEpubFile(file);
            String author = EpubFileUtils.getAuthorName(epubBook);
            bookEntity.setAuthor(author);
            bookEntity.setTotalChapters(epubBook.getSpine().size());
        } catch (Exception e) {
            logger.warn("无法获取EPUB元数据，使用默认值: {}", e.getMessage());
            bookEntity.setAuthor("未知作者");
            bookEntity.setTotalChapters(0);
        }
        bookEntity.setCreatedAt(LocalDateTime.now());
        
        // 保存书籍
        bookEntity = bookRepository.save(bookEntity);
        logger.info("保存书籍: ID={}, 标题={}", bookEntity.getBookId(), bookEntity.getTitle());
        
        // 处理EPUB内容
        processEpub(file, bookEntity);
        
        // 重新排序章节，确保章节序号连续
        try {
            bookService.reorderBookChapters(bookEntity.getBookId());
            logger.info("章节重新排序完成: {}", bookEntity.getTitle());
        } catch (Exception e) {
            logger.warn("章节重新排序失败: {}", e.getMessage());
        }
        
        return bookEntity;
    }
    
    private void processEpub(MultipartFile epubFile, Book bookEntity) throws java.io.IOException {
        // 使用工具类读取EPUB文件
        nl.siegmann.epublib.domain.Book epubBook = EpubFileUtils.readEpubFile(epubFile);
        
        // 使用工具类处理CSS资源并获取CSS内容
        Map<String, String> cssContents = EpubFileUtils.processCssResources(epubBook);
        
        // 处理目录结构
        List<TOCReference> tocReferences = epubBook.getTableOfContents().getTocReferences();
        if (tocReferences != null && !tocReferences.isEmpty()) {
            // 使用工具类处理TOC引用
            epubChapterUtils.processTOCReferences(
                tocReferences, 
                bookEntity.getBookId(), 
                null, 
                0, 
                cssContents,
                chapterRepository,
                epubBook
            );
        } else {
            // 如果没有目录结构，则从Spine中提取
            processSpine(epubBook, bookEntity.getBookId(), cssContents);
        }
        
        logger.info("完成处理EPUB文件: {}", epubFile.getOriginalFilename());
    }
    
    private void processSpine(nl.siegmann.epublib.domain.Book epubBook, String bookId, Map<String, String> cssContents) {
        Spine spine = epubBook.getSpine();
        // 使用工具类获取下一章节序号
        int chapterOrder = epubChapterUtils.getNextChapterOrder(bookId, chapterRepository);
        
        for (int i = 0; i < spine.size(); i++) {
            Resource resource = spine.getResource(i);
            
            try {
                String content = new String(resource.getData());
                // 使用工具类提取标题和文本内容
                String chapterTitle = EpubContentProcessor.extractTitleFromHtml(content);
                String cleanText = EpubContentProcessor.extractTextFromHtml(content);
                // 使用工具类清理HTML内容
                String cleanHtml = EpubContentProcessor.cleanHtmlContent(content, cssContents);
                
                // 使用EpubContentProcessor处理图片并获取封面URL，传递epubBook对象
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
                
                logger.debug("Spine章节 {} 处理完成，文本长度: {}, HTML长度: {}", 
                            chapterTitle, cleanText.length(), processedHtml.length());
                
                // 使用工具类创建章节实体
                Chapter chapter = epubChapterUtils.createChapterFromSpine(
                    bookId, 
                    chapterOrder++, 
                    chapterTitle, 
                    cleanText, 
                    processedHtml, 
                    resource.getHref()
                );
                
                // 保存章节
                chapterRepository.save(chapter);
            } catch (Exception e) {
                logger.error("处理Spine章节失败: {}", resource.getHref(), e);
            }
        }
    }
}