// src/main/java/com/example/demo/controller/IdeaController.java
package com.example.demo.controller;

import com.example.demo.entity.MarkStyle;
import com.example.demo.entity.Visibility;
import com.example.demo.service.IdeaInteractionService;
import com.example.demo.service.IdeaService;
import com.example.demo.vo.*;
import com.example.demo.vo.PageResponse;
import com.example.demo.vo.SearchResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/book/idea")
public class IdeaController {

    @Autowired
    private IdeaService ideaService;

    @Autowired
    private IdeaInteractionService interactionService;
    /**
     * 4.1 新增批注 / 想法
     */
    @PostMapping("")
    public com.example.demo.vo.ApiResponse<IdeaCreateResponse> createIdea(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestBody IdeaCreateVO req) {
        try {
            IdeaCreateResponse resp = ideaService.createIdea(authorization, req);
            return com.example.demo.vo.ApiResponse.success(resp);
        } catch (Exception e) {
            return com.example.demo.vo.ApiResponse.error("400", "添加想法失败: " + e.getMessage());
        }
    }

    /**
     * 4.2 编辑批注 / 想法
     */
    @PutMapping("/{ideaId}")
    public com.example.demo.vo.ApiResponse<Map<String, String>> updateIdea(@PathVariable String ideaId,
                                                                           @RequestBody IdeaUpdateVO req) {
        try {
            Map<String, String> resp = ideaService.updateIdea(ideaId, req);
            return com.example.demo.vo.ApiResponse.success(resp);
        } catch (Exception e) {
            return com.example.demo.vo.ApiResponse.error("400", "更新想法失败: " + e.getMessage());
        }
    }

    /**
     * 4.3 获取章节内批注列表
     * 请求示例：/api/book/idea/list?bookId=b1&chapterId=c1
     */
    @GetMapping("/list")
    public com.example.demo.vo.ApiResponse<List<IdeaVO>> listByChapter(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam String bookId,
            @RequestParam String chapterId) {
        try {
            List<IdeaVO> list = ideaService.listByChapter(authorization, bookId, chapterId);
            return com.example.demo.vo.ApiResponse.success(list);
        } catch (Exception e) {
            return com.example.demo.vo.ApiResponse.error("400", "获取列表失败: " + e.getMessage());
        }
    }

    /**
     * 4.4 查看书中所有批注 / 想法（支持筛选与分页）
     */
    @GetMapping("/all")
    public com.example.demo.vo.ApiResponse<PageResponse<IdeaVO>> listByBook(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam String bookId,
            @RequestParam(required = false) String chapterId,
            @RequestParam(required = false) MarkStyle markStyle,
            @RequestParam(required = false) Visibility visibility,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        try {
            PageResponse<IdeaVO> resp = ideaService.listByBookWithFilters(authorization, bookId, chapterId, markStyle, visibility, pageNum, pageSize);
            return com.example.demo.vo.ApiResponse.success(resp);
        } catch (Exception e) {
            return com.example.demo.vo.ApiResponse.error("400", "获取书内笔记失败: " + e.getMessage());
        }
    }

    /**
     * 4.6 获取公开的批注 / 想法列表
     */
    @GetMapping("/public")
    public ApiResponse<List<IdeaVO>> listPublicByBook(
            @RequestParam String bookId,
            @RequestParam(required = false) String chapterId) {
        try {
            List<IdeaVO> list = ideaService.listPublicIdeas(bookId, chapterId);
            return ApiResponse.success(list);
        } catch (Exception e) {
            return ApiResponse.error("400", "获取失败: " + e.getMessage());
        }
    }

    /**
     * 4.5 删除接口（保持不变）
     */
    @PostMapping("/delete")
    public com.example.demo.vo.ApiResponse<Map<String, String>> deleteIdea(
            @RequestHeader (value = "Authorization") String authorization,
            @RequestBody IdeaDeleteVO req) {
        try {
            Map<String, String> resp = ideaService.deleteIdea(authorization, req.getIdeaId());
            return com.example.demo.vo.ApiResponse.success(resp);
        } catch (Exception e) {
            return com.example.demo.vo.ApiResponse.error("400", "删除想法失败: " + e.getMessage());
        }
    }

    /**
     * 4.7 点赞 / 取消点赞
     */
    @PostMapping("/{ideaId}/like")
    public com.example.demo.vo.ApiResponse<LikeResponseVO> toggleLike(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable String ideaId) {
        try {
            LikeResponseVO vo = interactionService.toggleLike(authorization, ideaId);
            return com.example.demo.vo.ApiResponse.success(vo);
        } catch (RuntimeException e) {
            String msg = e.getMessage();
            if ("未登录".equals(msg)) {
                return com.example.demo.vo.ApiResponse.error("401", msg);
            }
            if ("无权限".equals(msg)) {
                return com.example.demo.vo.ApiResponse.error("403", msg);
            }
            if ("想法不存在".equals(msg)) {
                return com.example.demo.vo.ApiResponse.error("404", msg);
            }
            return com.example.demo.vo.ApiResponse.error("400", "操作失败: " + e.getMessage());
        } catch (Exception e) {
            return com.example.demo.vo.ApiResponse.error("400", "操作失败: " + e.getMessage());
        }
    }

