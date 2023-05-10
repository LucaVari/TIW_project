package it.polimi.tiw.project.controllers;

import it.polimi.tiw.project.utils.ConnectionHandler;


import javax.servlet.RequestDispatcher;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.UnavailableException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


@WebServlet("/GoToHome")
public class GoToHome extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private Connection connection = null;


    public GoToHome() {
        super();
    }

    public void init() throws ServletException {
        connection = ConnectionHandler.getConnection(getServletContext());
    }

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        List<Integer> lastSeenProducts = new ArrayList<>();


        //get cookie and turn it into a list
        Cookie[] cookies = request.getCookies();
        for (int i = 0; i < cookies.length; i++) {
            Cookie c = cookies[i];
            String name = c.getName();
            String value = c.getValue();
            if (name.equals("last_seen_product")) {
                String[] values = value.split("-");
                for (int j = 0; j < values.length; j++) {
                    lastSeenProducts.add(Integer.parseInt(values[j]));
                }
            }
        }


        /*
        while (lastSeenProducts.size() < 5) {
            //todo: prendi prodotto scontato
        }

         */

        request.setAttribute("lastSeenProducts", lastSeenProducts);
        String path = "/WEB-INF/home.jsp";
        RequestDispatcher dispatcher = request.getRequestDispatcher(path);
        dispatcher.forward(request, response);
    }


    public void destroy() {
        try {
            ConnectionHandler.closeConnection(connection);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
