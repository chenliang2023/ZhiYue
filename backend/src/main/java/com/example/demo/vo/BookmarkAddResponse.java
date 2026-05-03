package com.example.demo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 对应 5.1 添加书签接口 响应 data
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookmarkAddResponse {
    private String bookmarkId;
    private String msg;
}
