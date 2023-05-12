<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
         pageEncoding="ISO-8859-1" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="ISO-8859-1">
    <title>Result</title>
</head>
<body>
<jsp:include page="/WEB-INF/header.jsp"/>


<c:if test="${not empty MoreInfoList}">
        <img width="300" src="data:image/jpeg;base64,${MoreInfoList.product.image}"/>
    <c:forEach items="${MoreInfoList}" var="shop">
        <p>SHOP: ${shop.supplier.name} - Prezzo: ${shop.shopProduct.sell_price} $</p>

        <c:url value="AddToCart" var="addToCartUrl"/>
        <form action="${addToCartUrl}" method="POST">
            <input type="hidden" name="product_id" value="${shop.shopProduct.product_id}">
            <input type="hidden" name="supplier_id" value="${shop.shopProduct.supplier_id}">
            <input type="number" name="quantity">
            <input type="submit" value="Aggiungi al carrello">
        </form>
    </c:forEach>

</c:if>


<h1>Risultato per: ${keyWords}</h1>
<ul>
    <c:forEach items="${resultList}" var="product">
        <li>
            <p>PRODOTTO: ${product.product.id} - ${product.product.name} - Prezzo: ${product.shopProduct.sell_price}
                $</p>
            <c:url value="GetProductInfo" var="productInfo"/>
            <form action="${productInfo}" method="GET">
                <input type="hidden" name="productId" value="${product.product.id}">
                <input type="hidden" name="keyWords" value="${keyWords}">
                <input type="submit" value="Info">
            </form>
        </li>
    </c:forEach>
</ul>
</body>
</html>