<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1" %>


<link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/CSS/home.css">
<header id="header">
    <nav>
        <ul>
            <li><a href="<c:url value="GoToHome"/>">Home</a></li>
            <li><a href="<c:url value="GoToCart"/>">Cart</a></li>
            <li><a href="<c:url value="GoToOrders"/>">Orders</a></li>
            <li class="logout-item"><a href="<c:url value="Logout"/>">Logout</a></li>
        </ul>
    </nav>
</header>
