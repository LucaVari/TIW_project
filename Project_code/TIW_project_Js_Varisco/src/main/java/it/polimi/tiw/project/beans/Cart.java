package it.polimi.tiw.project.beans;

import java.util.List;

public class Cart {
    Supplier supplier;
    List<ShopProduct> products;

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }

    public List<ShopProduct> getProducts() {
        return products;
    }

    public void setProducts(List<ShopProduct> products) {
        this.products = products;
    }
}
