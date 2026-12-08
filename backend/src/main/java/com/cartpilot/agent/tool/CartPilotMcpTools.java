package com.cartpilot.agent.tool;

import com.cartpilot.cart.application.CartService;
import com.cartpilot.catalog.application.ProductDetailService;
import com.cartpilot.catalog.application.ProductSearchResult;
import com.cartpilot.catalog.application.ProductSearchService;
import com.cartpilot.inventory.application.InventoryAvailabilityResult;
import com.cartpilot.inventory.application.InventoryAvailabilityService;
import com.cartpilot.order.application.OrderQuoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CartPilotMcpTools {

    private final ProductSearchService productSearchService;
    private final ProductDetailService productDetailService;
    private final InventoryAvailabilityService inventoryAvailabilityService;
    private final CartService cartService;
    private final OrderQuoteService orderQuoteService;

    @McpTool(
            name = "searchProducts",
            description = "판매 중인 상품을 이름과 설명으로 검색한다."
    )
    public List<ProductSearchResult> searchProducts(
            @McpToolParam(
                    description = "상품 검색어",
                    required = true
            )
            String query) {

        return productSearchService.search(query, null);
    }

    @McpTool(
            name = "checkStock",
            description = "요청한 상품 수량을 현재 구매할 수 있는지 확인한다."
    )
    public InventoryAvailabilityResult checkStock(
            @McpToolParam(description = "상품 ID") UUID productId,
            @McpToolParam(description = "확인할 수량") int quantity) {

        return inventoryAvailabilityService.check(productId, quantity);
    }
}
