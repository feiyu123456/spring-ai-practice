package com.flyfish.springaimcpserver;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class McpOrderTools {

    private final Map<String, String> ORDERS = Map.of(
            "A003", "运输中，顺丰 SF000001222，后天送达！",
            "A004", "已完成，7天可支持无理由退货，后续可查询订单详情");

    @McpTool(description = "根据订单号查询订单信息")
    public String getOrderInfo(@ToolParam(description = "订单号，格式如A001") String orderId) {
        return ORDERS.getOrDefault(orderId, "订单号不存在！");
    }
}
