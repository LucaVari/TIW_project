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

    public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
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
            String value = productId + "-" + supplierId + "-" + quantity + "_";
            cartCookie = new Cookie("cart", value);
        }else {
            //get value of cookie
            String value = cartCookie.getValue();
            String[] values = value.split("_");
            //check if the product is already in the cart
            for (int i = 0; i < values.length; i++) {
                String[] productInfo = values[i].split("-");
                int currentProductId = Integer.parseInt(productInfo[0]);
                int currentSupplierId = Integer.parseInt(productInfo[1]);
                int currentQuantity = Integer.parseInt(productInfo[2]);
                if (currentProductId == productId && currentSupplierId == supplierId) {
                    //if the product is already in the cart, update the quantity
                    currentQuantity += quantity;
                    productInfo[2] = String.valueOf(currentQuantity);
                    values[i] = productInfo[0] + "-" + productInfo[1] + "-" + productInfo[2];
                    value = "";
                    for (int j = 0; j < values.length; j++) {
                        value += values[j] + "_";
                    }
                    cartCookie.setValue(value);
                    response.addCookie(cartCookie);

                    //redirect to GoToCart page
                    String path = getServletContext().getContextPath() + "/GoToCart";
                    response.sendRedirect(path);
                    return;
                }
            }


            //if the product is not in the cart, add it
            value += productId + "-" + supplierId + "-" + quantity + "_";
            cartCookie.setValue(value);
        }
        //set cookie
        response.addCookie(cartCookie);
        //request dispacher to GoToCart page
        String path = "/GoToCart";
        RequestDispatcher dispatcher = request.getRequestDispatcher(path);
        dispatcher.forward(request, response);

    }

}
