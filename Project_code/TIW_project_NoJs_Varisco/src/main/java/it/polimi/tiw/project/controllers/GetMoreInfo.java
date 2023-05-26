package it.polimi.tiw.project.controllers;

import it.polimi.tiw.project.beans.*;
import it.polimi.tiw.project.dao.ProductDAO;
import it.polimi.tiw.project.dao.ShopProductDAO;
import it.polimi.tiw.project.dao.SupplierDAO;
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

@WebServlet("/GetMoreInfo")
public class GetMoreInfo extends HttpServlet {

    //TODO: prendi il cookie per trovare n prodotti gia presi
    private static final long serialVersionUID = 1L;
    private Connection connection = null;

    public GetMoreInfo() {
        super();
    }

    @Override
    public void init() throws ServletException {
        connection = ConnectionHandler.getConnection(getServletContext());
    }


    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int productId;
        String value = null;


        try {
            productId = Integer.parseInt(request.getParameter("productId"));
        } catch (NumberFormatException | NullPointerException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Incorrect param values");
            return;
        }


        setAsSeen(request, response, productId);

        ProductDAO pdr = new ProductDAO(connection);
        Product specificProduct;
        try {
            specificProduct = pdr.getProductById(productId);
        } catch (SQLException e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Not possible to recover product");
            return;
        }

        ShopProductDAO spPdr = new ShopProductDAO(connection);
        List<ShopProduct> supplierList;


        try {
            supplierList = spPdr.getAllSupplier(productId);
        } catch (SQLException e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Not possible to recover shop products");
            return;
        }

        this.findTotalAndPrice(request, response, supplierList);
        request.setAttribute("supplierList", supplierList);
        request.setAttribute("specificProduct", specificProduct);


        String keyWord = request.getParameter("keyWords");
        String path = null;

        //check if keyWord attribute is null
        if (keyWord == null || keyWord.equals("")) {
            path = "/WEB-INF/result.jsp";

        } else {
            path = "/FindResults";
            request.setAttribute("keyWords", keyWord);
        }

        RequestDispatcher dispatcher = request.getRequestDispatcher(path);
        dispatcher.forward(request, response);


    }

    private void setAsSeen(HttpServletRequest request, HttpServletResponse response, int productId) {
        String value;
        List<Integer> lastSeenProducts = new ArrayList<>();
        //TODO: distinguere tra i vari utenti

        Cookie[] cookies = request.getCookies();
        Cookie c = null;
        for (int i = 0; i < cookies.length; i++) {
            String name = cookies[i].getName();
            value = cookies[i].getValue();
            if (name.equals("last_seen_products_id")) {
                String[] values = value.split("-");
                c = cookies[i];
                for (int j = 0; j < values.length; j++) {
                    lastSeenProducts.add(Integer.parseInt(values[j]));
                }
                break;
            }
        }

        //Controlla se il prodotto è già presente, nel caso lo rimuovo e lo aggiungo in testa
        if (lastSeenProducts.contains(productId)) {
            lastSeenProducts.remove(lastSeenProducts.indexOf(productId));
            lastSeenProducts.add(0, productId);
        } else if (lastSeenProducts.size() < 5) {
            lastSeenProducts.add(0, productId);
        } else {
            lastSeenProducts.remove(4);
            lastSeenProducts.add(0, productId);
        }
        //convert to string adding a comma between each element
        value = String.join("-", lastSeenProducts.stream().map(Object::toString).toArray(String[]::new));

        if (c != null) {
            c.setValue(value);
        } else {
            c = new Cookie("last_seen_products_id", value);
        }
        c.setMaxAge(5 * 24 * 60 * 60);
        response.addCookie(c);
    }

    public void destroy() {
        try {
            ConnectionHandler.closeConnection(connection);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void findTotalAndPrice(HttpServletRequest request, HttpServletResponse response, List<ShopProduct> supplierList) {
        List<SupplierCart> cart = (List<SupplierCart>) request.getSession().getAttribute("cart");
        if (cart == null) {
            //for each supplier in the list set price to 0
            for (ShopProduct sp : supplierList) {
                sp.setTotalProdQuantity(0);
                sp.setTotalProdPrice(0);
            }
            return;
        }
        for (ShopProduct sp : supplierList) {
            int totalProduuct = 0;
            float totalPrice = 0;
            boolean found = false;
            for (SupplierCart sc : cart) {
                if (sc.getSupplier().getId() == sp.getSupplier().getId()) {
                    for (CartProduct p : sc.getItems()) {
                        found = true;
                        totalProduuct += p.getAmount();
                        float currPrice = (float)p.getShopProduct().getSell_price();
                        int currAmount = p.getAmount();
                        float tempPrice = (currPrice*currAmount);
                        totalPrice = totalPrice + tempPrice;
                    }
                    break;
                }
            }
            if (!found) {
                sp.setTotalProdQuantity(0);
                sp.setTotalProdPrice(0);
            } else {
                sp.setTotalProdQuantity(totalProduuct);
                sp.setTotalProdPrice(totalPrice);
            }
        }


    }
}

