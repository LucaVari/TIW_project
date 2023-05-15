package it.polimi.tiw.project.controllers;

import it.polimi.tiw.project.beans.*;
import it.polimi.tiw.project.dao.ShopProductDAO;
import it.polimi.tiw.project.dao.SupplierDAO;
import it.polimi.tiw.project.utils.ConnectionHandler;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/GoToCart")
public class GoToCart extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private Connection connection = null;

    public GoToCart() {
        super();
    }

    public void init() throws ServletException {
        connection = ConnectionHandler.getConnection(getServletContext());

    }

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        List<SupplierCart> cart = new ArrayList<>();
        String cartCookie = null;

        //check cookie and get cart value
        if (request.getCookies() != null) {
            for (int i = 0; i < request.getCookies().length; i++) {
                if (request.getCookies()[i].getName().equals("cart")) {
                    cartCookie = request.getCookies()[i].getValue();
                }
            }
        }

        //if cart cookie is null or empty, foward to cart page
        if (cartCookie == null || cartCookie.equals("")) {
            request.getRequestDispatcher("/WEB-INF/cart.jsp").forward(request, response);
            return;
        }

        ShopProductDAO shPdr = new ShopProductDAO(connection);
        SupplierDAO sup = new SupplierDAO(connection);

        //if cart cookie is not null, get cart value
        String[] CartString = cartCookie.split("_");

        //for each supplier, get cart value
        for (int i = 0; i < CartString.length; i++) {
            String[] cartValue = CartString[i].split("-");
            int sup_id = Integer.parseInt(cartValue[0]);
            SupplierCart supplierCart = new SupplierCart();
            Supplier supplier = new Supplier();
            try {
                supplier = sup.getSupplierById(sup_id);
            } catch (SQLException e) {
                response.sendError(HttpServletResponse.SC_BAD_GATEWAY, "Failure in supplier retrieval");
            }
            supplierCart.setSupplier(supplier);
            List<OrderedProduct> products = new ArrayList<>();
            for (int j = 1; j < cartValue.length; j += 2) {
                OrderedProduct product = new OrderedProduct();
                ShopProduct shopProduct = new ShopProduct();
                product.setAmount(Integer.parseInt(cartValue[j + 1]));
                shopProduct = shPdr.getShopProductById(Integer.parseInt(cartValue[j]), sup_id);
                product.setShopProduct(shopProduct);
                products.add(product);
            }
            supplierCart.setItems(products);
            cart.add(supplierCart);
        }

        getTotalAndShipPrice(cart);

        request.setAttribute("cart", cart);
        String path = "/WEB-INF/cart.jsp";
        RequestDispatcher dispatcher = request.getRequestDispatcher(path);
        dispatcher.forward(request, response);
    }

    public void destroy() {
        try {
            ConnectionHandler.closeConnection(connection);
        } catch (SQLException ignored) {
        }
    }


    private void getTotalAndShipPrice(List<SupplierCart> cart) {
        for (SupplierCart sup : cart) {
            float total = 0;
            int quantity = 0;
            for (OrderedProduct prod : sup.getItems()) {
                quantity += prod.getAmount();
                int currAmount = prod.getAmount();
                float currPrice = (float)prod.getShopProduct().getSell_price();
                float tempPrice = (currPrice*currAmount);
                total = total + tempPrice;
            }
            sup.setTotal(total);
            if (total >= sup.getSupplier().getFree_ship()) {
                sup.setShip_cost(0);
            } else {
                for (ShipPolicy policy : sup.getSupplier().getShipPolicies()) {
                    //todo: what if is null
                    if (quantity > policy.getMin() && quantity <= policy.getMax()) {
                        sup.setShip_cost((float)policy.getPrice());
                        break;
                    }

                }
            }
        }
    }
}
