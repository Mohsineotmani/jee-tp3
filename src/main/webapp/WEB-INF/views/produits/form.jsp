<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<html>
<head>
    <title>Formulaire produit</title>
</head>
<body>

<c:choose>
    <c:when test="${empty produit.id}">
        <h1>Nouveau produit</h1>
    </c:when>
    <c:otherwise>
        <h1>Modifier le produit</h1>
    </c:otherwise>
</c:choose>

<form action="${pageContext.request.contextPath}/produits"
      method="post">

    <c:if test="${not empty produit.id}">
        <input type="hidden" name="id" value="${produit.id}">
    </c:if>

    Nom :
    <input type="text" name="nom"
           value="<c:out value='${produit.nom}'/>">

    <p style="color:red">${erreurs.nom}</p>

    <br>

    Description :
    <textarea name="description"><c:out value="${produit.description}"/></textarea>

    <p style="color:red">${erreurs.description}</p>

    <br>

    Prix :
    <input type="number" step="0.01" name="prix"
           value="${produit.prix}">

    <p style="color:red">${erreurs.prix}</p>

    <br>

    Stock :
    <input type="number" name="stock"
           value="${produit.stock}">

    <p style="color:red">${erreurs.stock}</p>

    <br>

    <button type="submit">Enregistrer</button>

</form>

<br>

<a href="${pageContext.request.contextPath}/produits">
    Retour
</a>

</body>
</html>
