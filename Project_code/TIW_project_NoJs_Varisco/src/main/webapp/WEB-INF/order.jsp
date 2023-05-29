<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Order Information</title>
</head>
<jsp:include page="header.jsp"/>

<body>
<h1>Order Information</h1>

<table>
    <tr>
        <th>Order ID</th>
        <th>Total Price</th>
        <th>Supplier Name</th>
        <th>Date</th>
        <th>Address</th>
        <th>Products</th>
    </tr>
    <c:forEach var="order" items="${orders}">
        <tr>
            <td>${order.id}</td>
            <td>${order.date}</td>
            <td>${order.totalPrice}</td>
            <td>${order.supplierName}</td>
            <td>${order.addrStreet}, ${order.addrCap} ${order.addrCity}, ${order.addrCountry}</td>
            <td>
                <ul>
                    <c:forEach var="product" items="${order.products}">
                        <li>${product.name} - ${product.price} &#8364 x ${product.price}</li>
                    </c:forEach>
                </ul>
            </td>
        </tr>
    </c:forEach>
</table>
</body>
<jsp:include page="footer.jsp"/>

</html>
