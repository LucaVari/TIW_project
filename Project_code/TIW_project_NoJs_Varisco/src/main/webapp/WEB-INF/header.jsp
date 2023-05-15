<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
         pageEncoding="ISO-8859-1"%>

<%--
<header>
  <nav>
    <ul class="header-menu">
      <li><a href="#">Home</a></li>
      <li><a href="#">Cart</a></li>
      <li><a href="#">Orders</a></li>
      <li class="logout"><a href="#">Logout</a></li>
    </ul>
  </nav>
</header>

TODO: fix with css

.header-menu {
  display: flex;
  justify-content: space-between; /* Distribute items with equal space between them */
}

.logout {
  margin-left: auto; /* Push the item to the right side of the header */
}
--%>


<header>
    <nav>
        <ul >
            <li><a href="<c:url value="GoToHome"/>">Home</a></li>
            <li><a href="<c:url value="GoToCart"/>">Cart</a></li>
            <li><a href="#">Orders</a></li>
            <li><a href="<c:url value="Logout"/>">Logout</a></li>
        </ul>
    </nav>
</header>