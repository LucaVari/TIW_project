package it.polimi.tiw.project.controllers;

import java.io.IOException;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Connection;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.UnavailableException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;


import it.polimi.tiw.project.utils.ConnectionHandler;

import org.apache.commons.lang.StringEscapeUtils;

import it.polimi.tiw.project.dao.UserDAO;
import it.polimi.tiw.project.beans.User;


@WebServlet("/CheckLogin")
public class CheckLogin extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private Connection connection = null;

    public CheckLogin() {
        super();
        // TODO Auto-generated constructor stub
    }

    public void init() throws ServletException {
        connection = ConnectionHandler.getConnection(getServletContext());
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // TODO Auto-generated method stub
        response.getWriter().append("Served at: ").append(request.getContextPath());
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String mail = null;
        String pwd = null;

        try {
            mail = StringEscapeUtils.escapeJava(request.getParameter("mail"));
            pwd = StringEscapeUtils.escapeJava(request.getParameter("password"));
            if(mail == null || pwd == null || mail.isEmpty() || pwd.isEmpty())
                throw new Exception("Missing or empty credential value");

        }catch (Exception e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing parameters");
            return;
        }

        UserDAO usr = new UserDAO(connection);
        User u = null;
        try {
            u = usr.checkCredentials(mail, pwd);
        } catch (SQLException e) {
            // throw new ServletException(e);
            response.sendError(HttpServletResponse.SC_BAD_GATEWAY, "Failure in database credential checking");
            return;
        }
        String path;
        if (u == null) {
            path = "/login.jsp";
            request.setAttribute("errorMsg", "Incorrect username or password");
            RequestDispatcher dispatcher = request.getRequestDispatcher(path);
            dispatcher.forward(request, response);
        } else {
            request.getSession().setAttribute("user", u);
            path = getServletContext().getContextPath() + "/GoToHome";
            response.sendRedirect(path);
        }
    }

    public void destroy() {
        try {
            ConnectionHandler.closeConnection(connection);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
