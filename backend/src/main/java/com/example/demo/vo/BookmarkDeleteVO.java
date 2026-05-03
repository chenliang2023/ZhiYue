package com.example.demo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 对应 5.3 删除书签接口 请求体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookmarkDeleteVO {
    private String bookmarkId;
}
