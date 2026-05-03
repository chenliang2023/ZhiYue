package com.example.demo.service;

import com.example.demo.entity.Idea;
import com.example.demo.entity.IdeaComment;
import com.example.demo.entity.IdeaLike;
import com.example.demo.entity.Visibility;
import com.example.demo.repository.IdeaCommentRepository;
import com.example.demo.repository.IdeaLikeRepository;
import com.example.demo.repository.IdeaRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class IdeaInteractionService {

    @Autowired
    private IdeaLikeRepository ideaLikeRepository;

    @Autowired
    private IdeaCommentRepository ideaCommentRepository;

    @Autowired
    private IdeaRepository ideaRepository;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public LikeResponseVO toggleLike(String authorization, String ideaId) {
        String userId = tokenService.getUserIdFromAuthorization(authorization)
                .orElseThrow(() -> new RuntimeException("未登录"));

        Idea idea = ideaRepository.findById(ideaId).orElseThrow(() -> new RuntimeException("想法不存在"));

        // 权限：如果 idea 是 PRIVATE 且不是本人，则禁止
        if (idea.getVisibility() == Visibility.PRIVATE && !idea.getUserId().equals(userId)) {
            throw new RuntimeException("无权限");
        }

        Optional<IdeaLike> exist = ideaLikeRepository.findByIdeaIdAndUserId(ideaId, userId);
        boolean liked;
        if (exist.isPresent()) {
            // 取消点赞
            ideaLikeRepository.deleteByIdeaIdAndUserId(ideaId, userId);
            liked = false;
        } else {
            IdeaLike like = new IdeaLike();
            like.setIdeaId(ideaId);
            like.setUserId(userId);
            ideaLikeRepository.save(like);
            liked = true;
        }
        long count = ideaLikeRepository.countByIdeaId(ideaId);
        return new LikeResponseVO(liked, count);
    }

    public LikeResponseVO getLikeStatus(String authorization, String ideaId) {
        Optional<String> userOpt = tokenService.getUserIdFromAuthorization(authorization);
        Idea idea = ideaRepository.findById(ideaId).orElseThrow(() -> new RuntimeException("想法不存在"));

        // 若 idea PRIVATE 且未登录或非作者，则不可见
        if (idea.getVisibility() == Visibility.PRIVATE) {
            if (!userOpt.isPresent() || !idea.getUserId().equals(userOpt.get())) {
                throw new RuntimeException("无权限");
            }
        }

        long count = ideaLikeRepository.countByIdeaId(ideaId);
        boolean liked = false;
        if (userOpt.isPresent()) {
            liked = ideaLikeRepository.findByIdeaIdAndUserId(ideaId, userOpt.get()).isPresent();
        }
        return new LikeResponseVO(liked, count);
    }

    @Transactional
    public Map<String, String> createComment(String authorization, String ideaId, com.example.demo.vo.CommentCreateVO req) {
        String userId = tokenService.getUserIdFromAuthorization(authorization)
                .orElseThrow(() -> new RuntimeException("未登录"));

        Idea idea = ideaRepository.findById(ideaId).orElseThrow(() -> new RuntimeException("想法不存在"));

        // 若 idea PRIVATE 且不是本人，则禁止评论
        if (idea.getVisibility() == Visibility.PRIVATE && !idea.getUserId().equals(userId)) {
            throw new RuntimeException("无权限");
        }

        if (req.getContent() == null || req.getContent().trim().isEmpty()) {
            throw new RuntimeException("评论内容不能为空");
        }

        IdeaComment comment = new IdeaComment();
        comment.setId(UUID.randomUUID().toString());
        comment.setIdeaId(ideaId);
        comment.setUserId(userId);
        comment.setContent(req.getContent());
        comment.setVisibility(req.getVisibility() == null ? Visibility.PUBLIC : req.getVisibility());
        // 通过 userId 从本服务用户表获取 username 与 avatarUrl（若存在）
        userRepository.findById(userId).ifPresent(u -> {
            comment.setUserName(u.getUsername());
            comment.setAvatarUrl(u.getAvatarUrl());
        });
        ideaCommentRepository.save(comment);

        Map<String, String> resp = new HashMap<>();
        resp.put("commentId", comment.getId());
        resp.put("msg", "评论发布成功");
        return resp;
    }

    public com.example.demo.vo.PageResponse<CommentVO> listComments(String authorization, String ideaId) {
        Optional<String> userOpt = tokenService.getUserIdFromAuthorization(authorization);
        Idea idea = ideaRepository.findById(ideaId).orElseThrow(() -> new RuntimeException("想法不存在"));

        // 根据是否登录调用不同的 repository 查询，使用 unpaged 一次性读取所有可见评论
        Page<IdeaComment> p;
        if (userOpt.isPresent()) {
            p = ideaCommentRepository.findVisibleByIdeaId(ideaId, userOpt.get(), org.springframework.data.domain.Pageable.unpaged());
        } else {
            p = ideaCommentRepository.findPublicByIdeaId(ideaId, org.springframework.data.domain.Pageable.unpaged());
        }

        List<CommentVO> list = p.getContent().stream().map(c -> {
            CommentVO vo = new CommentVO();
            vo.setCommentId(c.getId());
            vo.setIdeaId(c.getIdeaId());
            vo.setUserId(c.getUserId());
            vo.setUserName(c.getUserName());
            vo.setAvatarUrl(c.getAvatarUrl());
            vo.setContent(c.getContent());
            vo.setVisibility(c.getVisibility());
            vo.setCreateTime(c.getCreateTime());
            boolean isAuthor = userOpt.isPresent() && userOpt.get().equals(c.getUserId());
            boolean isIdeaOwner = userOpt.isPresent() && userOpt.get().equals(idea.getUserId());
            vo.setCanDelete(isAuthor || isIdeaOwner);
            return vo;
        }).collect(Collectors.toList());

        return new com.example.demo.vo.PageResponse<>(p.getTotalElements(), list);
    }

    @Transactional
    public Map<String, String> deleteComment(String authorization, String commentId) {
        String userId = tokenService.getUserIdFromAuthorization(authorization)
                .orElseThrow(() -> new RuntimeException("未登录"));

        IdeaComment comment = ideaCommentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("评论不存在"));

        Idea idea = ideaRepository.findById(comment.getIdeaId())
                .orElseThrow(() -> new RuntimeException("想法不存在"));

        // 允许评论作者或该 idea 的作者删除
        if (!comment.getUserId().equals(userId) && !idea.getUserId().equals(userId)) {
            throw new RuntimeException("无权限");
        }

        ideaCommentRepository.deleteById(commentId);
        Map<String, String> resp = new HashMap<>();
        resp.put("msg", "评论删除成功");
        return resp;
    }
}
