package it.polimi.tiw.project.beans;

import java.util.List;

public class ShopProduct {
    Product product;
    Supplier supplier;
    double list_price;
    double sell_price;

    float totalProdPrice;
    int totalProdQuantity;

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

    public double getList_price() {
        return list_price;
    }

    public void setList_price(double list_price) {
        this.list_price = list_price;
    }

    public double getSell_price() {
        return sell_price;
    }

    public void setSell_price(double sell_price) {
        this.sell_price = sell_price;
    }

    public float getTotalProdPrice() {
        return totalProdPrice;
    }

    public void setTotalProdPrice(float totalProdPrice) {
        this.totalProdPrice = totalProdPrice;
    }

    public int getTotalProdQuantity() {
        return totalProdQuantity;
    }

    public void setTotalProdQuantity(int totalProdQuantity) {
        this.totalProdQuantity = totalProdQuantity;
    }
}