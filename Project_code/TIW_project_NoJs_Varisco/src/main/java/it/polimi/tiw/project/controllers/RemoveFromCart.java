package it.polimi.tiw.project.controllers;

import it.polimi.tiw.project.beans.CartProduct;
import it.polimi.tiw.project.beans.ShipPolicy;
import it.polimi.tiw.project.beans.SupplierCart;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;

@WebServlet("/RemoveFromCart")
public class RemoveFromCart extends HttpServlet {
    private static final long serialVersionUID = 1L;

    //TODO: controlla correttezza

    public RemoveFromCart() {
        super();
    }

    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int productId;
        int supplierId;
        List<SupplierCart> cart;

        //control that parameters "prodId" and "supId" are int
        try {
            productId = Integer.parseInt(request.getParameter("prodId"));
            supplierId = Integer.parseInt(request.getParameter("supId"));
        } catch (NumberFormatException | NullPointerException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Incorrect param values");
            return;
        }

        //get cart form session
        cart = (List<SupplierCart>) request.getSession().getAttribute("cart");
        if (cart == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Cart not found");
            return;
        }

        //remove product from cart
        Iterator<SupplierCart> iterator = cart.iterator();
        while (((Iterator<?>) iterator).hasNext()) {
            SupplierCart supplierCart = iterator.next();
            if (supplierCart.getSupplier().getId() == supplierId) {
                for (int i = 0; i < supplierCart.getItems().size(); i++) {
                    if (supplierCart.getItems().get(i).getShopProduct().getProduct().getId() == productId) {
                        supplierCart.getItems().remove(i);
                        if (supplierCart.getItems().size() == 0) {
                            iterator.remove();
                        }
                        break;
                    }
                }
            }
        }


        //update total and ship price
        getTotalAndShipPrice(cart);


        //request dispacher to GoToCart page
        String path = "/WEB-INF/cart.jsp";
        RequestDispatcher dispatcher = request.getRequestDispatcher(path);
        dispatcher.forward(request, response);


    }

    private void getTotalAndShipPrice(List<SupplierCart> cart) {
        for (SupplierCart sup : cart) {
            float total = 0;
            int quantity = 0;
            for (CartProduct prod : sup.getItems()) {
                quantity += prod.getAmount();
                int currAmount = prod.getAmount();
                float currPrice = (float) prod.getShopProduct().getSell_price();
                float tempPrice = (currPrice * currAmount);
                total = total + tempPrice;
            }
            sup.setTotal(total);
            if (total >= sup.getSupplier().getFree_ship()) {
                sup.setShip_cost(0);
            } else {
                if (sup.getSupplier().getShipPolicies() == null) {
                    sup.setShip_cost(0);
                    return;
                }
                for (ShipPolicy policy : sup.getSupplier().getShipPolicies()) {
                    if (quantity > policy.getMin() && quantity <= policy.getMax()) {
                        sup.setShip_cost((float) policy.getPrice());
                        break;
                    }
                }
            }
        }
    }

}