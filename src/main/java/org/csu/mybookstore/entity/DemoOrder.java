package org.csu.mybookstore.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 演示用订单。status 取值：SHIPPING=待发货，DONE=已完成。
 * 商品件数、金额均由明细行实时汇总。
 */
@Data
public class DemoOrder {

    private final Long id;

    /** 订单号，如 MB20261115001 */
    private final String no;

    /** 下单日期，形如 2026-11-15 */
    private final String date;

    private final String status;

    private final String receiver;

    private final String phone;

    private final String address;

    private final String payment;

    private final List<DemoCartLine> lines;

    private final BigDecimal shipping;

    public DemoOrder(Long id, String no, String date, String status, String receiver,
                     String phone, String address, String payment,
                     List<DemoCartLine> lines, BigDecimal shipping) {
        this.id = id;
        this.no = no;
        this.date = date;
        this.status = status;
        this.receiver = receiver;
        this.phone = phone;
        this.address = address;
        this.payment = payment;
        this.lines = lines;
        this.shipping = shipping;
    }

    /** 商品件数 */
    public int getItemCount() {
        return lines.stream().mapToInt(DemoCartLine::getQty).sum();
    }

    /** 商品金额 */
    public BigDecimal getSubtotal() {
        return lines.stream()
                .map(DemoCartLine::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** 实付金额 = 商品金额 + 运费 */
    public BigDecimal getTotal() {
        return getSubtotal().add(shipping);
    }

    /** 状态文案 */
    public String getStatusText() {
        return "DONE".equals(status) ? "已完成" : "待发货";
    }
}