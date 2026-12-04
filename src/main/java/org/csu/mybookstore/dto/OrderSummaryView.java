package org.csu.mybookstore.dto;

import org.csu.mybookstore.entity.OrderItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单列表页的单笔订单摘要：订单主信息 + 聚合后的明细行。
 * subtotal 由明细行现算；shipping 用 totalAmount 反解，
 * 不复用下单时的运费规则，避免规则调整后历史订单展示错乱。
 */
public record OrderSummaryView(
        Long id,
        String orderNo,
        LocalDateTime createdAt,
        String status,
        String statusText,
        int itemCount,
        BigDecimal subtotal,
        BigDecimal shipping,
        BigDecimal totalAmount,
        List<OrderItem> items
) {
}
