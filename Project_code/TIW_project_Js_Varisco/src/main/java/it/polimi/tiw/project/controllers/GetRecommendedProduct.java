package it.polimi.tiw.project.controllers;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import it.polimi.tiw.project.beans.ShopProduct;
import it.polimi.tiw.project.dao.ShopProductDAO;
import it.polimi.tiw.project.utils.ConnectionHandler;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


@WebServlet("/GetRecommendedProduct")
public class GetRecommendedProduct extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private Connection connection = null;


    public GetRecommendedProduct() {
        super();
    }

    public void init() throws ServletException {
        connection = ConnectionHandler.getConnection(getServletContext());
    }

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        List<Integer> lastSeenProductsId = new ArrayList<>();


        //get cookie and turn it into a list
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (int i = 0; i < cookies.length; i++) {
                Cookie c = cookies[i];
                String name = c.getName();
                String value = c.getValue();
                if (name.equals("last_seen_products_id")) {
                    String[] values = value.split("-");
                    for (int j = 0; j < values.length; j++) {
                        lastSeenProductsId.add(Integer.parseInt(values[j]));
                    }
                }
            }
        }


        //fill a product list by getting the products from the db
        List<ShopProduct> showCaseProducts = new ArrayList<>();

        //for every shop product in the list, get the product from the db
        ShopProductDAO shopProductDAO = new ShopProductDAO(connection);
        for (int i = 0; i < lastSeenProductsId.size(); i++) {
            try {
                ShopProduct shopProduct = shopProductDAO.getShopProductByIdMinSellPrice(lastSeenProductsId.get(i));
                showCaseProducts.add(shopProduct);
            } catch (SQLException e) {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().println("Internal server error, retry later");
                return;
            }
        }



        //complete the list with product from getShopProductsOrderByDiscount
        if (showCaseProducts.size() < 5) {
            //get default category from context param
            String defaultCategory = getServletContext().getInitParameter("defaultCategory");
            try {
                List<ShopProduct> shopProducts = shopProductDAO.getShopProductsOrderByDiscount(defaultCategory);
                for (int i = 0; i < shopProducts.size(); i++) {
                    if (!lastSeenProductsId.contains(shopProducts.get(i).getProduct().getId())) {
                        showCaseProducts.add(shopProducts.get(i));
                    }
                    if (showCaseProducts.size() == 5) {
                        break;
                    }
                }
            } catch (SQLException e) {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().println("Internal server error, retry later");
                return;
            }
        }

        response.setStatus(HttpServletResponse.SC_OK);

        Gson gson = new GsonBuilder().create();
        String json = gson.toJson(showCaseProducts);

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