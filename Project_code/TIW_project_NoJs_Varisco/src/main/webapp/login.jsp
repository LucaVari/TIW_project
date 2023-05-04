<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
         pageEncoding="ISO-8859-1" %>

<!DOCTYPE html>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
    <title>TIW project</title>
</head>
<body>
<h1>TIW project - Esercizio 5</h1>
<p>Carrello con più fornitori e ordine</p>
<br/>
<c:choose>
    <c:when test="${empty user}">
        <p>Entra nel sito</p>
        <p><c:if test="${param.error == 'InvalidValue'}">Credenziali non corrette</c:if></p>
        <c:url value="/CheckLogin" var="loginUrl"/>
        <form method="post" action="${loginUrl}">
            <label for="mail"><b>E-mail</b></label>
            <input type="text" placeholder="Enter mail" name="mail" required/>
            <label for="password"><b>Password</b></label>
            <input type="password" placeholder="Enter Password" name="password" required/>
            <button type="submit">Login</button>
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