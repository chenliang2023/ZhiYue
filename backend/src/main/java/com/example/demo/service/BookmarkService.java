// src/main/java/com/example/demo/service/BookmarkService.java
package com.example.demo.service;

import com.example.demo.entity.Book;
import com.example.demo.entity.Bookmark;
import com.example.demo.entity.Chapter;
import com.example.demo.repository.BookRepository;
import com.example.demo.repository.BookmarkRepository;
import com.example.demo.repository.ChapterRepository;
import com.example.demo.vo.BookmarkAddResponse;
import com.example.demo.vo.BookmarkAddVO;
import com.example.demo.vo.BookmarkVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class BookmarkService {

    @Autowired
    private BookmarkRepository bookmarkRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private ChapterRepository chapterRepository;

    @Autowired
    private TokenService tokenService;

    /**
     * 5.1 添加书签：若同一 user+book+chapter+pos 已存在，则直接返回已有书签
     */
    @Transactional
    public BookmarkAddResponse addBookmark(String authorization, BookmarkAddVO req) {
        String userId = tokenService.getUserIdFromAuthorization(authorization)
                .orElseThrow(() -> new RuntimeException("未登录"));

        if (req.getBookId() == null || req.getChapterId() == null || req.getFirstWordPos() == null) {
            throw new RuntimeException("参数缺失");
        }

        if (!bookRepository.existsById(req.getBookId())) {
            throw new RuntimeException("书籍不存在");
        }

        if (!chapterRepository.existsById(req.getChapterId())) {
            throw new RuntimeException("章节不存在");
        }

        Optional<Bookmark> exist = bookmarkRepository
                .findByBookIdAndChapterIdAndFirstWordPosAndUserId(req.getBookId(), req.getChapterId(), req.getFirstWordPos(), userId);
        Bookmark bookmark;
        if (exist.isPresent()) {
            bookmark = exist.get();
            if (req.getTitle() != null) bookmark.setTitle(req.getTitle());
            if (req.getNote() != null) bookmark.setNote(req.getNote());
        } else {
            bookmark = new Bookmark();
            bookmark.setUserId(userId);
            bookmark.setBookId(req.getBookId());
            bookmark.setChapterId(req.getChapterId());
            bookmark.setFirstWordPos(req.getFirstWordPos());
            bookmark.setTitle(req.getTitle());
            bookmark.setNote(req.getNote());
        }

        bookmark = bookmarkRepository.save(bookmark);
        return new BookmarkAddResponse(bookmark.getBookmarkId(), "书签添加成功");
    }

    /**
     * 5.2 获取书籍下当前用户的所有书签
     */
    public List<BookmarkVO> listByBook(String authorization, String bookId) {
        String userId = tokenService.getUserIdFromAuthorization(authorization)
                .orElseThrow(() -> new RuntimeException("未登录"));

        if (!bookRepository.existsById(bookId)) {
            throw new RuntimeException("书籍不存在");
        }

        List<Bookmark> list = bookmarkRepository.findByBookIdAndUserIdOrderByAddTimeAsc(bookId, userId);

        Set<String> chapterIds = list.stream()
                .map(Bookmark::getChapterId)
                .collect(Collectors.toSet());
        Map<String, Chapter> chapterMap = chapterRepository.findAllById(chapterIds)
                .stream()
                .collect(Collectors.toMap(Chapter::getChapterId, c -> c));

        return list.stream().map(b -> {
            BookmarkVO vo = new BookmarkVO();
            vo.setBookmarkId(b.getBookmarkId());
            vo.setChapterId(b.getChapterId());
            Chapter ch = chapterMap.get(b.getChapterId());
            vo.setChapterTitle(ch != null ? ch.getChapterTitle() : null);
            vo.setFirstWordPos(b.getFirstWordPos());
            vo.setTitle(b.getTitle());
            vo.setNote(b.getNote());
            vo.setAddTime(b.getAddTime());
            return vo;
        }).collect(Collectors.toList());
    }

    /**
     * 5.3 删除书签（只能删除自己创建的）
     */
    @Transactional
    public Map<String, String> deleteBookmark(String authorization, String bookmarkId) {
        String userId = tokenService.getUserIdFromAuthorization(authorization)
                .orElseThrow(() -> new RuntimeException("未登录"));

        Optional<Bookmark> bOpt = bookmarkRepository.findByBookmarkIdAndUserId(bookmarkId, userId);
        if (!bOpt.isPresent()) {
            throw new RuntimeException("书签不存在或无权限");
        }
        bookmarkRepository.deleteById(bookmarkId);
        Map<String, String> resp = new HashMap<>();
        resp.put("msg", "书签删除成功");
        return resp;
    }
}
