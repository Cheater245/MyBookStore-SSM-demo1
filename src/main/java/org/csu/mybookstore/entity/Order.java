package org.csu.mybookstore.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单，对应 mybookstore 数据库中的 `order` 表。
 * order 是 MySQL 保留字，表名必须带反引号写成 "`order`"，否则生成的 SQL 会直接语法错误；
 * 订单表的时间列是 created_at / update_at（带 d），与 product / cart_item / user 的
 * create_at / update_at（无 d）不同，因此这里显式标注 @TableField，不依赖驼峰自动映射。
 */
@Getter
@Setter
@TableName("`order`")
public class Order {

    /** 内部主键，数据库自增 BIGINT */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 订单号：MB + 时间戳 + 3 位随机数，UNIQUE */
    private String orderNo;

    /** 下单用户 */
    private Long userId;

    /** 订单状态：PENDING_PAYMENT / PAID / SHIPPED / COMPLETED / CANCELLED */
    private String status;

    /** 实付总额 = 商品小计 + 运费 */
    private BigDecimal totalAmount;

    /** 收货人 */
    private String receiverName;

    /** 收货人手机号 */
    private String receiverPhone;

    /** 收货地址 */
    private String receiverAddress;

    /** 创建时间，对应数据库列 created_at（注意带 d，与 product 的 create_at 不同） */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /** 更新时间，对应数据库列 update_at（注意带 d） */
    @TableField("update_at")
    private LocalDateTime updatedAt;

    /** 支付方式：仅 M5 模拟支付后写入，待支付/已取消时保持 NULL（数据库 CHECK 约束） */
    private String paymentMethod;

    /** 支付流水号：仅 M5 模拟支付后写入，待支付/已取消时保持 NULL */
    private String paymentNo;

    /** 支付时间：仅 PAID 之后状态非空 */
    private LocalDateTime paidAt;

    /** 取消时间：仅 CANCELLED 状态非空 */
    private LocalDateTime cancelledAt;

    /** 发货时间：仅 SHIPPED / COMPLETED 状态非空 */
    private LocalDateTime shippedAt;

    /** 完成时间：仅 COMPLETED 状态非空 */
    private LocalDateTime completedAt;

}
