<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
         pageEncoding="ISO-8859-1" %>

<!DOCTYPE html>
<html>
<head>
    <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/CSS/login.css">
    <meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
    <title>Login page</title>
</head>
<body>
<h1>TIW project - Esercizio 5</h1>
<p>Carrello con più fornitori e ordine</p>
<br/>
<c:choose>
    <c:when test="${empty user}">
        <c:url value="CheckLogin" var="loginUrl"/>
        <form method="post" action="${loginUrl}" class="form">
            <fieldset class="fieldset">
                <label for="mail" class="label"><b>E-mail</b></label>
                <input type="text" placeholder="Enter mail" name="mail" required class="input-text"/>
                <label for="password" class="label"><b>Password</b></label>
                <input type="password" placeholder="Enter Password" name="password" required class="input-text"/>
                <button type="submit" class="submit-button">Login</button>
                <c:if test="${not empty errorMsg}">
                    <p class="error-message">${errorMsg}</p>
                </c:if>
            </fieldset>
        </form>
    </c:when>
    <c:otherwise>
        <%
            String path = "/GoToHome";
            String url = request.getServletContext().getContextPath() + path;
            response.sendRedirect(url);
        %>
    </c:otherwise>
</c:choose>
</body>
</html>
