package com.example.demo.controller;

import com.example.demo.service.BookService;
import com.example.demo.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/book")
public class BookController {
    
    @Autowired
    private BookService bookService;
    
    /**
     * 获取所有书籍列表
     */
    @GetMapping("/list")
    public ApiResponse<List<BookVO>> getAllBooks() {
        try {
            List<BookVO> books = bookService.getAllBooks();
            return ApiResponse.success(books);
        } catch (Exception e) {
            return ApiResponse.error("400", "获取书籍列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据书名搜索书籍
     */
    @GetMapping("/search/by-title")
    public ApiResponse<List<BookSearchVO>> searchBooksByTitle(@RequestParam String keyword) {
        try {
            List<BookSearchVO> results = bookService.searchBooksByTitle(keyword);
            return ApiResponse.success(results);
        } catch (Exception e) {
            return ApiResponse.error("400", "搜索失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取书籍目录
     */
    @GetMapping("/catalog/{bookId}")
    public ApiResponse<List<ChapterVO>> getBookCatalog(@PathVariable String bookId) {
        try {
            List<ChapterVO> catalog = bookService.getBookCatalog(bookId);
            return ApiResponse.success(catalog);
        } catch (Exception e) {
            return ApiResponse.error("400", e.getMessage());
        }
    }
    
    /**
     * 获取章节内容
     */
    @GetMapping("/chapter/content")
    public ApiResponse<ChapterContentVO> getChapterContent(@RequestParam String chapterId) {
        try {
            ChapterContentVO content = bookService.getChapterContent(chapterId);
            return ApiResponse.success(content);
        } catch (Exception e) {
            return ApiResponse.error("400", e.getMessage());
        }
    }
    
    /**
     * 重新排序书籍的章节
     */
    @PostMapping("/reorder/{bookId}")
    public ApiResponse<String> reorderBookChapters(@PathVariable String bookId) {
        try {
            bookService.reorderBookChapters(bookId);
            return ApiResponse.success("章节重新排序成功");
        } catch (Exception e) {
            return ApiResponse.error("400", "章节重新排序失败: " + e.getMessage());
        }
    }
    
    /**
     * 在书籍中搜索关键字
     */
    @GetMapping("/search/by-content")
    public ApiResponse<PageResponse<SearchResultVO>> searchInBook(
            @RequestParam String bookId,
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        try {
            // 限制最大页面大小
            if (pageSize > 50) {
                pageSize = 50;
            }
            
            PageResponse<SearchResultVO> results = bookService.searchInBook(bookId, keyword, pageNum, pageSize);
            return ApiResponse.success(results);
        } catch (Exception e) {
            return ApiResponse.error("400", "搜索失败: " + e.getMessage());
        }
    }

    /**
     * 6.1 获取书籍阅读概览
     * GET `/api/book/overview/{bookId}`
     */
    @GetMapping("/overview/{bookId}")
    public ApiResponse<ReadingOverviewVO> getReadingOverview(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable String bookId) {
        try {
            ReadingOverviewVO vo = bookService.getReadingOverview(bookId, authorization);
            return ApiResponse.success(vo);
        } catch (RuntimeException e) {
            String msg = e.getMessage();
            if ("未登录".equals(msg)) {
                return ApiResponse.error("401", msg);
            }
            return ApiResponse.error("400", "获取阅读概览失败: " + e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error("400", "获取阅读概览失败: " + e.getMessage());
        }
    }

    /**
     * 6.2 保存阅读进度
     * POST `/api/book/reading-progress/{bookId}`
     */
    @PostMapping("/reading-progress/{bookId}")
    public ApiResponse<java.util.Map<String, String>> saveReadingProgress(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable String bookId,
            @RequestBody ReadingProgressSaveVO req) {
        try {
            bookService.saveReadingProgress(bookId, req, authorization);
            java.util.Map<String, String> data = new java.util.HashMap<>();
            data.put("msg", "保存成功");
            return ApiResponse.success(data);
        } catch (RuntimeException e) {
            String msg = e.getMessage();
            if ("未登录".equals(msg)) {
                return ApiResponse.error("401", msg);
            }
            return ApiResponse.error("400", "保存阅读进度失败: " + e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error("400", "保存阅读进度失败: " + e.getMessage());
        }
    }
}