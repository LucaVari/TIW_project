package it.polimi.tiw.project.controllers;


import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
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
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println("Wrong input");
            return;
        }


        ShopProductDAO spPdr = new ShopProductDAO(connection);
        List<ShopProduct> resultList = new ArrayList<>();

        try{
            resultList = spPdr.getShopProductsByKeyWordsOrderByMinSellPrice(keyWords);
        } catch (SQLException e){
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println("Not possible to recover shop product, please try again later");
            return;
        }

        //check if products is empty
        if(resultList == null || resultList.isEmpty()){
            response.setStatus(HttpServletResponse.SC_NO_CONTENT);
            response.getWriter().println("Not possible to recover shop product");
            return;
        }




        Gson gson = new GsonBuilder().create();

        String json = gson.toJson(resultList);

        response.setStatus(HttpServletResponse.SC_OK);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(json);

    }

    public void destroy() {
        try {
            ConnectionHandler.closeConnection(connection);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}