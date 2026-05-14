package com.example.aichat.service.tool;

import com.example.aichat.domain.OrderItemDetail;
import com.example.aichat.domain.OrderSummary;
import com.example.aichat.domain.Product;
import com.example.aichat.mapper.OrderMapper;
import com.example.aichat.mapper.ProductMapper;
import com.example.aichat.service.RequestUserContext;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class CustomerServiceTools {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final OrderMapper orderMapper;
    private final ProductMapper productMapper;

    public CustomerServiceTools(OrderMapper orderMapper, ProductMapper productMapper) {
        this.orderMapper = orderMapper;
        this.productMapper = productMapper;
    }

    @Tool("查询当前登录用户的订单列表")
    public String listMyOrders() {
        Long userId = RequestUserContext.requireUserId();
        List<OrderSummary> orders = orderMapper.findOrdersByUserId(userId);
        if (orders.isEmpty()) {
            return "当前没有查询到你的订单。";
        }

        StringBuilder sb = new StringBuilder("你的订单如下：\n");
        for (OrderSummary order : orders) {
            sb.append("- 订单号: ").append(order.getOrderNo())
                    .append(", 状态: ").append(order.getStatus())
                    .append(", 金额: ").append(order.getTotalAmount())
                    .append(", 下单时间: ").append(order.getCreatedAt().format(TIME_FORMATTER))
                    .append("\n");
        }
        return sb.toString();
    }

    @Tool("根据订单号查询当前登录用户订单状态")
    public String queryMyOrderStatus(@P("订单号") String orderNo) {
        Long userId = RequestUserContext.requireUserId();
        OrderSummary order = orderMapper.findOrderByOrderNoAndUserId(orderNo, userId);
        if (order == null) {
            return "未查询到该订单，请确认订单号是否正确。";
        }

        return "订单 " + order.getOrderNo() + " 当前状态为 " + order.getStatus()
                + "，订单金额 " + order.getTotalAmount()
                + "，下单时间 " + order.getCreatedAt().format(TIME_FORMATTER) + "。";
    }

    @Tool("根据订单号查询当前登录用户订单商品明细")
    public String queryMyOrderItems(@P("订单号") String orderNo) {
        Long userId = RequestUserContext.requireUserId();
        OrderSummary order = orderMapper.findOrderByOrderNoAndUserId(orderNo, userId);
        if (order == null) {
            return "未查询到该订单，请确认订单号是否正确。";
        }

        List<OrderItemDetail> items = orderMapper.findOrderItemsByOrderIdAndUserId(order.getId(), userId);
        if (items.isEmpty()) {
            return "该订单暂无商品明细。";
        }

        StringBuilder sb = new StringBuilder("订单 ").append(orderNo).append(" 的商品明细：\n");
        for (OrderItemDetail item : items) {
            sb.append("- ").append(item.getProductName())
                    .append(" x ").append(item.getQuantity())
                    .append("，成交单价: ").append(item.getDealPrice())
                    .append("\n");
        }
        return sb.toString();
    }

    @Tool("根据关键词搜索在售商品")
    public String searchProducts(@P("商品关键词") String keyword) {
        List<Product> products = productMapper.searchByKeyword(keyword);
        if (products.isEmpty()) {
            return "没有找到匹配的在售商品。";
        }

        StringBuilder sb = new StringBuilder("匹配到以下商品：\n");
        for (Product product : products) {
            sb.append("- 商品ID: ").append(product.getId())
                    .append(", 名称: ").append(product.getName())
                    .append(", 分类: ").append(product.getCategory())
                    .append(", 价格: ").append(product.getPrice())
                    .append(", 库存: ").append(product.getStock())
                    .append("\n");
        }
        return sb.toString();
    }

    @Tool("根据商品ID查询商品详情")
    public String queryProductDetail(@P("商品ID") Long productId) {
        Product product = productMapper.findById(productId);
        if (product == null) {
            return "未查询到该商品。";
        }

        return "商品详情：ID=" + product.getId()
                + "，名称=" + product.getName()
                + "，分类=" + product.getCategory()
                + "，价格=" + product.getPrice()
                + "，库存=" + product.getStock()
                + "，状态=" + product.getStatus() + "。";
    }
}
