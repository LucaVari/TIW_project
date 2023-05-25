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
<c:if test="${empty user}">
    <h2>Non sei loggato</h2>
</c:if>

<!-- Display the cart items saved in cart as list of SupplierCart TODO: caso in cui è vuota-->
<ul>
    <c:forEach items="${cart}" var="cartEl">
        <li>
            <h3>Fornitore: ${cartEl.supplier.name}</h3>
            <ul>
                <c:forEach items="${cartEl.items}" var="item">
                    <li>
                        <c:out value="${item.shopProduct.product.name}"/>
                        <c:out value="${item.amount}"/>
                    </li>
                </c:forEach>
                <c:out value="${cartEl.total}"/>
                <c:out value="${cartEl.ship_cost}"/>
            </ul>
        </li>
    </c:forEach>
</ul>

</body>
</html>