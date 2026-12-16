package com.hero.inventoryagent.mcp;

import com.hero.inventoryagent.product.ProductList;
import com.hero.inventoryagent.product.ProductService;
import com.hero.inventoryagent.product.StockResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
public class InventoryMcpTools {

    private static final Logger log = LoggerFactory.getLogger(InventoryMcpTools.class);

    private final ProductService productService;

    public InventoryMcpTools(ProductService productService) {
        this.productService = productService;
    }

    @McpTool(name = "get_stock", description = """
            Get the current stock and minimum stock of ONE product by its exact SKU.
            SKUs are uppercase codes with letters, digits and hyphens, for example SKU-1234, HS-200, HDMI-1M or PAPER-A4.
            If the product does not exist, the result has found=false and a message.""")
    public StockResult getStock(
            @McpToolParam(description = "Exact product SKU, for example HDMI-1M", required = true) String sku) {
        log.info("MCP server get_stock(sku={})", sku);
        return productService.findBySku(sku)
                .map(p -> new StockResult(true, p.sku(), p.name(), p.stock(), p.minStock(), null))
                .orElseGet(() -> new StockResult(false, sku, null, null, null,
                        "No product found with SKU " + sku));
    }

    @McpTool(name = "search_products", description = """
            Search products by name or partial SKU. Product names are in English.
            Returns at most 5 matches with SKU, name, stock and minimum stock, best matches first.""")
    public ProductList searchProducts(
            @McpToolParam(description = "One or two English keywords, for example 'hdmi' or 'monitor 27'", required = true) String query) {
        ProductList result = ProductList.of(productService.search(query));
        log.info("MCP server search_products(query={}) -> {} results", query, result.total());
        return result;
    }

    @McpTool(name = "list_products_below_minimum", description = """
            List ALL products whose stock is below their minimum stock level, ordered by the largest shortfall first.""")
    public ProductList listProductsBelowMinimum() {
        ProductList result = ProductList.of(productService.findBelowMinimum());
        log.info("MCP server list_products_below_minimum() -> {} results", result.total());
        return result;
    }
}