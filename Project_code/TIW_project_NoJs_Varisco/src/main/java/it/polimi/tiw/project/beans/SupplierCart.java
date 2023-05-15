package it.polimi.tiw.project.beans;

import java.util.List;

public class SupplierCart {
    Supplier supplier;
    List<OrderedProduct> items;
    float total;
    float ship_cost;

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(Supplier suppliers) {
        this.supplier = suppliers;
    }

    public List<OrderedProduct> getItems() {
        return items;
    }

    public void setItems(List<OrderedProduct> items) {
        this.items = items;
    }

    public float getShip_cost() {
        return ship_cost;
    }

    public void setShip_cost(float ship_cost) {
        this.ship_cost = ship_cost;
    }

    public float getTotal() {
        return total;
    }

    public void setTotal(float total) {
        this.total = total;
    }
}
