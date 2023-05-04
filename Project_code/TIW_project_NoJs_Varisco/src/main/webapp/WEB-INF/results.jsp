<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
         pageEncoding="ISO-8859-1" %>


<!DOCTYPE html>
<html>
<head>
  <meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
  <title>Home</title>
</head>
<jsp:include page="header.html"/>
<body>
<h1>Risultati</h1>

<c:url value="/FindResults" var="ResultsUrl"/>
<form method="get" action="${ResultsUrl}">
  <input type="search" name="keyWords" placeholder="Cerca un prodotto">
  <input type="submit" value="Invio">
</form>

</body>
</html>


