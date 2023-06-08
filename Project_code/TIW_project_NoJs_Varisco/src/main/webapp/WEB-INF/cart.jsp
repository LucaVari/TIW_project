<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
         pageEncoding="ISO-8859-1" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="ISO-8859-1">
    <title>Cart</title>
    <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/CSS/cart.css">

</head>
<jsp:include page="header.jsp"/>
<body>
<h1 class="cart-title">Cart</h1>

<c:choose>
    <c:when test="${empty cart}">
        <p class="cart-empty">Il carrello è vuoto</p>
    </c:when>
    <c:otherwise>
        <ul class="cart-container">
            <c:forEach items="${cart}" var="cartEl">
                <li>
                    <h3 class="cart-supplier">Fornitore: ${cartEl.supplier.name}</h3>
                    <ul class="cart-scrollable-column">
                        <c:forEach items="${cartEl.items}" var="item">
                            <li class="cart-item">
                                <p>${item.shopProduct.product.name}</p>
                                <p>Costo singolo: ${item.shopProduct.sell_price}</p>
                                <p>Quantità: ${item.amount}</p>
                                <img src="data:image/jpeg;base64,${item.shopProduct.product.image}" class="cart-image"/>
                                <c:url value="RemoveFromCart" var="removeUrl"/>
                                <form method="post" action="${removeUrl}">
                                    <input type="hidden" name="supId" value="${cartEl.supplier.id}">
                                    <input type="hidden" name="prodId" value="${item.shopProduct.product.id}">
                                    <input type="submit" value="Rimuovi" class="cart-remove-button">
                                </form>
                            </li>
                        </c:forEach>
                        <p class="cart-total">Totale fornitore: ${cartEl.total}</p>
                        <p class="cart-shipping-cost">Costo spedizione: ${cartEl.ship_cost}</p>
                        <c:url value="OrderProducts" var="orderProdUrl"/>
                        <form method="post" action="${orderProdUrl}">
                            <input type="hidden" name="supplierId" value="${cartEl.supplier.id}">
                            <input type="submit" value="Acquista" class="cart-purchase-button">
                        </form>
                    </ul>
                </li>
            </c:forEach>
        </ul>
    </c:otherwise>
</c:choose>
</body>
<jsp:include page="footer.jsp"/>

</html>