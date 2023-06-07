package it.polimi.tiw.project.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.tiw.project.beans.*;
import it.polimi.tiw.project.dao.OrderDAO;
import it.polimi.tiw.project.dao.ShopProductDAO;
import it.polimi.tiw.project.dao.SupplierDAO;
import it.polimi.tiw.project.utils.ConnectionHandler;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/OrderProducts")
public class OrderProducts extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private Connection connection = null;


    public OrderProducts() {
        super();
    }

    public void init() throws ServletException {
        connection = ConnectionHandler.getConnection(getServletContext());
    }

    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Cart cart;
        String cartString;

        try {
            cartString = request.getParameter("cart");

            //convert the string to a cart object
            ObjectMapper objectMapper = new ObjectMapper();
            cart = objectMapper.readValue(cartString, Cart.class);

        } catch (IOException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Incorrect param values");
            return;
        }

        //control if the cart info are correct
        if (cart == null || cart.getSupplier() == null || cart.getProducts() == null || cart.getProducts().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Incorrect param values");
            return;
        }


        //check if the information correspond to database info
        ShopProductDAO shopProductDAO = new ShopProductDAO(connection);
        List<ShopProduct> shopProducts = new ArrayList<>();
        for (ShopProduct cartProduct : cart.getProducts()) {
            try {
                shopProducts.add(shopProductDAO.getShopProductById(cartProduct.getProduct().getId(), cart.getSupplier().getId()));
            } catch (SQLException e) {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Not possible to recover shop products");
                return;
            }
        }
        for (ShopProduct shopProduct : shopProducts) {
            if (shopProduct.getSell_price() != cart.getProducts().get(shopProducts.indexOf(shopProduct)).getSell_price()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().println("Data in the cart aren't correct, try to log out and log in again");
                return;
            }
        }

        Order order = new Order();
        order.setSupplierId(cart.getSupplier().getId());
        order.setSupplierName(cart.getSupplier().getName());

        order.setTotalPrice(getTotalPrice(cart));
        if (order.getTotalPrice() == -1) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("Not possible to recover supplier");
            return;
        }


        User u = (User) request.getSession().getAttribute("user");
        order.setUserId(u.getId());
        order.setAddrCountry(u.getAddr_country());
        order.setAddrCity(u.getAddr_city());
        order.setAddrStreet(u.getAddr_street());
        order.setAddrCap(u.getAddr_cap());

        java.util.Date today = new java.util.Date();
        order.setDate(new java.sql.Date(today.getTime()));

        List<OrderedProduct> products = new ArrayList<>();
        for (ShopProduct cartProduct : cart.getProducts()) {
            OrderedProduct product = new OrderedProduct();
            product.setName(cartProduct.getProduct().getName());
            product.setProductId(cartProduct.getProduct().getId());
            product.setPrice((float) cartProduct.getSell_price());
            product.setQuantity(cartProduct.getQuantity());
            products.add(product);
        }
        order.setProducts(products);

        OrderDAO orderDAO = new OrderDAO(connection);
        try {
            orderDAO.insertOrderWithProducts(order);
        } catch (SQLException e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("Not possible to insert order");
            return;
        }

        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
    }

    private float getTotalPrice(Cart cart) {
        float total = 0;
        int quantity = 0;
        for (ShopProduct prod : cart.getProducts()) {
            quantity += prod.getQuantity();
            int currAmount = prod.getQuantity();
            float currPrice = (float) prod.getSell_price();
            float tempPrice = (currPrice * currAmount);
            total = total + tempPrice;
        }
        //get supplier from the database and find the right ship price
        SupplierDAO supplierDAO = new SupplierDAO(connection);
        Supplier supplier;
        try {
            supplier = supplierDAO.getSupplierById(cart.getSupplier().getId());
        } catch (SQLException e) {
            return -1;
        }
        if (total >= supplier.getFree_ship()) {
            return total;
        } else {
            //find the right ship policy based on the quantity
            if(supplier.getShipPolicies() == null){
                return total;
            }

            for (ShipPolicy policy : supplier.getShipPolicies()) {
                if (policy.getMax() == 0 && quantity >= policy.getMin()) {
                    return (float) (total + policy.getPrice());
                } else if (quantity >= policy.getMin() && quantity <= policy.getMax()) {
                    return (float) (total + policy.getPrice());
                }
            }
        }

        return total;
    }

}
