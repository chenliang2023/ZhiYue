// src/main/java/com/example/demo/controller/BookmarkController.java
package com.example.demo.controller;

import com.example.demo.service.BookmarkService;
import com.example.demo.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/book/bookmark")
public class BookmarkController {

    @Autowired
    private BookmarkService bookmarkService;

    /**
     * 5.1 添加书签
     * POST `/api/book/bookmark/add`
     */
    @PostMapping("/add")
    public ApiResponse<BookmarkAddResponse> addBookmark(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestBody BookmarkAddVO req) {
        try {
            BookmarkAddResponse resp = bookmarkService.addBookmark(authorization, req);
            return ApiResponse.success(resp);
        } catch (Exception e) {
            return ApiResponse.error("400", "书签添加失败: " + e.getMessage());
        }
    }

    /**
     * 5.2 获取书籍书签列表（当前用户）
     * GET `/api/book/bookmark/list/{bookId}`
     */
    @GetMapping("/list/{bookId}")
    public ApiResponse<List<BookmarkVO>> listByBook(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable String bookId) {
        try {
            List<BookmarkVO> list = bookmarkService.listByBook(authorization, bookId);
            return ApiResponse.success(list);
        } catch (Exception e) {
            return ApiResponse.error("400", "获取书签列表失败: " + e.getMessage());
        }
    }

    /**
     * 5.3 删除书签
     * POST `/api/book/bookmark/delete`
     */
    @PostMapping("/delete")
    public ApiResponse<Map<String, String>> deleteBookmark(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestBody BookmarkDeleteVO req) {
        try {
            Map<String, String> resp = bookmarkService.deleteBookmark(authorization, req.getBookmarkId());
            return ApiResponse.success(resp);
        } catch (Exception e) {
            return ApiResponse.error("400", "删除书签失败: " + e.getMessage());
        }
    }
}
