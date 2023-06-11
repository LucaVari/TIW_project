<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="ISO-8859-1">
    <title>Result</title>
    <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/CSS/home.css">
</head>
<body>
<jsp:include page="/WEB-INF/header.jsp"/>

<div id="main-contents">
    <div class="container">
        <c:if test="${not empty resultList}">
            <div id="result_list_box">
                <div class="column-left">
                    <div class="scrollable-column">
                        <h2>Risultato per: ${keyWords}</h2>
                        <ul>
                            <c:forEach items="${resultList}" var="product">
                                <li>
                                    <div class="product-info">
                                        <span class="product-id">Cod: ${product.product.id} &#8594</span>
                                        <span class="product-name"> ${product.product.name}</span>
                                    </div>
                                    <div class="product-actions">
                                        <span class="product-price">Prezzo: ${product.sell_price} $</span>
                                        <c:url value="GetMoreInfo" var="productInfo"/>
                                        <form class="more-info-form" action="${productInfo}" method="GET">
                                            <input type="hidden" name="productId" value="${product.product.id}">
                                            <input type="hidden" name="keyWords" value="${keyWords}">
                                            <input class="info-button" type="submit" value="Info">
                                        </form>
                                        <br>
                                    </div>
                                </li>
                                <li class="separator"></li>
                            </c:forEach>
                        </ul>
                    </div>
                </div>
            </div>
        </c:if>

        <c:if test="${not empty specificProduct}">
            <div id="product_info_box">
                <div class="column-right">
                    <div class="scrollable-column">
                        <div class="product-details">
                            <h4>${specificProduct.name}</h4>
                            <img src="data:image/jpeg;base64,${specificProduct.image}"/>
                            <p>${specificProduct.description}</p>
                            <b>Codice: ${specificProduct.id} &#8594 </b>
                            <i>Categoria: ${specificProduct.category_id}</i>
                            <ul>
                                <c:forEach items="${supplierList}" var="supp">
                                    <li>
                                        <p>SHOP: ${supp.supplier.name}</p><i> Rating: ${supp.supplier.rating} su 5</i>
                                        <p class="sell-price"><s class="list-price">${supp.list_price} &#8364</s>
                                            &#8594 ${supp.sell_price} &#8364</p>
                                        </p>
                                        <ul>
                                            <c:forEach items="${supp.supplier.shipPolicies}" var="shipPolicy">
                                                <c:choose>
                                                    <c:when test="${shipPolicy.max == 0}">
                                                        <li>Da ${shipPolicy.min} in poi --> ${shipPolicy.price} &#8364
                                                        </li>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <li>Da ${shipPolicy.min} a ${shipPolicy.max}
                                                            --> ${shipPolicy.price}
                                                            &#8364
                                                        </li>
                                                    </c:otherwise>
                                                </c:choose>
                                            </c:forEach>
                                            <li>Gratis se superi ${supp.supplier.free_ship} &#8364</li>
                                        </ul>
                                        <p>Prodotti già nel carrello: ${supp.totalProdQuantity}</p>
                                        <p>Spesa parziale: ${supp.totalProdPrice} &#8364</p>
                                        <c:url value="AddToCart" var="addToCartUrl"/>
                                        <form action="${addToCartUrl}" method="GET">
                                            <input type="hidden" name="product_id" value="${specificProduct.id}">
                                            <input type="hidden" name="supplier_id" value="${supp.supplier.id}">
                                            <input type="number" name="quantity" value="1">
                                            <input type="submit" value="Aggiungi al carrello">
                                        </form>
                                    </li>
                                </c:forEach>
                            </ul>
                        </div>
                    </div>
                </div>
            </div>
        </c:if>
    </div>
</div>
<jsp:include page="footer.jsp"/>
</body>

</html>
