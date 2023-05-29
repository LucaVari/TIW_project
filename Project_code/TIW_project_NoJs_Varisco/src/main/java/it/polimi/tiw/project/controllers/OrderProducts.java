package it.polimi.tiw.project.controllers;

import it.polimi.tiw.project.beans.*;
import it.polimi.tiw.project.dao.OrderDAO;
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
        int supplierId;
        List<SupplierCart> cart;

        try {
            supplierId = Integer.parseInt(request.getParameter("supplierId"));
        } catch (NumberFormatException | NullPointerException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Incorrect param values");
            return;
        }

        cart = (List<SupplierCart>) request.getSession().getAttribute("cart");
        if (cart == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "No cart found");
            return;
        }


        //check the supplier id in the cart
        SupplierCart orderCart = null;
        for (SupplierCart supplierCart : cart) {
            if (supplierCart.getSupplier().getId() == supplierId) {
                orderCart = supplierCart;
                //remove the supplier from the cart
                cart.remove(supplierCart);
                break;
            }
        }

        //if the supplier id is not in the cart return an error
        if (orderCart == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Supplier not in the cart");
            return;
        }

        //create order class from orderCart
        Order order = new Order();
        order.setSupplierId(orderCart.getSupplier().getId());
        order.setSupplierName(orderCart.getSupplier().getName());
        order.setTotalPrice(orderCart.getTotal()+orderCart.getShip_cost());

        //get user from session
        User u = (User) request.getSession().getAttribute("user");

        order.setUserId(u.getId());
        order.setAddrCountry(u.getAddr_country());
        order.setAddrCity(u.getAddr_city());
        order.setAddrStreet(u.getAddr_street());
        order.setAddrCap(u.getAddr_cap());

        //get the today date
        java.util.Date today = new java.util.Date();
        order.setDate(new java.sql.Date(today.getTime()));

        //get the list of products from the orderCart
        List<CartProduct> products = orderCart.getItems();

        //create a list of OrderedProducts from the list of CartProducts
        List<OrderedProduct> orderedProducts = new ArrayList<>();
        for (CartProduct cartProduct : products) {
            OrderedProduct product = new OrderedProduct();
            product.setName(cartProduct.getShopProduct().getProduct().getName());
            product.setProductId(cartProduct.getShopProduct().getProduct().getId());
            product.setPrice((float) cartProduct.getShopProduct().getSell_price());
            product.setQuantity(cartProduct.getAmount());
            orderedProducts.add(product);
        }
        order.setProducts(orderedProducts);

        //create order in the database
        OrderDAO orderDAO = new OrderDAO(connection);
        try {
            orderDAO.insertOrderWithProducts(order);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        //forward to the order page
        String path = getServletContext().getContextPath() + "/GoToOrders";
        response.sendRedirect(path);

        /*
        RequestDispatcher dispatcher = request.getRequestDispatcher(path);
        dispatcher.forward(request, response);

         */
    }

}
