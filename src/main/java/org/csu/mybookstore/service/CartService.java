package org.csu.mybookstore.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.csu.mybookstore.dto.CartItemView;
import org.csu.mybookstore.entity.CartItem;
import org.csu.mybookstore.entity.Product;
import org.csu.mybookstore.mapper.CartItemMapper;
import org.csu.mybookstore.mapper.ProductMapper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * 购物车服务：面向登录用户读写 cart_item。
 * - 价格不落库，展示时联 product 表取当前售价；
 * - 数量写操作使用 version 乐观锁（UPDATE 带 version 条件并自增）；
 * - 所有条目按用户隔离，操作他人条目一律视为不存在。
 * 业务校验失败抛 IllegalArgumentException（Controller 转为提示消息），
 * 商品/条目不存在抛 NoSuchElementException（Controller 转 404）。
 */
@Service
public class CartService {

    /** Session 中当前用户主键的键名；M1 真实登录完成后沿用同一键即可。 */
    public static final String SESSION_CURRENT_USER_ID = "currentUserId";

    /** 单条目数量区间，与数据库 CHECK 约束 1~99 一致 */
    private static final int MIN_QUANTITY = 1;
    private static final int MAX_QUANTITY = 99;

    /** 只有上架商品可以加入购物车 */
    private static final String STATUS_ON_SALE = "ON_SALE";

    private final CartItemMapper cartItemMapper;

    private final ProductMapper productMapper;

    public CartService(CartItemMapper cartItemMapper, ProductMapper productMapper) {
        this.cartItemMapper = cartItemMapper;
        this.productMapper = productMapper;
    }

    /**
     * 加购：同商品累加；总量不超过 99 且不超过当前库存。
     * 商品不存在或未上架抛 NoSuchElementException。
     */
    public void add(Long userId, String sku, int quantity) {
        checkQuantity(quantity);
        Product product = productMapper.selectOne(
                new LambdaQueryWrapper<Product>().eq(Product::getSku, sku));
        if (product == null || !STATUS_ON_SALE.equals(product.getStatus())) {
            throw new NoSuchElementException("商品不存在或已下架：" + sku);
        }
        CartItem existing = findOwn(userId, product.getId());
        if (existing == null) {
            checkStock(quantity, product.getStock());
            CartItem item = new CartItem();
            item.setUserId(userId);
            item.setProductId(product.getId());
            item.setQuantity(quantity);
            try {
                cartItemMapper.insert(item);
            } catch (DuplicateKeyException e) {
                // 并发重复加购撞上唯一键 (user_id, product_id)：重读后改走累加路径
                CartItem again = findOwn(userId, product.getId());
                if (again == null) {
                    throw new IllegalArgumentException("购物车正忙，请重试");
                }
                increase(again, quantity, product.getStock());
            }
        } else {
            increase(existing, quantity, product.getStock());
        }
    }

    /** 改数量：1~99 且不超过当前库存；条目不存在或不属于当前用户视为不存在。 */
    public void update(Long userId, Long cartItemId, int quantity) {
        checkQuantity(quantity);
        CartItem item = requireOwn(userId, cartItemId);
        Product product = productMapper.selectById(item.getProductId());
        if (product == null) {
            throw new NoSuchElementException("商品不存在：" + item.getProductId());
        }
        checkStock(quantity, product.getStock());
        if (cartItemMapper.updateQuantity(cartItemId, quantity, item.getVersion()) != 1) {
            throw new IllegalArgumentException("购物车正忙，请重试");
        }
    }

    /** 删除：只能删自己的条目，否则视为不存在。 */
    public void remove(Long userId, Long cartItemId) {
        if (cartItemMapper.deleteOwnById(cartItemId, userId) != 1) {
            throw new NoSuchElementException("购物车条目不存在：" + cartItemId);
        }
    }

    /** 列表：联 product 取实时价格/封面/库存，行小计在内存中用 BigDecimal 计算。 */
    public List<CartItemView> list(Long userId) {
        List<CartItemView> lines = cartItemMapper.selectViewsByUserId(userId);
        for (CartItemView line : lines) {
            line.setLineTotal(line.getPrice().multiply(BigDecimal.valueOf(line.getQuantity())));
        }
        return lines;
    }

    /** 角标数量：该用户购物车件数合计，未登录返回 0。 */
    public int count(Long userId) {
        return userId == null ? 0 : cartItemMapper.countQuantity(userId);
    }

    /** 累加已有条目：总量上限与库存校验后走乐观锁更新。 */
    private void increase(CartItem existing, int quantity, int stock) {
        int newQuantity = existing.getQuantity() + quantity;
        if (newQuantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("同一商品在购物车中最多 99 件");
        }
        checkStock(newQuantity, stock);
        if (cartItemMapper.updateQuantity(existing.getId(), newQuantity, existing.getVersion()) != 1) {
            throw new IllegalArgumentException("购物车正忙，请重试");
        }
    }

    /** 查询当前用户名下某商品的条目，不存在返回 null。 */
    private CartItem findOwn(Long userId, Long productId) {
        return cartItemMapper.selectOne(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .eq(CartItem::getProductId, productId));
    }

    /** 按主键取条目并校验归属；不存在或不属于当前用户一律抛 NoSuchElementException。 */
    private CartItem requireOwn(Long userId, Long cartItemId) {
        CartItem item = cartItemMapper.selectById(cartItemId);
        if (item == null || !item.getUserId().equals(userId)) {
            throw new NoSuchElementException("购物车条目不存在：" + cartItemId);
        }
        return item;
    }

    private void checkQuantity(int quantity) {
        if (quantity < MIN_QUANTITY || quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("数量需在 1~99 之间");
        }
    }

    private void checkStock(int quantity, int stock) {
        if (quantity > stock) {
            throw new IllegalArgumentException("库存不足，当前仅剩 " + stock + " 件");
        }
    }

}
