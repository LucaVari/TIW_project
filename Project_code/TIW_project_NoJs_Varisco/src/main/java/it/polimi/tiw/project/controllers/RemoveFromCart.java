package it.polimi.tiw.project.controllers;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/RemoveFromCart")
public class RemoveFromCart extends HttpServlet {
    private static final long serialVersionUID = 1L;

    //TODO: controlla correttezza

    public RemoveFromCart() {
        super();
    }

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int productId;
        int supplierId;
        int quantity;


        try {
            productId = Integer.parseInt(request.getParameter("product_id"));
            supplierId = Integer.parseInt(request.getParameter("supplier_id"));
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

        //remove product from cart
        //get value of cookie
        StringBuilder value = new StringBuilder(cartCookie.getValue());
        String[] values = value.toString().split("_");
        boolean suppFound = false;
        boolean prodFound = false;

        //check if the supplier is already in the cart
        for (int i = 0; i < values.length; i++) {
            String[] productValues = values[i].split("-");

            //if the supplier is already in the cart
            if (productValues[0].equals(Integer.toString(supplierId))) {
                suppFound = true;

                //if the product is already in the cart
                if (productValues[1].equals(Integer.toString(productId))) {
                    prodFound = true;
                    //remove the product from the cart
                    values[i] = "";
                }
            }
        }

        //if the supplier is not in the cart
        if (!suppFound) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Incorrect param values");
            return;
        }

        //if the product is not in the cart
        if (!prodFound) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Incorrect param values");
            return;
        }

        //update value
        value = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (!values[i].equals("")) {
                value.append(values[i]);
                value.append("_");
            }
        }
        //remove last _
        value = new StringBuilder(value.substring(0, value.length() - 1));

        //if cart is empty, remove cookie
        if (value.toString().equals("")) {
            cartCookie.setMaxAge(0);
        }


        //update cookie
        cartCookie.setValue(value.toString());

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