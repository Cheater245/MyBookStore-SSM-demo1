package org.csu.mybookstore.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 演示用购物车行：一本书加一份数量，金额按图书单价实时计算。
 */
@Data
public class DemoCartLine {

    private final DemoBook book;

    private final int qty;

    public DemoCartLine(DemoBook book, int qty) {
        this.book = book;
        this.qty = qty;
    }

    /** 单价 */
    public BigDecimal getPrice() {
        return book.getPrice();
    }

    /** 小计 = 单价 × 数量 */
    public BigDecimal getLineTotal() {
        return book.getPrice().multiply(BigDecimal.valueOf(qty));
    }
}