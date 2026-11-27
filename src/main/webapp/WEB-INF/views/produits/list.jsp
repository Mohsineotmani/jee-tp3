
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<c:set var="ctx" value="${pageContext.request.contextPath}"/>


<html>
<head>
    <title>Produits</title>
</head>
<body>

<h1>Catalogue des produits</h1>

<!-- Message flash -->
<c:if test="${not empty sessionScope.flash}">
    <p style="color:green">
        <c:out value="${sessionScope.flash}"/>
    </p>
    <% session.removeAttribute("flash"); %>
</c:if>


<a href="${pageContext.request.contextPath}/produits?action=new">
    Ajouter un produit
</a>
<br><br>

<c:if test="${empty produits}">
    <p>Aucun produit disponible.</p>
</c:if>

<table border="1" cellpadding="8">

    <tr>
        <th>Nom</th>
        <th>Description</th>
        <th>Prix</th>
        <th>Stock</th>
        <th>Actions</th>
    </tr>

    <c:forEach var="p" items="${produits}">

        <tr>
            <td><c:out value="${p.nom}"/></td>

            <td><c:out value="${p.description}"/></td>

            <td>
                <fmt:formatNumber value="${p.prix}" pattern="#,##0.00"/>
            </td>

            <td>
                <c:choose>
                    <c:when test="${p.stock == 0}">
                        <span style="color:red">0</span>
                    </c:when>
                    <c:otherwise>
                        ${p.stock}
                    </c:otherwise>
                </c:choose>
            </td>

            <td>

                <a href="${pageContext.request.contextPath}/produits?action=edit&id=${p.id}">
                    Modifier
                </a>

                <%--
                <a href="${pageContext.request.contextPath}/produits?action=delete&id=${p.id}"
                        onclick="return confirm('Supprimer ce produit ?')">Supprimer</a>
                --%>
                <form action="${pageContext.request.contextPath}/produits"
                      method="post"
                      style="display:inline"
                      onsubmit="return confirm('Supprimer ce produit ?')">

                    <input type="hidden" name="action" value="delete">
                    <input type="hidden" name="id" value="${p.id}">

                    <button type="submit">Supprimer</button>

                </form>

            </td>
        </tr>

    </c:forEach>

</table>

<br>

<a href="${pageContext.request.contextPath}/dashboard">
    Retour au dashboard
</a>

</body>
</html>
