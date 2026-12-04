package org.csu.mybookstore.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 下单时的购物车快照行：由 CartItemMapper 联 product 表一次查出。
 * 下单事务内不再逐行回查商品，price / stock / onSale 均为查询瞬间的最新值。
 */
@Getter
@Setter
public class CheckoutLine {

    /** 商品主键 */
    private Long productId;

    /** 购买数量 */
    private Integer quantity;

    /** 商品销售编码，下单时作为 sku 快照 */
    private String sku;

    /** 商品名称，下单时作为名称快照 */
    private String name;

    /** 封面图站内静态资源相对路径，下单时作为封面快照 */
    private String coverImage;

    /** 当前售价（单价），下单时冻结为 order_item.unit_price */
    private BigDecimal price;

    /** 当前库存，用于预校验与友好提示 */
    private Integer stock;

    /** 上架标记：1=上架 0=下架 */
    private Integer onSale;

}
