package org.csu.mybookstore.entity;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 演示数据仓库：启动时把 resources/demo/books.json 读进内存，
 * 并额外提供购物车、订单等硬编码演示数据。重启即还原，不写数据库。
 */
@Component
public class DemoCatalog {

    private static final String RESOURCE = "demo/books.json";

    /** 满 99 元免运费，与 static/js/store.js 的结算规则保持一致 */
    private static final BigDecimal FREE_SHIPPING_LIMIT = new BigDecimal("99");

    private static final BigDecimal SHIPPING_FEE = new BigDecimal("8");

    private static final BigDecimal FREE_SHIPPING = new BigDecimal("0.00");

    private final List<DemoCategory> categories;

    private final List<DemoBook> books;

    private final Map<String, DemoBook> booksBySku = new LinkedHashMap<>();

    private final List<DemoCartLine> cartLines;

    private final List<DemoOrder> orders;

    public DemoCatalog() {
        JsonMapper mapper = JsonMapper.builder().build();
        JsonNode root = readTree(mapper);

        List<DemoCategory> loadedCategories = new ArrayList<>();
        for (JsonNode node : root.path("categories")) {
            loadedCategories.add(mapper.treeToValue(node, DemoCategory.class));
        }
        List<DemoBook> loadedBooks = new ArrayList<>();
        for (JsonNode node : root.path("books")) {
            loadedBooks.add(mapper.treeToValue(node, DemoBook.class));
        }
        if (loadedBooks.isEmpty()) {
            throw new IllegalStateException("演示数据 " + RESOURCE + " 中没有图书");
        }

        this.categories = List.copyOf(loadedCategories);
        this.books = List.copyOf(loadedBooks);
        this.books.forEach(book -> booksBySku.put(book.getSku(), book));

        this.cartLines = List.of(
                line("BK-001", 1),
                line("BK-005", 1),
                line("BK-012", 1),
                line("BK-013", 1));

        List<DemoCartLine> first = List.of(line("BK-004", 1));
        List<DemoCartLine> second = List.of(line("BK-001", 2), line("BK-012", 1));
        List<DemoCartLine> third = List.of(line("BK-014", 1));
        this.orders = List.of(
                order(1L, "MB20261115001", "2026-11-15", "DONE", first),
                order(2L, "MB20261112002", "2026-11-12", "SHIPPING", second),
                order(3L, "MB20261103003", "2026-11-03", "DONE", third));
    }

    private JsonNode readTree(JsonMapper mapper) {
        try (InputStream in = new ClassPathResource(RESOURCE).getInputStream()) {
            return mapper.readTree(in);
        } catch (IOException e) {
            throw new UncheckedIOException("无法读取演示数据 " + RESOURCE, e);
        }
    }

    private DemoCartLine line(String sku, int qty) {
        DemoBook book = booksBySku.get(sku);
        if (book == null) {
            throw new IllegalStateException("演示数据 " + RESOURCE + " 缺少图书：" + sku);
        }
        return new DemoCartLine(book, qty);
    }

    private DemoOrder order(Long id, String no, String date, String status, List<DemoCartLine> lines) {
        return new DemoOrder(id, no, date, status, "陈默", "138 0013 6621",
                "上海市杨浦区邯郸路 220 号 3 号楼 502 室", "支付宝", lines, shippingOf(subtotalOf(lines)));
    }

    /** 全部图书，顺序与 books.json 一致 */
    public List<DemoBook> books() {
        return books;
    }

    /** 全部图书分类 */
    public List<DemoCategory> categories() {
        return categories;
    }

    /** 按 SKU 查图书 */
    public Optional<DemoBook> find(String sku) {
        return Optional.ofNullable(sku == null ? null : booksBySku.get(sku));
    }

    /** 某分类下的图书数量 */
    public Long countOf(String categoryCode) {
        return books.stream()
                .filter(book -> book.getCategoryCode() != null && book.getCategoryCode().equals(categoryCode))
                .count();
    }

    /** 相关推荐：同分类优先，不足时用其他分类补齐 */
    public List<DemoBook> related(DemoBook book, int limit) {
        List<DemoBook> sameCategory = new ArrayList<>();
        List<DemoBook> others = new ArrayList<>();
        for (DemoBook candidate : books) {
            if (candidate.getSku().equals(book.getSku())) {
                continue;
            }
            if (candidate.getCategoryCode() != null && candidate.getCategoryCode().equals(book.getCategoryCode())) {
                sameCategory.add(candidate);
            } else {
                others.add(candidate);
            }
        }
        List<DemoBook> result = new ArrayList<>(sameCategory);
        for (DemoBook other : others) {
            if (result.size() >= limit) {
                break;
            }
            result.add(other);
        }
        return result.size() > limit ? List.copyOf(result.subList(0, limit)) : List.copyOf(result);
    }

    /** 首页/登录页推荐位：featured 为 true 的图书 */
    public List<DemoBook> editorsPicks() {
        return books.stream().filter(DemoBook::isFeatured).toList();
    }

    /** 购物车明细 */
    public List<DemoCartLine> cartLines() {
        return cartLines;
    }

    /** 购物车商品件数 */
    public int cartCount() {
        return cartLines.stream().mapToInt(DemoCartLine::getQty).sum();
    }

    /** 购物车商品金额（不含运费） */
    public BigDecimal cartSubtotal() {
        return subtotalOf(cartLines);
    }

    /** 运费：满 99 或空购物车免运费，否则 8 元 */
    public BigDecimal shippingOf(BigDecimal subtotal) {
        if (subtotal == null || subtotal.signum() <= 0 || subtotal.compareTo(FREE_SHIPPING_LIMIT) >= 0) {
            return FREE_SHIPPING;
        }
        return SHIPPING_FEE;
    }

    /** 全部订单，按时间倒序 */
    public List<DemoOrder> orders() {
        return orders;
    }

    /** 按 id 查订单 */
    public Optional<DemoOrder> findOrder(Long id) {
        return orders.stream().filter(order -> order.getId().equals(id)).findFirst();
    }

    private static BigDecimal subtotalOf(List<DemoCartLine> lines) {
        return lines.stream()
                .map(DemoCartLine::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}