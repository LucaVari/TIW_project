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
      <p>PRODOTTO: ${product.product.id} - ${product.product.name}   - Prezzo: ${product.shopProduct.sell_price} $</p>
      <c:choose>
        <c:when test="${empty MoreInfoList or MoreInfoList.shopProduct.product_id != product.product.id}">
          <c:url value="GetProductInfo" var="productInfo"/>
          <form action="${productInfo}" method="GET">
            <input type="hidden" name="productId" value="${product.product.id}">
            <input type="submit" value="Info">
          </form>
        </c:when>
        <c:otherwise>
          <c:forEach items="${MoreInfoList}" var="shop">
            <c:if test="${shop.shopProduct.product_id == product.product.id}">
              <p>SHOP: ${shop.supplier.name}   - Prezzo: ${shop.shopProduct.sell_price} $</p>
              <form action="AddToCart.jsp" method="POST">
                <input type="hidden" name="product_id" value="${shop.shopProduct.product_id}">
                <input type="hidden" name="supplier_id" value="${shop.shopProduct.supplier_id}">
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