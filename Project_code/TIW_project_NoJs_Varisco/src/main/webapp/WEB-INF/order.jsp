<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Order Information</title>
    <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/CSS/home.css">
</head>
<body>
<jsp:include page="header.jsp"/>
<div id="main-contents">
    <div id="order_box">
        <div id="main-contents" class="order-content">
            <h1 class="order-title">Order Information</h1>

            <table class="order-table">
                <tr>
                    <th>Order ID</th>
                    <th>Date</th>
                    <th>Total Price</th>
                    <th>Supplier Name</th>
                    <th>Address</th>
                    <th>Products</th>
                </tr>
                <c:forEach var="order" items="${orders}">
                    <tr>
                        <td>${order.id}</td>
                        <td>${order.date}</td>
                        <td>${order.totalPrice} &#8364</td>
                        <td>${order.supplierName}</td>
                        <td>${order.addrStreet}, ${order.addrCap} ${order.addrCity}, ${order.addrCountry}</td>
                        <td class="order-products">
                            <ul>
                                <c:forEach var="product" items="${order.products}">
                                    <li>${product.name} - ${product.price} &#8364; x ${product.quantity}</li>
                                </c:forEach>
                            </ul>
                        </td>
                    </tr>
                </c:forEach>
            </table>
        </div>
    </div>
</div>
<jsp:include page="footer.jsp"/>
</body>
</html>
