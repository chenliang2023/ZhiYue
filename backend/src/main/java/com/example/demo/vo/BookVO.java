package com.example.demo.vo;

import com.example.demo.entity.Book;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookVO {
    private String bookId;
    private String title;
    private String author;
    private Integer totalChapters;
    private String coverUrl;  // 添加封面URL字段
    
    // 添加一个接受Book对象的构造方法
    public BookVO(Book book) {
        this.bookId = book.getBookId();
        this.title = book.getTitle();
        this.author = book.getAuthor();
        this.totalChapters = book.getTotalChapters();
        this.coverUrl = book.getCoverUrl();  // 添加封面URL的赋值
    }
}