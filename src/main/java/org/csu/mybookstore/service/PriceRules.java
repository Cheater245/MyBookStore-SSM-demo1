package org.csu.mybookstore.service;

import java.math.BigDecimal;

/**
 * 价格规则：运费口径的唯一出处。
 * 购物车页、结算页、下单共用同一套阈值与运费，避免各处各自定义常量导致金额不一致。
 */
public final class PriceRules {

    /** 免运费门槛：商品小计满 99 元包邮 */
    public static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("99");

    /** 未达免运费门槛时的固定运费 */
    public static final BigDecimal SHIPPING_FEE = new BigDecimal("8");

    /**
     * 计算运费：小计为空、不大于 0 或达到免运费门槛时为 0，否则 8 元。
     * 金额一律 BigDecimal，比较用 compareTo。
     */
    public static BigDecimal shippingOf(BigDecimal subtotal) {
        if (subtotal == null
                || subtotal.compareTo(BigDecimal.ZERO) <= 0
                || subtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0) {
            return BigDecimal.ZERO;
        }
        return SHIPPING_FEE;
    }

    private PriceRules() {
    }
}
