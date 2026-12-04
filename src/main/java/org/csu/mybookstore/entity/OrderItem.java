package org.csu.mybookstore.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 订单明细，对应 mybookstore 数据库中的 order_item 表。
 * 全部商品信息使用快照字段：下单瞬间冻结 sku / 名称 / 封面 / 单价，
 * 之后商品改名、改价、更换封面都不影响历史订单的展示与金额。
 */
@Getter
@Setter
@TableName("order_item")
public class OrderItem {

    /** 内部主键，数据库自增 BIGINT */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 所属订单 */
    private Long orderId;

    /** 商品主键；(order_id, product_id) 有唯一键约束 */
    private Long productId;

    /** SKU 快照 */
    private String skuSnapshot;

    /** 商品名称快照 */
    private String productNameSnapshot;

    /** 封面图相对路径快照 */
    private String coverImageSnapshot;

    /** 下单时的单价快照，DECIMAL(12,2) */
    private BigDecimal unitPrice;

    /** 数量，1~99 */
    private Integer quantity;

    /** 行小计 = unitPrice × quantity，DECIMAL(12,2)，必须与单价×数量精确相等 */
    private BigDecimal lineAmount;

}
