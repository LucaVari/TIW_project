package it.polimi.tiw.project.controllers;

import it.polimi.tiw.project.beans.Order;
import it.polimi.tiw.project.beans.User;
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
import java.util.List;

@WebServlet("/GoToOrders")
public class GoToOrders extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private Connection connection = null;


    public GoToOrders() {
        super();
    }

    public void init() throws ServletException {
        connection = ConnectionHandler.getConnection(getServletContext());
    }

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User u = (User) request.getSession().getAttribute("user");
        List<Order> orders;

        //get orders from db
        OrderDAO orderDAO = new OrderDAO(connection);
        try {
            orders = orderDAO.findOrdersByUser(u.getId());
        } catch (SQLException e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Not possible to recover orders");
            return;
        }

        //set orders as attribute
        request.setAttribute("orders", orders);

        //redirect to order.jsp
        String path = "/WEB-INF/order.jsp";
        RequestDispatcher dispatcher = request.getRequestDispatcher(path);
        dispatcher.forward(request, response);
    }

    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doGet(request, response);
    }

}
