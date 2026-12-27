package com.flyfish.springailearning.service;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class OrderTools {

    private final Map<String, String> ORDERS = Map.of(
            "A001", "已发货，顺丰 SF000001222",
            "A002", "待支付，30分钟后自动取消");

    @Tool(description = "根据订单号查询订单状态和物流信息")
    public String getOrderStatus(@ToolParam(description = "订单号，格式如A001") String orderId) {
        return ORDERS.getOrDefault(orderId, "订单号不存在！");
    }
}
