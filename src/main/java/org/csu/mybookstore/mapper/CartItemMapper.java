package org.csu.mybookstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.csu.mybookstore.dto.CartItemView;
import org.csu.mybookstore.dto.CheckoutLine;
import org.csu.mybookstore.entity.CartItem;

import java.util.List;

/**
 * 购物车 Mapper：通用 CRUD 继承 BaseMapper&lt;CartItem&gt;；
 * 行展示与数量写操作走自定义 SQL（联表实时价格 + version 乐观锁）。
 */
@Mapper
public interface CartItemMapper extends BaseMapper<CartItem> {

    /**
     * 按用户查询购物车行，联 product 表取实时价格/封面/库存；
     * cart_item 中没有价格列，单价始终以商品当前售价为准。
     */
    @Select("""
            SELECT ci.id         AS cartItemId,
                   ci.product_id AS productId,
                   p.sku         AS sku,
                   p.name        AS name,
                   p.cover_image AS coverImage,
                   p.price       AS price,
                   ci.quantity   AS quantity,
                   p.stock       AS stock
            FROM cart_item ci
            JOIN product p ON p.id = ci.product_id
            WHERE ci.user_id = #{userId}
            ORDER BY ci.id DESC
            """)
    List<CartItemView> selectViewsByUserId(@Param("userId") Long userId);

    /**
     * 下单时的购物车快照：联 product 表一次读出价格/库存/上架状态，
     * 按 product_id 升序返回——下单事务内按该顺序加锁扣库存，并发下加锁顺序一致，降低死锁概率。
     */
    @Select("""
            SELECT ci.product_id AS productId,
                   ci.quantity   AS quantity,
                   p.sku         AS sku,
                   p.name        AS name,
                   p.cover_image AS coverImage,
                   p.price       AS price,
                   p.stock       AS stock,
                   p.on_sale     AS onSale
            FROM cart_item ci
            JOIN product p ON p.id = ci.product_id
            WHERE ci.user_id = #{userId}
            ORDER BY ci.product_id ASC
            """)
    List<CheckoutLine> selectCheckoutRows(@Param("userId") Long userId);

    /** 购物车角标：该用户全部条目的件数合计。 */
    @Select("SELECT COALESCE(SUM(quantity), 0) FROM cart_item WHERE user_id = #{userId}")
    int countQuantity(@Param("userId") Long userId);

    /**
     * 乐观锁更新数量：WHERE 同时比对 version 并自增 version；
     * 影响行数为 0 表示条目已被其他请求修改，调用方需提示重试。
     */
    @Update("""
            UPDATE cart_item
            SET quantity = #{quantity}, version = version + 1
            WHERE id = #{id} AND version = #{version}
            """)
    int updateQuantity(@Param("id") Long id,
                       @Param("quantity") int quantity,
                       @Param("version") Long version);

    /** 删除自己的条目：带 user_id 条件，防止删除他人数据。 */
    @Delete("DELETE FROM cart_item WHERE id = #{id} AND user_id = #{userId}")
    int deleteOwnById(@Param("id") Long id, @Param("userId") Long userId);

}
