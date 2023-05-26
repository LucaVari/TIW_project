<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
         pageEncoding="ISO-8859-1" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="ISO-8859-1">
    <title>Cart</title>
</head>
<jsp:include page="header.jsp"/>
<body>

<h1>Cart</h1>

<!-- Display the cart items saved in cart as list of SupplierCart TODO: caso in cui è vuota-->
<ul>
    <c:forEach items="${cart}" var="cartEl">
        <li>
            <h3>Fornitore: ${cartEl.supplier.name}</h3>
            <ul>
                <c:forEach items="${cartEl.items}" var="item">
                    <li>
                        <p>${item.shopProduct.product.name}</p>
                        <p>Costo singolo: ${item.shopProduct.sell_price}</p>
                        <p>Quantità: ${item.amount}</p>
                        <img src="data:image/jpeg;base64,${item.shopProduct.product.image}"/>
                        <form action="/GoToHome" method="post">
                            <input type="hidden" name="supId" value="${item.shopProduct.suppllier.id}">
                            <input type="hidden" name="prodId" value="${item.shopProduct.product.id}">
                            <input type="submit" value="Rimuovi">
                        </form>
                    </li>
                </c:forEach>
                <p>Totale fonitore ${cartEl.total}</p>
                <p>Costo spedizione ${cartEl.ship_cost}</p>
                <form method="post" action="/GoToHome">
                    <input type="hidden" name="supplierId" value="${cartEl.supplier.id}">
                    <input type="submit" value="Acquista">
                </form>
            </ul>
        </li>
    </c:forEach>
</ul>

</body>
</html>