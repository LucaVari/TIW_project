package it.polimi.tiw.project.controllers;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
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
import java.util.List;

@WebServlet("/GetOrders")
public class GetOrders extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private Connection connection = null;


    public GetOrders() {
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
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("Not possible to recover orders");
            return;
        }

        if (orders == null) {
            response.setStatus(HttpServletResponse.SC_NO_CONTENT);
            response.getWriter().println("No order found");
            return;
        }

        Gson gson = new GsonBuilder().create();

        String json = gson.toJson(orders);

        response.setStatus(HttpServletResponse.SC_OK);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(json);
    }

    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doGet(request, response);
    }

}