    /**
     * 4.8 获取点赞状态与数量
     */
    @GetMapping("/{ideaId}/like/status")
    public com.example.demo.vo.ApiResponse<LikeResponseVO> likeStatus(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable String ideaId) {
        try {
            LikeResponseVO vo = interactionService.getLikeStatus(authorization, ideaId);
            return com.example.demo.vo.ApiResponse.success(vo);
        } catch (RuntimeException e) {
            String msg = e.getMessage();
            if ("未登录".equals(msg)) {
                return com.example.demo.vo.ApiResponse.error("401", msg);
            }
            if ("无权限".equals(msg)) {
                return com.example.demo.vo.ApiResponse.error("403", msg);
            }
            if ("想法不存在".equals(msg)) {
                return com.example.demo.vo.ApiResponse.error("404", msg);
            }
            return com.example.demo.vo.ApiResponse.error("400", "获取失败: " + e.getMessage());
        } catch (Exception e) {
            return com.example.demo.vo.ApiResponse.error("400", "获取失败: " + e.getMessage());
        }
    }

    /**
     * 4.9 添加评论
     */
    @PostMapping("/{ideaId}/comment")
    public com.example.demo.vo.ApiResponse<Map<String, String>> createComment(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable String ideaId,
            @RequestBody CommentCreateVO req) {
        try {
            Map<String, String> resp = interactionService.createComment(authorization, ideaId, req);
            return com.example.demo.vo.ApiResponse.success(resp);
        } catch (RuntimeException e) {
            String msg = e.getMessage();
            if ("未登录".equals(msg)) {
                return com.example.demo.vo.ApiResponse.error("401", msg);
            }
            if ("无权限".equals(msg)) {
                return com.example.demo.vo.ApiResponse.error("403", msg);
            }
            if ("想法不存在".equals(msg)) {
                return com.example.demo.vo.ApiResponse.error("404", msg);
            }
            return com.example.demo.vo.ApiResponse.error("400", "评论失败: " + e.getMessage());
        } catch (Exception e) {
            return com.example.demo.vo.ApiResponse.error("400", "评论失败: " + e.getMessage());
        }
    }

    /**
     * 4.10 获取评论列表
     */
    @GetMapping("/{ideaId}/comment/list")
    public com.example.demo.vo.ApiResponse<com.example.demo.vo.PageResponse<CommentVO>> listComments(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable String ideaId) {
        try {
            com.example.demo.vo.PageResponse<CommentVO> resp = interactionService.listComments(authorization, ideaId);
            return com.example.demo.vo.ApiResponse.success(resp);
        } catch (RuntimeException e) {
            String msg = e.getMessage();
            if ("未登录".equals(msg)) {
                return com.example.demo.vo.ApiResponse.error("401", msg);
            }
            if ("无权限".equals(msg)) {
                return com.example.demo.vo.ApiResponse.error("403", msg);
            }
            if ("想法不存在".equals(msg)) {
                return com.example.demo.vo.ApiResponse.error("404", msg);
            }
            return com.example.demo.vo.ApiResponse.error("400", "获取失败: " + e.getMessage());
        } catch (Exception e) {
            return com.example.demo.vo.ApiResponse.error("400", "获取失败: " + e.getMessage());
        }
    }

    /**
     * 4.11 删除评论
     */
    @PostMapping("/comment/delete")
    public com.example.demo.vo.ApiResponse<Map<String, String>> deleteComment(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam String commentId) {
        try {
            Map<String, String> resp = interactionService.deleteComment(authorization, commentId);
            return com.example.demo.vo.ApiResponse.success(resp);
        } catch (RuntimeException e) {
            String msg = e.getMessage();
            if ("未登录".equals(msg)) {
                return com.example.demo.vo.ApiResponse.error("401", msg);
            }
            if ("无权限".equals(msg)) {
                return com.example.demo.vo.ApiResponse.error("403", msg);
            }
            if ("评论不存在".equals(msg)) {
                return com.example.demo.vo.ApiResponse.error("404", msg);
            }
            return com.example.demo.vo.ApiResponse.error("400", "删除失败: " + e.getMessage());
        } catch (Exception e) {
            return com.example.demo.vo.ApiResponse.error("400", "删除失败: " + e.getMessage());
        }
    }
}
