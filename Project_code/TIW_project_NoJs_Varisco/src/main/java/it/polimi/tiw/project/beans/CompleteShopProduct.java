package it.polimi.tiw.project.beans;

import java.util.List;

public class CompleteShopProduct {
    Product product;
    Supplier supplier;
    ShopProduct shopProduct;
    List<ShipPolicy> shipPolicies;

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }

    public ShopProduct getShopProduct() {
        return shopProduct;
    }

    public void setShopProduct(ShopProduct shopProduct) {
        this.shopProduct = shopProduct;
    }

    public List<ShipPolicy> getShipPolicies() {
        return shipPolicies;
    }

    public void setShipPolicies(List<ShipPolicy> shipPolicies) {
        this.shipPolicies = shipPolicies;
    }
}
