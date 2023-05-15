<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
         pageEncoding="ISO-8859-1" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="ISO-8859-1">
    <title>Result</title>
</head>
<body>
<jsp:include page="/WEB-INF/header.jsp"/>


<c:if test="${not empty specificProduct}">
    <div>
        <img width="300" src="data:image/jpeg;base64,${specificProduct.image}"/>
        <ul>
            <c:forEach items="${supplierList}" var="supp">
                <p>SHOP: ${supp.supplier.name} - Prezzo: ${supp.sell_price} $</p>
                <ul>
                    <c:forEach items="${supp.supplier.shipPolicies}" var="shipPolicy">
                        <p>Da ${shipPolicy.min} a ${shipPolicy.max} --> ${shipPolicy.price}</p>
                    </c:forEach>
                    <p>Gratis se superi ${supp.supplier.free_ship}</p>
                </ul>
                <c:url value="AddToCart" var="addToCartUrl"/>
                <form action="${addToCartUrl}" method="POST">
                    <input type="hidden" name="product_id" value="${specificProduct.id}">
                    <input type="hidden" name="supplier_id" value="${supp.supplier.id}">
                    <input type="number" name="quantity" value="1">
                    <input type="submit" value="Aggiungi al carrello">
                </form>
            </c:forEach>
        </ul>
    </div>
</c:if>

<div>
    <c:if test="${not empty resultList}">
        <h1>Risultato per: ${keyWords}</h1>
        <ul>
            <c:forEach items="${resultList}" var="product">
                <li>
                    <p>PRODOTTO: ${product.product.id} - ${product.product.name} -
                        Prezzo: ${product.sell_price}
                        $</p>
                    <c:url value="GetMoreInfo" var="productInfo"/>
                    <form action="${productInfo}" method="GET">
                        <input type="hidden" name="productId" value="${product.product.id}">
                        <input type="hidden" name="keyWords" value="${keyWords}">
                        <input type="submit" value="Info">
                    </form>
                </li>
            </c:forEach>
        </ul>
    </c:if>
</div>
</body>
</html>