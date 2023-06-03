package it.polimi.tiw.project.controllers;


import it.polimi.tiw.project.beans.ShopProduct;
import it.polimi.tiw.project.dao.ShopProductDAO;
import it.polimi.tiw.project.utils.ConnectionHandler;
import org.apache.commons.lang.StringEscapeUtils;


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
import java.util.ArrayList;
import java.util.List;

@WebServlet("/FindResults")
public class FindResults extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private Connection connection = null;


    public FindResults() {
        super();
    }

    public void init() throws UnavailableException {
        connection = ConnectionHandler.getConnection(getServletContext());

    }

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        String keyWords = null;


        try {
            keyWords = StringEscapeUtils.escapeJava(request.getParameter("keyWords"));
            if(keyWords == null || keyWords.isEmpty())
                throw new Exception("Write something");
        }catch (Exception e) {
            String path = "/GoToHome";
            request.setAttribute("errorMsg", "write something");
            RequestDispatcher dispatcher = request.getRequestDispatcher(path);
            dispatcher.forward(request, response);
            return;
        }


        ShopProductDAO spPdr = new ShopProductDAO(connection);
        List<ShopProduct> resultList = new ArrayList<>();

        try{
            resultList = spPdr.getShopProductsByKeyWordsOrderByMinSellPrice(keyWords);
        } catch (SQLException e){
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Not possible to recover products");
            return;
        }

        //check if products is empty
        if(resultList == null || resultList.isEmpty()){
            String path = "/GoToHome";
            request.setAttribute("errorMsg", "no products found");
            RequestDispatcher dispatcher = request.getRequestDispatcher(path);
            dispatcher.forward(request, response);
            return;
        }


        String path = "/WEB-INF/result.jsp";
        request.setAttribute("keyWords", keyWords);
        request.setAttribute("resultList", resultList);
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