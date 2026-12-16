package com.hero.inventoryagent.product;

public record ProductSummary(String sku, String name, int stock, int minStock) {
    public static ProductSummary from(Product p) {
        return new ProductSummary(p.sku(), p.name(), p.stock(), p.minStock());
    }
}
