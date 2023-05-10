<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
         pageEncoding="ISO-8859-1"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html>
<head>
  <meta charset="ISO-8859-1">
  <title>Result</title>
</head>
<body>
<jsp:include page="/WEB-INF/header.jsp" />
<h1>Prodotti:</h1>
<ul>
  <c:forEach items="${resultList}" var="product">
    <li>
      <p><%= "PRODOTTO: " + product.getProduct().getId() + "- " + product.getProduct().getName() + "   - Prezzo: " + product.getShopProduct().getSellPrice() + " $" %></p>
      <c:choose>
        <c:when test="${empty MoreInfoList or MoreInfoList.shopProduct.productId != product.getProduct().getId()}">
          <form action="GetProductInfo.jsp" method="GET">
            <input type="hidden" name="productId" value="<%= product.getProduct().getId() %>">
            <input type="submit" value="Info">
          </form>
        </c:when>
        <c:otherwise>
          <c:forEach items="${MoreInfoList}" var="shop">
            <c:if test="${shop.getShopProduct().getProductId() == product.getProduct().getId()}">
              <p><%= "SHOP: " + shop.getSupplier().getName() + "   - Prezzo: " + shop.getShopProduct().getSellPrice() + " $" %></p>
              <form action="AddToCart.jsp" method="POST">
                <input type="hidden" name="product_id" value="<%= shop.getShopProduct().getProductId() %>">
                <input type="hidden" name="supplier_id" value="<%= shop.getShopProduct().getSupplierId() %>">
                <input type="submit" value="Aggiungi al carrello">
              </form>
            </c:if>
          </c:forEach>
        </c:otherwise>
      </c:choose>
    </li>
  </c:forEach>
</ul>
</body>
</html>