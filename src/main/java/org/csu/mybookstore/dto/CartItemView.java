package org.csu.mybookstore.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 购物车行展示：由 CartItemMapper 联 product 表查询组装，
 * price 为商品当前售价（cart_item 不存价格快照），lineTotal 由 Service 用 BigDecimal 计算。
 */
@Getter
@Setter
public class CartItemView {

    /** 购物车条目主键 */
    private Long cartItemId;

    /** 商品主键 */
    private Long productId;

    /** 商品唯一销售编码 */
    private String sku;

    /** 商品名称 */
    private String name;

    /** 封面图站内静态资源相对路径 */
    private String coverImage;

    /** 商品当前售价 */
    private BigDecimal price;

    /** 数量 */
    private Integer quantity;

    /** 行小计 = price × quantity */
    private BigDecimal lineTotal;

    /** 商品当前库存，用于数量上限校验与页面提示 */
    private Integer stock;

}
