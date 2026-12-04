package org.csu.mybookstore.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 购物车条目，对应 mybookstore 数据库中的 cart_item 表。
 * 价格不落库：展示时通过联表取 product 当前价格；
 * 数量写操作使用 version 乐观锁，防止旧值覆盖。
 */
@Getter
@Setter
@TableName("cart_item")
public class CartItem {

    /** 内部主键，数据库自增 BIGINT */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 所属用户，对应 store_user.id */
    private Long userId;

    /** 商品主键，同一用户同一商品由唯一键 (user_id, product_id) 保证只有一行 */
    private Long productId;

    /** 数量，与数据库 CHECK 约束 1~99 保持一致 */
    private Integer quantity;

    /** 版本号，数量写操作显式递增，防旧值覆盖 */
    private Long version;

    /** 创建时间，对应数据库列 create_at（无 d，与 order 表的 created_at 不同） */
    @TableField("create_at")
    private LocalDateTime createdAt;

    /** 更新时间，对应数据库列 update_at（无 d） */
    @TableField("update_at")
    private LocalDateTime updatedAt;

}
