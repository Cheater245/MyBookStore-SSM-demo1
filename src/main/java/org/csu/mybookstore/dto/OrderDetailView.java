package org.csu.mybookstore.dto;

import org.csu.mybookstore.entity.OrderItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单详情视图：主信息 + 金额 + 收货/支付信息 + 明细行。
 * step 只用于模板驱动四步进度条：1~4 对应待支付~已完成，0 表示已取消（四步全不亮）。
 */
public record OrderDetailView(
        Long id,
        String orderNo,
        String status,
        String statusText,
        int step,
        LocalDateTime createdAt,
        String receiverName,
        String receiverPhone,
        String receiverAddress,
        int itemCount,
        BigDecimal subtotal,
        BigDecimal shipping,
        BigDecimal totalAmount,
        boolean canCancel,
        String paymentMethod,
        LocalDateTime paidAt,
        LocalDateTime cancelledAt,
        LocalDateTime shippedAt,
        LocalDateTime completedAt,
        List<OrderItem> items
) {
}
