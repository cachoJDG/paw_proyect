<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<html>
<head>
    <title><spring:message code="session.create.title"/></title>
    <jsp:include page="/WEB-INF/fragments/head.jsp" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/login.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/forms.css" />
    <jsp:include page="/WEB-INF/fragments/head.jsp"/>
</head>
<body>

<div class="form-container">
    <h2 class="form-title"><spring:message code="session.create.title"/></h2>
    <p style="text-align:center; margin-bottom: 30px;">
        <spring:message code="session.create.subtitle"/>
    </p>

    <!-- Se importa el tag custom que contiene el formulario -->
    <t:createSessionForm modelAttribute="sessionCreateForm" />
</div>

</body>
</html>
