package it.polimi.tiw.project.beans;

import it.polimi.tiw.project.dao.SupplierDAO;

public class OrderedProduct{
    private ShopProduct shopProduct;
    int amount;

    public ShopProduct getShopProduct() {
        return shopProduct;
    }

    public void setShopProduct(ShopProduct shopProduct) {
        this.shopProduct = shopProduct;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }
}
