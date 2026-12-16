package com.hero.inventoryagent.product;

import java.util.List;

public record ProductList(int total, List<ProductSummary> products) {
    public static ProductList of(List<Product> products) {
        List<ProductSummary> items = products.stream().map(ProductSummary::from).toList();
        return new ProductList(items.size(), items);
    }
}
