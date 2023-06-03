package it.polimi.tiw.project.beans;

import java.util.List;

public class Supplier {
    int id;
    String name;
    int rating;
    Double free_ship;
    List<ShipPolicy> shipPolicies;

    public List<ShipPolicy> getShipPolicies() {
        return shipPolicies;
    }

    public void setShipPolicies(List<ShipPolicy> shipPolicies) {
        this.shipPolicies = shipPolicies;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public Double getFree_ship() {
        return free_ship;
    }

    public void setFree_ship(Double free_ship) {
        this.free_ship = free_ship;
    }
}