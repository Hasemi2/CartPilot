package com.cartpilot.agent.tool;

import com.cartpilot.cart.application.CartService;
import com.cartpilot.cart.application.CartResult;
import com.cartpilot.catalog.application.ProductDetailResult;
import com.cartpilot.catalog.application.ProductDetailService;
import com.cartpilot.catalog.application.ProductSearchResult;
import com.cartpilot.catalog.application.ProductSearchService;
import com.cartpilot.inventory.application.InventoryAvailabilityResult;
import com.cartpilot.inventory.application.InventoryAvailabilityService;
import com.cartpilot.order.application.OrderQuoteResult;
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
            description = "판매 중인 상품을 이름과 설명으로 검색한다.",
            annotations = @McpTool.McpAnnotations(
                    readOnlyHint = true,
                    destructiveHint = false,
                    idempotentHint = true,
                    openWorldHint = false
            )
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
            description = "요청한 상품 수량을 현재 구매할 수 있는지 확인한다.",
            annotations = @McpTool.McpAnnotations(
                    readOnlyHint = true,
                    destructiveHint = false,
                    idempotentHint = true,
                    openWorldHint = false
            )
    )
    public InventoryAvailabilityResult checkStock(
            @McpToolParam(description = "재고를 확인할 상품 ID") UUID productId,
            @McpToolParam(description = "확인할 수량. 1 이상 100 이하") int quantity) {

        return inventoryAvailabilityService.check(productId, quantity);
    }

    @McpTool(
            name = "getProductDetails",
            description = "판매 중인 상품 한 개의 상세 정보와 현재 가격을 조회한다.",
            annotations = @McpTool.McpAnnotations(
                    readOnlyHint = true,
                    destructiveHint = false,
                    idempotentHint = true,
                    openWorldHint = false
            )
    )
    public ProductDetailResult getProductDetails(
            @McpToolParam(description = "조회할 상품 ID") UUID productId) {

        return productDetailService.getPublishedProduct(productId);
    }

    @McpTool(
            name = "getCart",
            description = "현재 사용자의 장바구니 상품과 수량 및 현재 가격을 조회한다.",
            annotations = @McpTool.McpAnnotations(
                    readOnlyHint = true,
                    destructiveHint = false,
                    idempotentHint = true,
                    openWorldHint = false
            )
    )
    public CartResult getCart() {
        return cartService.getMyCart();
    }

    @McpTool(
            name = "getOrderQuote",
            description = "현재 사용자의 장바구니를 현재 가격과 재고로 다시 검증해 주문 견적을 계산한다. 주문 생성이나 재고 예약은 수행하지 않는다.",
            annotations = @McpTool.McpAnnotations(
                    readOnlyHint = true,
                    destructiveHint = false,
                    idempotentHint = true,
                    openWorldHint = false
            )
    )
    public OrderQuoteResult getOrderQuote() {
        return orderQuoteService.createForCurrentUser();
    }
}
