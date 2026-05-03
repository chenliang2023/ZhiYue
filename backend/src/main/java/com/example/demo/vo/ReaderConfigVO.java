package com.example.demo.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReaderConfigVO {
    private Integer fontSize;
    private Double lineHeight;
    private String theme;
    private String pageWidth;
}