package it.polimi.tiw.project.controllers;

import it.polimi.tiw.project.beans.Product;
import it.polimi.tiw.project.dao.ProcuctDAO;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.UnavailableException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/FindResults")
public class FindResults extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private Connection connection = null;

    public FindResults() {
        super();
    }

    public void init() throws UnavailableException {
        try {
            ServletContext context = getServletContext();
            String driver = context.getInitParameter("dbDriver");
            String url = context.getInitParameter("dbUrl");
            String user = context.getInitParameter("dbUser");
            String password = context.getInitParameter("dbPassword");
            Class.forName(driver);
            connection = DriverManager.getConnection(url, user, password);

        } catch (ClassNotFoundException e) {
            throw new UnavailableException("Can't load database driver");
        } catch (SQLException e) {
            throw new UnavailableException("Couldn't get db connection");
        }
    }

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        String keyWords = request.getParameter("keyWords");

        //TODO: non riesco a gestire meglio il metodo? IDEA: prova a far visualizzare l'errore in home
        if(keyWords == null || keyWords.isEmpty()){
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing parameters");
            return;
        }

        ProcuctDAO prd = new ProcuctDAO(connection);
        List<Product> products = null;
        try{
            products = prd.getProductsByKeyWords(keyWords);
        } catch (SQLException e){
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Not possible to recover products");
            return;
        }
        String path = "/WEB-INF/results.jsp";
        request.setAttribute("procucts", products);
        RequestDispatcher dispatcher = request.getRequestDispatcher(path);
        dispatcher.forward(request, response);
    }

    public void destroy() {
        try {
            if (connection != null) {
                connection.close();
            }
        } catch (SQLException sqle) {
        }
    }
}
