<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
    <title>Home</title>
    <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/CSS/home.css">
</head>
<body>
<jsp:include page="header.jsp"/>
<div id="main-contents">
    <h2 class="welcome-heading">Bentornato <c:out value="${user.name}"></c:out> <c:out
            value="${user.surname}"></c:out></h2>

    <div class="search-container">
        <c:url value="/FindResults" var="ResultsUrl"/>
        <form method="GET" action="${ResultsUrl}" class="search-form">
            <input type="search" name="keyWords" placeholder="Cerca un prodotto" class="search-input">
            <input type="submit" value="Invio" class="search-submit">
            <c:if test="${not empty errorMsg}">
                <p class="error-message">${errorMsg}</p>
            </c:if>
        </form>
    </div>

    <!-- Display dei last seen products -->
    <h3 class="recommended-heading">Prodotti consigliati:</h3>
    <div class="recommended-products">
        <c:forEach var="product" items="${showCaseProducts}">
            <div class="product-item">
                <c:url value="/FindResults" var="Prod_url"/>
                <a href="GetMoreInfo?productId=${product.product.id}" class="product-link">
                    <div class="product-image-container">
                        <img class="product-image" src="data:image/jpeg;base64,${product.product.image}"/>
                    </div>
                    <h5 class="product-name">${product.product.name}</h5>
                    <p class="sell-price"><s class="list-price">${product.list_price} &#8364</s>
                        &#8594 ${product.sell_price} &#8364</p>
                </a>
            </div>
        </c:forEach>
    </div>

</div>
<jsp:include page="footer.jsp"/>
</body>
</html>
