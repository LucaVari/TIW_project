<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Order Information</title>
</head>
<body>
<h1>Order Information</h1>
<table>
    <tr>
        <th>Order ID</th>
        <th>Total Price</th>
        <th>Supplier Name</th>
        <th>Date</th>
        <th>Address</th>
    </tr>
    <c:forEach var="order" items="${orders}">
        <tr>
            <td>${order.id}</td>
            <td>${order.totalPrice}</td>
            <td>${order.supplierName}</td>
            <td>${order.date}</td>
            <td>${order.addrStreet}, ${order.addrCap} ${order.addrCity}, ${order.addrCountry}</td>
        </tr>
    </c:forEach>
</table>
</body>
</html>
