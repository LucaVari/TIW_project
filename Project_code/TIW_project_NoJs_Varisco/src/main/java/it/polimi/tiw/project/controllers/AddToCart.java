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

@WebServlet("/AddToCart")
public class AddToCart extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private Connection connection = null;


    public AddToCart() {
        super();
    }

    public void init() throws ServletException {
        connection = ConnectionHandler.getConnection(getServletContext());

    }

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int productId;
        int supplierId;
        int quantity;
        List<SupplierCart> cart;


        try {
            productId = Integer.parseInt(request.getParameter("product_id"));
            supplierId = Integer.parseInt(request.getParameter("supplier_id"));
            quantity = Integer.parseInt(request.getParameter("quantity"));
        } catch (NumberFormatException | NullPointerException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Incorrect param values");
            return;
        }

        //check if the quantity is valid
        if (quantity <= 0) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Incorrect param values");
            return;
        }

        SupplierDAO sup = new SupplierDAO(connection);
        ShopProductDAO shPdr = new ShopProductDAO(connection);

        cart = (List<SupplierCart>) request.getSession().getAttribute("cart");
        if (cart == null) {
            cart = new ArrayList<>();
            SupplierCart supplierCart = new SupplierCart();
            Supplier supplier = new Supplier();
            try {
                supplier = sup.getSupplierById(supplierId);
            } catch (SQLException e) {
                response.sendError(HttpServletResponse.SC_BAD_GATEWAY, "Failure in supplier retrieval");
            }
            supplierCart.setSupplier(supplier);
            CartProduct product = new CartProduct();
            ShopProduct shopProduct = new ShopProduct();
            product.setAmount(quantity);
            shopProduct = shPdr.getShopProductById(productId, supplierId);
            product.setShopProduct(shopProduct);

            List<CartProduct> products = new ArrayList<>();
            products.add(product);
            supplierCart.setItems(products);

            cart.add(supplierCart);
        } else {
            //check if the supplier is already in the cart list
            boolean found = false;
            for (SupplierCart supplierCart : cart) {
                if (supplierCart.getSupplier().getId() == supplierId) {
                    found = true;
                    //check if the product is already in the supplier cart
                    boolean foundProduct = false;
                    for (CartProduct product : supplierCart.getItems()) {
                        if (product.getShopProduct().getProduct().getId() == productId) {
                            foundProduct = true;
                            product.setAmount(product.getAmount() + quantity);
                        }
                    }
                    if (!foundProduct) {
                        CartProduct product = new CartProduct();
                        ShopProduct shopProduct = new ShopProduct();
                        product.setAmount(quantity);
                        shopProduct = shPdr.getShopProductById(productId, supplierId);
                        product.setShopProduct(shopProduct);
                        supplierCart.getItems().add(product);
                    }
                }
            }
            if (!found) {
                SupplierCart supplierCart = new SupplierCart();
                Supplier supplier = new Supplier();
                try {
                    supplier = sup.getSupplierById(supplierId);
                } catch (SQLException e) {
                    response.sendError(HttpServletResponse.SC_BAD_GATEWAY, "Failure in supplier retrieval");
                }
                supplierCart.setSupplier(supplier);
                CartProduct product = new CartProduct();
                ShopProduct shopProduct = new ShopProduct();
                product.setAmount(quantity);
                shopProduct = shPdr.getShopProductById(productId, supplierId);
                product.setShopProduct(shopProduct);

                List<CartProduct> products = new ArrayList<>();
                products.add(product);
                supplierCart.setItems(products);

                cart.add(supplierCart);
            }
        }

        getTotalAndShipPrice(cart);
        request.getSession().setAttribute("cart", cart);


        //request dispacher to cart page
        String path = "/WEB-INF/cart.jsp";
        /*
        RequestDispatcher dispatcher = request.getRequestDispatcher(path);
        dispatcher.forward(request, response);
         */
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
                } else {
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


}