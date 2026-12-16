package com.hero.inventoryagent.product;

public record StockResult(boolean found, String sku, String name,
                          Integer stock, Integer minStock, String message) {
}
