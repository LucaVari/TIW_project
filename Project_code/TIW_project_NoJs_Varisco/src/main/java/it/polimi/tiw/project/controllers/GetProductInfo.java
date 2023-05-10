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
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ServletContextTemplateResolver;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.UnavailableException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;

@WebServlet("/GetProductInfo")
public class GetProductInfo extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private Connection connection = null;
    private TemplateEngine templateEngine;

    public GetProductInfo() {
        super();
    }

    @Override
    public void init() throws ServletException {
        connection = ConnectionHandler.getConnection(getServletContext());
        ServletContext servletContext = getServletContext();
        ServletContextTemplateResolver templateResolver = new ServletContextTemplateResolver(servletContext);
        templateResolver.setTemplateMode(TemplateMode.HTML);
        this.templateEngine = new TemplateEngine();
        this.templateEngine.setTemplateResolver(templateResolver);
        templateResolver.setSuffix(".html");
    }


    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int productId;
        List<Integer> lastSeenProducts = new ArrayList<>();
        String value = null;


        List<CompleteShopProduct> prevResultList = (List<CompleteShopProduct>) request.getAttribute("resultList");
        try {
            productId = Integer.parseInt(request.getParameter("productId"));
        } catch (NumberFormatException | NullPointerException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Incorrect param values");
            return;
        }


        //TODO: distinguere tra i vari utenti

        //import cookie
        Cookie[] cookies = request.getCookies();
        for (int i = 0; i < cookies.length; i++) {
            Cookie c = cookies[i];
            String name = c.getName();
            value = c.getValue();
            if (name.equals("last_seen_product")) {
                String[] values = value.split(",");
                //TODO: controlla se gia presente, nel caso togli e rimetti in testa
                for (int j = 0; j < values.length; j++) {
                    lastSeenProducts.add(Integer.parseInt(values[j]));
                }
                if (lastSeenProducts.size() < 5) {
                    lastSeenProducts.add(0, productId);
                } else {
                    lastSeenProducts.remove(4);
                    lastSeenProducts.add(0, productId);
                }
                //convert to string adding a comma between each element
                value = String.join("-", lastSeenProducts.stream().map(Object::toString).toArray(String[]::new));
                c.setValue(value);
                c.setMaxAge(5 * 24 * 60 * 60);
                response.addCookie(c);
            } else {
                lastSeenProducts.add(productId);
                value = String.join("-", lastSeenProducts.stream().map(Object::toString).toArray(String[]::new));
                c = new Cookie("last_seen_product", value);
                c.setMaxAge(5 * 24 * 60 * 60);
                response.addCookie(c);
            }
        }


        ShopProductDAO spPdr = new ShopProductDAO(connection);
        SupplierDAO sup = new SupplierDAO(connection);
        ShipPolicyDAO shPol = new ShipPolicyDAO(connection);
        List<CompleteShopProduct> resultList = new ArrayList<>();
        List<ShopProduct> shopProducts = new ArrayList<>();
        CompleteShopProduct completeShopProduct = null;
        List<ShipPolicy> shipPolicies = null;

        try {
            shopProducts = spPdr.getProductsByProductId(productId);
            completeShopProduct = new CompleteShopProduct();
            for (ShopProduct p : shopProducts) {
                completeShopProduct = new CompleteShopProduct();
                completeShopProduct.setShopProduct(p);
                completeShopProduct.setSupplier(sup.getSupplierById(p.getSupplier_id()));
                completeShopProduct.setShipPolicies(shPol.getShipPoliciesBySuppId(p.getSupplier_id()));
                resultList.add(completeShopProduct);
            }
        } catch (SQLException e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Not possible to recover shop products");
            return;
        }

        String path = "/WEB-INF/results.html";


        ServletContext servletContext = getServletContext();
        WebContext ctx = new WebContext(request, response, servletContext, request.getLocale());
        ctx.setVariable("MoreInfoList", resultList);
        ctx.setVariable("resultList", prevResultList);
        templateEngine.process(path, ctx, response.getWriter());


        /*
        ServletContext servletContext = getServletContext();
        WebContext ctx = new WebContext(request, response, servletContext, request.getLocale());
        String previousContext = (String) ctx.getSession().getAttribute("previousContext");
        ctx.setVariable("MoreInfoList", resultList);
        String html = templateEngine.process(path, ctx);
        response.getWriter().println(html);
        */

        /*
        request.setAttribute("MoreInfoList", resultList);
        RequestDispatcher dispatcher = request.getRequestDispatcher(path);
        dispatcher.forward(request, response);
         */

    }
}


