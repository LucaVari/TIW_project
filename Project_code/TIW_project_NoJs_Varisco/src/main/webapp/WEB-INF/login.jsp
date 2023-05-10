<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
         pageEncoding="ISO-8859-1" %>


<!DOCTYPE html>
<html>
<head>
    <meta charset="ISO-8859-1">
    <title>TIW project</title>
</head>
<body>

<h1>TIW project - Esercizio 5</h1>

<p>Carrello con piu' fornitori e ordine</p>
<br/>
<p>Entra nel sito</p>

<c:url value="/CheckLogin" var="CheckLogin"/>

<form method="post" action="${CheckLogin}">
    <label for="mail"><b>E-mail</b></label>
    <input type="text" placeholder="Enter mail" name="mail" required/>
    <label for="password"><b>Password</b></label>
    <input type="password" placeholder="Enter Password" name="password" required/>
    <button type="submit">Login</button>
    <p><%= request.getAttribute("errorMsg") %></p>
</form>

</body>
</html>