package org.csu.mybookstore.controller;

import jakarta.servlet.http.HttpSession;
import org.csu.mybookstore.dto.CartItemView;
import org.csu.mybookstore.dto.SessionUser;
import org.csu.mybookstore.service.CartService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * 购物车控制器：基于 Session 中的当前用户读写 cart_item。
 * 写操作全部采用 PRG 模式（POST 处理完 redirect:/cart），刷新页面不会重复提交；
 * 未登录一律跳转登录页，条目不存在或不属于当前用户按 404 处理，不暴露裸异常。
 */
@Controller
public class CartController {

    /** 满 99 包邮，否则 8 元运费（与 store.js 的即时合计口径一致）。 */
    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("99");
    private static final BigDecimal SHIPPING_FEE = new BigDecimal("8");

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    /** 购物车列表：联 product 表取实时价格，运费与合计在服务端计算。 */
    @GetMapping({"/cart", "/Cart.html"})
    public String cart(HttpSession session, Model model) {
        Long userId = currentUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        List<CartItemView> lines = cartService.list(userId);
        BigDecimal subtotal = lines.stream()
                .map(CartItemView::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal shipping = lines.isEmpty() || subtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0
                ? BigDecimal.ZERO : SHIPPING_FEE;
        int itemCount = cartService.count(userId);
        model.addAttribute("lines", lines);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("shipping", shipping);
        model.addAttribute("total", subtotal.add(shipping));
        model.addAttribute("itemCount", itemCount);
        // 顶部角标与列表页共用同一份件数
        model.addAttribute("cartCount", itemCount);
        return "cart";
    }

    /** 加购：同商品累加，总量不超过 99 且不超过库存。 */
    @PostMapping("/cart/add")
    public String add(@RequestParam("sku") String sku,
                      @RequestParam("quantity") int quantity,
                      HttpSession session,
                      RedirectAttributes redirectAttributes) {
        Long userId = currentUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        try {
            cartService.add(userId, sku, quantity);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
        return "redirect:/cart";
    }

    /** 改数量：1~99 且不超过库存，带乐观锁。 */
    @PostMapping("/cart/update")
    public String update(@RequestParam("cartItemId") Long cartItemId,
                         @RequestParam("quantity") int quantity,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        Long userId = currentUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        try {
            cartService.update(userId, cartItemId, quantity);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
        return "redirect:/cart";
    }

    /** 删除：只能删自己的条目。 */
    @PostMapping("/cart/remove")
    public String remove(@RequestParam("cartItemId") Long cartItemId,
                         HttpSession session) {
        Long userId = currentUserId(session);
        if (userId == null) {
            return "redirect:/login";
        }
        try {
            cartService.remove(userId, cartItemId);
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
        return "redirect:/cart";
    }

    /** 读取 loginUser 会话中的当前用户 id，未登录返回 null。 */
    private Long currentUserId(HttpSession session) {
        SessionUser su = (SessionUser) session.getAttribute(SessionUser.SESSION_KEY);
        return su == null ? null : su.id();
    }

}
