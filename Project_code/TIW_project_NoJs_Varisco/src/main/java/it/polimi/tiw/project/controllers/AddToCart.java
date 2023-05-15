package it.polimi.tiw.project.controllers;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/AddToCart")
public class AddToCart extends HttpServlet {
    private static final long serialVersionUID = 1L;

    public AddToCart() {
        super();
    }

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int productId;
        int supplierId;
        int quantity;


        try {
            productId = Integer.parseInt(request.getParameter("product_id"));
            supplierId = Integer.parseInt(request.getParameter("supplier_id"));
            quantity = Integer.parseInt(request.getParameter("quantity"));
        } catch (NumberFormatException | NullPointerException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Incorrect param values");
            return;
        }

        //get cookie with cart
        Cookie[] cookies = request.getCookies();
        Cookie cartCookie = null;
        for (int i = 0; i < cookies.length; i++) {
            Cookie c = cookies[i];
            String name = c.getName();
            if (name.equals("cart")) {
                cartCookie = c;
            }
        }


        //if cookie doesn't exist, create it
        if (cartCookie == null) {
            String value = supplierId + "-" + productId + "-" + quantity + "_";
            cartCookie = new Cookie("cart", value);
        } else {
            //get value of cookie
            StringBuilder value = new StringBuilder(cartCookie.getValue());
            String[] values = value.toString().split("_");
            boolean suppFound = false;
            boolean prodFound = false;

            //check if the supplier is already in the cart
            for (int i = 0; i < values.length; i++) {
                String[] productValues = values[i].split("-");
                if (Integer.parseInt(productValues[0]) == supplierId) {
                    //if it is, check if the product is already in the cart
                    for (int j = 1; j < productValues.length; j += 2) {
                        if (Integer.parseInt(productValues[j]) == productId) {
                            //if it is, update the quantity
                            int newQuantity = Integer.parseInt(productValues[j + 1]) + quantity;
                            productValues[j + 1] = Integer.toString(newQuantity);
                            values[i] = String.join("-", productValues);
                            prodFound = true;
                            break;
                        }

                    }
                    //if it isn't, add it
                    if (!prodFound) {
                        values[i] = values[i] + "-" + productId + "-" + quantity;
                    }
                    //join values in value
                    value = new StringBuilder();
                    for (int j = 0; j < values.length; j++) {
                        value.append(values[j]).append("_");
                    }

                    suppFound = true;
                }
            }
            //if it isn't, add it
            if (!suppFound) {
                value.append(supplierId).append("-").append(productId).append("-").append(quantity).append("_");
            }
            //update cookie
            cartCookie.setValue(value.toString());
        }
        //set cookie
        response.addCookie(cartCookie);
        //request dispacher to GoToCart page
        String path = "/GoToCart";
        /*
        RequestDispatcher dispatcher = request.getRequestDispatcher(path);
        dispatcher.forward(request, response);
         */
        String url = request.getContextPath() + path;
        response.sendRedirect(url);

    }

}