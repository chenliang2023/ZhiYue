package com.example.demo.service;

import com.example.demo.entity.Book;
import com.example.demo.entity.Chapter;
import com.example.demo.entity.Idea;
import com.example.demo.entity.MarkStyle;
import com.example.demo.entity.Visibility;
import com.example.demo.entity.User;
import com.example.demo.repository.BookRepository;
import com.example.demo.repository.ChapterRepository;
import com.example.demo.repository.IdeaRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class IdeaService {

    @Autowired
    private IdeaRepository ideaRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private ChapterRepository chapterRepository;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private UserRepository userRepository;

    private static final String DEFAULT_COLOR = "#FFFF00";

    @Transactional
    public IdeaCreateResponse createIdea(String authorization, IdeaCreateVO req) {
        String userId = tokenService.getUserIdFromAuthorization(authorization)
                .orElseThrow(() -> new RuntimeException("未登录"));

        // basic validation
        if (req.getBookId() == null || req.getChapterId() == null ||
                req.getSelectedText() == null || req.getStartPos() == null || req.getEndPos() == null ||
                req.getVisibility() == null) {
            throw new RuntimeException("参数缺失");
        }

        if (!bookRepository.existsById(req.getBookId())) {
            throw new RuntimeException("书籍不存在");
        }
        if (!chapterRepository.existsById(req.getChapterId())) {
            throw new RuntimeException("章节不存在");
        }

        Idea idea = new Idea();
        idea.setIdeaId(UUID.randomUUID().toString());
        idea.setUserId(userId);
        idea.setBookId(req.getBookId());
        idea.setChapterId(req.getChapterId());
        idea.setSelectedText(req.getSelectedText());
        idea.setIdea(req.getIdea() == null ? "" : req.getIdea());
        idea.setStartPos(req.getStartPos());
        idea.setEndPos(req.getEndPos());
        idea.setMarkStyle(req.getMarkStyle() == null ? MarkStyle.UNDERLINE : req.getMarkStyle());
        idea.setVisibility(req.getVisibility());
        // 处理 color（若未传则使用默认）
        idea.setColor(req.getColor() == null ? DEFAULT_COLOR : req.getColor());

        ideaRepository.save(idea);

        return new IdeaCreateResponse(idea.getIdeaId(), "想法添加成功");
    }

    @Transactional
    public Map<String, String> updateIdea(String ideaId, IdeaUpdateVO req) {
        Idea idea = ideaRepository.findById(ideaId).orElseThrow(() -> new RuntimeException("想法不存在"));
        if (req.getIdea() != null) {
            idea.setIdea(req.getIdea());
        }
        if (req.getVisibility() != null) {
            idea.setVisibility(req.getVisibility());
        }
        if (req.getMarkStyle() != null) {
            idea.setMarkStyle(req.getMarkStyle());
        }
        // 支持更新 color
        if (req.getColor() != null) {
            idea.setColor(req.getColor());
        }
        ideaRepository.save(idea);
        Map<String, String> resp = new HashMap<>();
        resp.put("msg", "想法更新成功");
        return resp;
    }

    public List<IdeaVO> listByChapter(String authorization, String bookId, String chapterId) {
        String userId = tokenService.getUserIdFromAuthorization(authorization)
                .orElseThrow(() -> new RuntimeException("未登录"));

        if (!bookRepository.existsById(bookId)) {
            throw new RuntimeException("书籍不存在");
        }
        if (!chapterRepository.existsById(chapterId)) {
            throw new RuntimeException("章节不存在");
        }
        List<Idea> ideas = ideaRepository.findByBookIdAndChapterIdAndUserIdOrderByStartPos(bookId, chapterId, userId);

        // 作者即当前用户，按需查询一次
        Optional<User> userOpt = userRepository.findById(userId);
        Map<String, User> userMap = new HashMap<>();
        userOpt.ifPresent(u -> userMap.put(userId, u));

        return ideas.stream().map(i -> toVO(i, userMap)).collect(Collectors.toList());
    }

    public com.example.demo.vo.PageResponse<IdeaVO> listByBookWithFilters(String authorization,
                                                                          String bookId,
                                                                          String chapterId,
                                                                          MarkStyle markStyle,
                                                                          Visibility visibility,
                                                                          int pageNum,
                                                                          int pageSize) {
        String userId = tokenService.getUserIdFromAuthorization(authorization)
                .orElseThrow(() -> new RuntimeException("未登录"));

        if (!bookRepository.existsById(bookId)) {
            throw new RuntimeException("书籍不存在");
        }
        List<Idea> all = ideaRepository.findByBookIdAndUserId(bookId, userId);

        List<Idea> filtered = all.stream()
                .filter(i -> chapterId == null || chapterId.isEmpty() || chapterId.equals(i.getChapterId()))
                .filter(i -> markStyle == null || i.getMarkStyle() == markStyle)
                .filter(i -> visibility == null || i.getVisibility() == visibility)
                .sorted(Comparator.comparing(Idea::getCreateTime))
                .collect(Collectors.toList());

        long total = filtered.size();
        int start = Math.max(0, (pageNum - 1) * pageSize);
        int end = Math.min(start + pageSize, filtered.size());
        List<Idea> pageIdeas = (start >= end) ? Collections.emptyList() : filtered.subList(start, end);

        // 作者均为当前用户，单次查询用户信息
        Optional<User> userOpt = userRepository.findById(userId);
        Map<String, User> userMap = new HashMap<>();
        userOpt.ifPresent(u -> userMap.put(userId, u));

        List<IdeaVO> pageList = pageIdeas.stream().map(i -> toVO(i, userMap)).collect(Collectors.toList());

        return new com.example.demo.vo.PageResponse<>(total, pageList);
    }

    /**
     * 返回指定书（可选章节）下的所有 PUBLIC 想法，按创建时间倒序。
     * 不需要 Authorization（只返回公共想法）。
     */
    public List<IdeaVO> listPublicIdeas(String bookId, String chapterId) {
        if (bookId == null || bookId.trim().isEmpty()) {
            throw new RuntimeException("参数缺失");
        }
        if (!bookRepository.existsById(bookId)) {
            throw new RuntimeException("书籍不存在");
        }

        // 需要 repository 提供按 bookId 查询的方法，例如 findByBookIdOrderByCreateTimeDesc
        List<Idea> list = ideaRepository.findByBookIdOrderByCreateTimeDesc(bookId);

        List<Idea> publicList = list.stream()
                .filter(i -> i.getVisibility() == Visibility.PUBLIC)
                .filter(i -> chapterId == null || chapterId.isEmpty() || chapterId.equals(i.getChapterId()))
                .collect(Collectors.toList());

        // 批量获取作者信息，避免 N+1
        Set<String> userIds = publicList.stream().map(Idea::getUserId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<String, User> userMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            Iterable<User> users = userRepository.findAllById(userIds);
            users.forEach(u -> userMap.put(u.getUserId(), u));
        }

        return publicList.stream().map(i -> toVO(i, userMap)).collect(Collectors.toList());
    }

    @Transactional
    public Map<String, String> deleteIdea(String authorization, String ideaId) {
        String userId = tokenService.getUserIdFromAuthorization(authorization)
                .orElseThrow(() -> new RuntimeException("未登录"));

        Idea idea = ideaRepository.findById(ideaId)
                .orElseThrow(() -> new RuntimeException("想法不存在"));

        // 仅允许想法拥有者删除
        if (!Objects.equals(idea.getUserId(), userId)) {
            throw new RuntimeException("不是该想法的发布者，无法删除");
        }

        ideaRepository.delete(idea);

        Map<String, String> resp = new HashMap<>();
        resp.put("msg", "想法删除成功");
        return resp;
    }



    private IdeaVO toVO(Idea idea, Map<String, User> userMap) {
        IdeaVO vo = new IdeaVO();
        vo.setIdeaId(idea.getIdeaId());
        vo.setUserId(idea.getUserId());
        User u = userMap.get(idea.getUserId());
        if (u != null) {
            vo.setUserName(u.getUsername());
            vo.setAvatarUrl(u.getAvatarUrl());
        } else {
            vo.setUserName(null);
            vo.setAvatarUrl(null);
        }
        vo.setBookId(idea.getBookId());
        vo.setChapterId(idea.getChapterId());
        vo.setSelectedText(idea.getSelectedText());
        vo.setIdea(idea.getIdea());
        vo.setStartPos(idea.getStartPos());
        vo.setEndPos(idea.getEndPos());
        vo.setMarkStyle(idea.getMarkStyle());
        vo.setVisibility(idea.getVisibility());
        vo.setCreateTime(idea.getCreateTime());
        vo.setUpdateTime(idea.getUpdateTime());
        vo.setColor(idea.getColor() == null ? DEFAULT_COLOR : idea.getColor());
        return vo;
    }
}