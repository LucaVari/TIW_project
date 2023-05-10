package it.polimi.tiw.project.controllers;

import it.polimi.tiw.project.beans.CompleteShopProduct;
import it.polimi.tiw.project.beans.Product;
import it.polimi.tiw.project.beans.ShipPolicy;
import it.polimi.tiw.project.beans.ShopProduct;
import it.polimi.tiw.project.dao.ProcuctDAO;
import it.polimi.tiw.project.dao.ShipPolicyDAO;
import it.polimi.tiw.project.dao.ShopProductDAO;
import it.polimi.tiw.project.dao.SupplierDAO;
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
            //TODO: è corretto riutilizzare goToHome per ricaricare i cookie della pagina?

            request.setAttribute("errorMsg", "Insert something");
            GoToHome goToHome = new GoToHome();
            goToHome.doGet(request, response);
            return;
            /*
            String path = "/WEB-INF/home.jsp";
            RequestDispatcher dispatcher = request.getRequestDispatcher(path);
            dispatcher.forward(request, response);
            return;

             */
        }

        ProcuctDAO prd = new ProcuctDAO(connection);
        List<Product> products = null;
        try{
            products = prd.getProductsByKeyWordsOrderByMinSellPrice(keyWords);
        } catch (SQLException e){
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Not possible to recover products");
            return;
        }

        //check if products is empty
        if(products == null || products.isEmpty()){
            request.setAttribute("errorMsg", "no products found, try with another keyword");
            /*
            String path = "/WEB-INF/home.jsp";
            RequestDispatcher dispatcher = request.getRequestDispatcher(path);
            dispatcher.forward(request, response);
             */

            //go to home page //TODO: è corretto riutilizzare goToHome per ricaricare i cookie della pagina?
            GoToHome goToHome = new GoToHome();
            goToHome.doGet(request, response);
            return;
        }


        ShopProductDAO spPdr = new ShopProductDAO(connection);
        SupplierDAO sup = new SupplierDAO(connection);
        ShipPolicyDAO shPol = new ShipPolicyDAO(connection);
        List<CompleteShopProduct> resultList = new ArrayList<>();
        ShopProduct shopProduct = null;
        CompleteShopProduct completeShopProduct = null;
        List<ShipPolicy> shipPolicies = null;
        for (Product p : products) {
            try {

                shopProduct = spPdr.getCheapestProductByProductId(p.getId());
                completeShopProduct = new CompleteShopProduct();
                completeShopProduct.setProduct(p);
                completeShopProduct.setShopProduct(shopProduct);
                completeShopProduct.setSupplier(sup.getSupplierById(shopProduct.getSupplier_id()));
                completeShopProduct.setShipPolicies(shPol.getShipPoliciesBySuppId(shopProduct.getSupplier_id()));

                resultList.add(completeShopProduct);
            } catch (SQLException e) {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Not possible to recover shop products");
                return;
            }

        }

        String path = "/WEB-INF/results.jsp";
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
