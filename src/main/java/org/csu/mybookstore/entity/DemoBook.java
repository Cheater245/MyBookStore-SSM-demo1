package org.csu.mybookstore.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 演示用图书，字段与 resources/demo/books.json 中 books 元素一一对应。
 * 仅用于页面渲染，不落库；数据库版本见 Product。
 */
@Data
public class DemoBook {

    private String sku;

    private String title;

    private String author;

    private String categoryCode;

    private String categoryName;

    private BigDecimal price;

    private BigDecimal originalPrice;

    private int stock;

    private String publisher;

    private String isbn;

    private int pages;

    /** 出版年月，形如 2012-08 */
    private String pubDate;

    private double rating;

    /** 角标文案，如 畅销、经典 */
    private String tag;

    private int sales;

    /** 封面色调，对应 bookstore.css 中的 cover--xxx */
    private String tone;

    private boolean featured;

    private String summary;

    private String intro;

    private String authorBio;

    /** 目录，可能为空 */
    private List<String> toc = List.of();

    /** 原价高于售价时才展示划线价与折扣 */
    public boolean isDiscounted() {
        return originalPrice != null && price != null && originalPrice.compareTo(price) > 0;
    }

    /** 折扣百分比，如 28.00 / 45.00 得 62，页面显示为“62 折” */
    public int getDiscountPercent() {
        if (!isDiscounted()) {
            return 100;
        }
        return (int) Math.round(price.doubleValue() / originalPrice.doubleValue() * 100);
    }
}