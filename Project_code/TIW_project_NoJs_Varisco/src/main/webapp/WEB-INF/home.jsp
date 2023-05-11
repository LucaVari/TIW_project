<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
         pageEncoding="ISO-8859-1" %>


<%--
    if (session.getAttribute("user") == null) {
        response.sendRedirect(request.getServletContext().getContextPath() + "/login.jsp");
    }
--%>

<!DOCTYPE html>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
    <title>Home</title>
</head>
<jsp:include page="header.jsp"/>
<body>
<h1>Bentornato <c:out value="${user.name}"></c:out> <c:out value="${user.surname}"></c:out></h1>

<c:url value="/FindResults" var="ResultsUrl"/>
<form method="GET" action="${ResultsUrl}">
    <input type="search" name="keyWords" placeholder="Cerca un prodotto">
    <input type="submit" value="Invio">
    <c:if test="${not empty errorMsg}"><!-- TODO: prova a gestire sto errore-->
        <p>${errorMsg}</p>
    </c:if>
</form>

<!--Display dei last seen products-->
<h1>Prodotti consigliati:</h1>
<c:forEach var="product" items="${lastSeenProducts}">
    <li>
        <c:out value="${product}"></c:out>
    </li>
</c:forEach>

</body>
</html>




