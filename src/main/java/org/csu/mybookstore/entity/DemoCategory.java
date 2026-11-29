package org.csu.mybookstore.entity;

import lombok.Data;

/**
 * 演示用图书分类，字段与 resources/demo/books.json 中 categories 元素一一对应。
 */
@Data
public class DemoCategory {

    /** 分类代码，如 lit、tech */
    private String code;

    /** 中文名 */
    private String name;

    /** 英文名，用于页面上的装饰性小标题 */
    private String en;

    /** 封面上的单字标记，如“文”“计” */
    private String mark;

    /** 分类简介 */
    private String desc;
}