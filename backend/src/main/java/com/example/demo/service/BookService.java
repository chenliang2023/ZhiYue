package com.example.demo.service;

import com.example.demo.entity.Book;
import com.example.demo.entity.Chapter;
import com.example.demo.entity.ReadingProgress;
import com.example.demo.repository.*;
import com.example.demo.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class BookService {
    
    @Autowired
    private BookRepository bookRepository;
    
    @Autowired
    private ChapterRepository chapterRepository;

    @Autowired
    private BookmarkRepository bookmarkRepository;

    @Autowired
    private IdeaRepository ideaRepository;

    @Autowired
    private ReadingProgressRepository readingProgressRepository;

    @Autowired
    private TokenService tokenService;
    
    /**
     * 获取所有书籍列表
     */
    public List<BookVO> getAllBooks() {
        List<Book> books = bookRepository.findAll();
        return books.stream()
                .map(BookVO::new)
                .collect(Collectors.toList());
    }
    
    /**
     * 根据书名搜索书籍
     */
    public List<BookSearchVO> searchBooksByTitle(String keyword) {
        List<Book> books = bookRepository.findByTitleContaining(keyword);
        return books.stream()
                .map(book -> new BookSearchVO(
                    book.getBookId(), 
                    book.getTitle(),
                    book.getAuthor(),         // 添加作者
                    book.getTotalChapters(),  // 添加总章节数
                    book.getCoverUrl()        // 添加封面URL
                ))
                .collect(Collectors.toList());
    }
    
    /**
     * 获取书籍目录
     */
    public List<ChapterVO> getBookCatalog(String bookId) {
        // 检查书籍是否存在
        Optional<Book> book = bookRepository.findById(bookId);
        if (!book.isPresent()) {
            throw new RuntimeException("书籍不存在");
        }
        
        // 获取所有章节
        List<Chapter> chapters = chapterRepository.findByBookIdOrderByChapterOrder(bookId);
        
        // 转换为VO
        return chapters.stream()
                .map(this::convertToChapterVO)
                .collect(Collectors.toList());
    }
    
    /**
     * 获取章节内容
     */
    public ChapterContentVO getChapterContent(String chapterId) {
        // 获取章节
        Optional<Chapter> chapter = chapterRepository.findById(chapterId);
        if (!chapter.isPresent()) {
            throw new RuntimeException("章节不存在");
        }
        
        Chapter ch = chapter.get();
        
        // 检查是否为叶节点
        if (!ch.getIsLeaf()) {
            throw new RuntimeException("该章节无独立内容，无法加载");
        }
        
        // 转换为VO
        return convertToChapterContentVO(ch);
    }
    
    /**
     * 获取上一章
     */
    public String getPreviousChapterId(String bookId, Integer currentOrder) {
        Optional<Chapter> previousChapter = chapterRepository.findPreviousChapter(bookId, currentOrder);
        return previousChapter.map(Chapter::getChapterId).orElse(null);
    }
    
    /**
     * 获取下一章
     */
    public String getNextChapterId(String bookId, Integer currentOrder) {
        Optional<Chapter> nextChapter = chapterRepository.findNextChapter(bookId, currentOrder);
        return nextChapter.map(Chapter::getChapterId).orElse(null);
    }
    
    /**
     * 重新排序书籍的章节，确保章节序号连续
     */
    public void reorderBookChapters(String bookId) {
        // 检查书籍是否存在
        Optional<Book> book = bookRepository.findById(bookId);
        if (!book.isPresent()) {
            throw new RuntimeException("书籍不存在");
        }
        
        // 获取所有章节，按当前chapterOrder排序
        List<Chapter> chapters = chapterRepository.findByBookIdOrderByChapterOrder(bookId);
        
        // 重新设置章节序号，确保从1开始连续递增
        for (int i = 0; i < chapters.size(); i++) {
            Chapter chapter = chapters.get(i);
            chapter.setChapterOrder(i + 1);
            chapterRepository.save(chapter);
        }
    }
    
    /**
     * 在书籍中搜索关键字
     */
    public PageResponse<SearchResultVO> searchInBook(String bookId, String keyword, int pageNum, int pageSize) {
        // 检查书籍是否存在
        Optional<Book> book = bookRepository.findById(bookId);
        if (!book.isPresent()) {
            throw new RuntimeException("书籍不存在");
        }
        
        // 搜索包含关键字的章节（已按章节顺序排序）
        List<Chapter> chapters = chapterRepository.searchChaptersByKeyword(bookId, keyword);
        
        // 转换为搜索结果
        List<SearchResultVO> allResults = new ArrayList<>();
        for (Chapter chapter : chapters) {
            List<SearchResultVO> chapterResults = extractSearchResults(chapter, keyword);
            allResults.addAll(chapterResults);
        }
        
        // 计算总数
        long total = allResults.size();
        
        // 分页
        int startIndex = (pageNum - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, allResults.size());
        
        List<SearchResultVO> pageResults;
        if (startIndex >= allResults.size()) {
            pageResults = new ArrayList<>();
        } else {
            pageResults = allResults.subList(startIndex, endIndex);
        }
        
        // 返回分页结果
        return new PageResponse<>(total, pageResults);
    }
    
    /**
     * 从章节内容中提取搜索结果
     */
    private List<SearchResultVO> extractSearchResults(Chapter chapter, String keyword) {
        List<SearchResultVO> results = new ArrayList<>();
        
        // 检查章节标题是否包含关键字
        String title = chapter.getChapterTitle();
        if (title.toLowerCase().contains(keyword.toLowerCase())) {
            SearchResultVO result = new SearchResultVO();
            result.setChapterId(chapter.getChapterId());
            result.setChapterTitle(title);
            result.setSnippet(title);
            result.setStartPos(title.toLowerCase().indexOf(keyword.toLowerCase()));
            // 修改为闭区间：结束位置为起始位置 + 关键字长度 - 1
            result.setEndPos(result.getStartPos() + keyword.length() - 1);
            results.add(result);
        }
        
        // 检查章节内容是否包含关键字
        String content = chapter.getContentText();
        if (content != null && !content.isEmpty()) {
            String lowerContent = content.toLowerCase();
            String lowerKeyword = keyword.toLowerCase();
            
            int index = 0;
            while ((index = lowerContent.indexOf(lowerKeyword, index)) != -1) {
                // 提取关键字周围的文本作为片段
                int snippetStart = Math.max(0, index - 50);
                int snippetEnd = Math.min(content.length(), index + keyword.length() + 50);
                String snippet = content.substring(snippetStart, snippetEnd);
                
                // 如果片段不是从开头开始，添加省略号
                if (snippetStart > 0) {
                    snippet = "..." + snippet;
                }
                
                // 如果片段不是到结尾结束，添加省略号
                if (snippetEnd < content.length()) {
                    snippet = snippet + "...";
                }
                
                SearchResultVO result = new SearchResultVO();
                result.setChapterId(chapter.getChapterId());
                result.setChapterTitle(title);
                result.setSnippet(snippet);
                result.setStartPos(index);
                // 修改为闭区间：结束位置为起始位置 + 关键字长度 - 1
                result.setEndPos(index + keyword.length() - 1);
                
                results.add(result);
                
                // 移动索引以避免重复匹配
                index += keyword.length();
            }
        }
        
        return results;
    }
    /**
     * 6.1 获取书籍阅读概览（按当前用户）
     */
    public ReadingOverviewVO getReadingOverview(String bookId, String authorization) {
        String userId = tokenService.getUserIdFromAuthorization(authorization)
                .orElseThrow(() -> new RuntimeException("未登录"));

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("书籍不存在"));

        List<Chapter> chapters = chapterRepository.findByBookIdOrderByChapterOrder(bookId);
        List<ChapterVO> catalog = chapters.stream()
                .map(this::convertToChapterVO)
                .collect(Collectors.toList());

        long bookmarkCount = bookmarkRepository.countByBookIdAndUserId(bookId, userId);
        long ideaCount = ideaRepository.countByBookIdAndUserId(bookId, userId);

        Optional<ReadingProgress> rpOpt = readingProgressRepository.findByBookIdAndUserId(bookId, userId);

        ReadingOverviewVO vo = new ReadingOverviewVO();
        vo.setBookId(book.getBookId());
        vo.setTitle(book.getTitle());
        vo.setAuthor(book.getAuthor());
        vo.setCoverUrl(book.getCoverUrl());
        vo.setTotalChapters(book.getTotalChapters());

        if (rpOpt.isPresent()) {
            ReadingProgress rp = rpOpt.get();
            vo.setReadingProgressPercent(rp.getReadingProgressPercent());
            vo.setLastChapterId(rp.getLastChapterId());
            vo.setLastFirstWordPos(rp.getLastFirstWordPos());
        } else {
            vo.setReadingProgressPercent(0.0);
            vo.setLastChapterId(null);
            vo.setLastFirstWordPos(null);
        }

        vo.setBookmarkCount(bookmarkCount);
        vo.setIdeaCount(ideaCount);
        vo.setCatalog(catalog);
        return vo;
    }

    /**
     * 6.2 保存阅读进度（按当前用户）
     */
    public void saveReadingProgress(String bookId, ReadingProgressSaveVO req, String authorization) {
        String userId = tokenService.getUserIdFromAuthorization(authorization)
                .orElseThrow(() -> new RuntimeException("未登录"));

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("书籍不存在"));

        ReadingProgress rp = readingProgressRepository.findByBookIdAndUserId(bookId, userId)
                .orElseGet(() -> {
                    ReadingProgress created = new ReadingProgress();
                    created.setBookId(book.getBookId());
                    created.setUserId(userId);
                    return created;
                });

        if (req.getReadingProgressPercent() != null) {
            double p = req.getReadingProgressPercent();
            if (p < 0) p = 0;
            if (p > 1) p = 1;
            rp.setReadingProgressPercent(p);
        }
        if (req.getLastChapterId() != null) {
            rp.setLastChapterId(req.getLastChapterId());
        }
        if (req.getLastFirstWordPos() != null) {
            rp.setLastFirstWordPos(req.getLastFirstWordPos());
        }

        readingProgressRepository.save(rp);
    }


    
    /**
     * 转换Chapter为ChapterVO
     */
    private ChapterVO convertToChapterVO(Chapter chapter) {
        ChapterVO vo = new ChapterVO();
        vo.setChapterId(chapter.getChapterId());
        vo.setChapterTitle(chapter.getChapterTitle());
        vo.setChapterOrder(chapter.getChapterOrder());
        vo.setLevel(chapter.getLevel());
        vo.setParentId(chapter.getParentId());
        vo.setIsLeaf(chapter.getIsLeaf());
        vo.setSourceFile(chapter.getSourceFile());
        vo.setWordCount(chapter.getWordCount());
        return vo;
    }
    
    /**
     * 转换Chapter为ChapterContentVO
     */
    private ChapterContentVO convertToChapterContentVO(Chapter chapter) {
        ChapterContentVO vo = new ChapterContentVO();
        vo.setChapterId(chapter.getChapterId());
        vo.setChapterTitle(chapter.getChapterTitle());
        vo.setContentText(chapter.getContentText());
        vo.setContentHtml(chapter.getContentHtml());
        vo.setWordCount(chapter.getWordCount());
        vo.setChapterOrder(chapter.getChapterOrder());
        return vo;
    }
}