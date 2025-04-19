<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<html>
<head>
    <title><spring:message code="profile.title"/></title>
    <link rel="icon" type="image/x-icon" href="<c:url value='/images/logo.png'/>"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/profile.css"/>
    <link href="https://fonts.googleapis.com/css2?family=Russo+One&family=Orbitron:wght@500&display=swap" rel="stylesheet">
</head>
<body>
<header>
    <div class="user-info">
        <a href="<c:url value='/session/'/>" class="back-to-sessions-button">
            <spring:message code="profile.backToSessions"/>
        </a>
    </div>
    <h1><spring:message code="profile.title"/></h1>
</header>

<div class="profile-container">
<%--    Todo hacer que ponga foto de perfil el usuario--%>
    <div class="profile-header">
        <div class="profile-avatar">
            <c:choose>
                <c:when test="${empty user.firstName && empty user.lastName}">
                    <c:out value="${fn:substring(user.mail,0,1)}"/>
                </c:when>
                <c:when test="${empty user.firstName}">
                    <c:out value="${fn:substring(user.lastName,0,1)}"/>
                </c:when>
                <c:when test="${empty user.lastName}">
                    <c:out value="${fn:substring(user.firstName,0,1)}"/>
                </c:when>
                <c:otherwise>
                    <c:out value="${fn:substring(user.firstName,0,1)}${fn:substring(user.lastName,0,1)}"/>
                </c:otherwise>
            </c:choose>
        </div>
        <div>
            <h1 class="profile-title"><spring:message code="profile.title"/></h1>
            <p><c:out value="${user.mail}"/></p>
        </div>
    </div>

    <c:url value="/profile/${user.u_id}/password" var="passwordPath"/>
    <c:url value="/profile/${user.u_id}/details" var="detailsPath"/>

    <div class="profile-edit-container">
        <!-- Formulario 1: Cambiar contraseña -->
        <form:form action="${passwordPath}" modelAttribute="userForm" method="post" cssClass="edit-column edit-column-left">
            <h2><spring:message code="profile.password.change"/></h2>

            <div class="profile-field">
                <div class="profile-label">
                    <form:label path="password"><spring:message code="profile.password.new"/></form:label>
                </div>
                <div class="profile-value">
                    <form:password path="password" cssClass="input-field" placeholder="<spring:message code='placeholder.newPassword'/>"/>
                </div>
                <form:errors path="password" cssClass="error-message" element="div"/>
            </div>

            <div class="profile-field">
                <div class="profile-label">
                    <form:label path="repeatPassword"><spring:message code="profile.password.repeat"/></form:label>
                </div>
                <div class="profile-value">
                    <form:password path="repeatPassword" cssClass="input-field" placeholder="<spring:message code='placeholder.repeatPassword'/>"/>
                </div>
                <form:errors path="repeatPassword" cssClass="error-message" element="div"/>
            </div>

            <div class="profile-actions">
                <input type="submit" value="<spring:message code='profile.password.save'/>" class="btn-submit"/>
            </div>
        </form:form>

        <!-- Formulario 2: Editar datos -->
        <form:form action="${detailsPath}" modelAttribute="userDetailsForm" method="post" cssClass="edit-column edit-column-right">
            <h2><spring:message code="profile.editProfile"/></h2>

            <div class="profile-field">
                <div class="profile-label">
                    <form:label path="firstName"><spring:message code="label.firstName"/></form:label>
                </div>
                <div class="profile-value">
                    <form:input path="firstName" cssClass="input-field" placeholder="<spring:message code='placeholder.firstName'/>"/>
                </div>
                <form:errors path="firstName" cssClass="error-message" element="div"/>
            </div>

            <div class="profile-field">
                <div class="profile-label">
                    <form:label path="lastName"><spring:message code="label.lastName"/></form:label>
                </div>
                <div class="profile-value">
                    <form:input path="lastName" cssClass="input-field" placeholder="<spring:message code='placeholder.lastName'/>"/>
                </div>
                <form:errors path="lastName" cssClass="error-message" element="div"/>
            </div>


            <div class="profile-field">
                <div class="profile-label">
                    <form:label path="gender"><spring:message code="label.gender"/></form:label>
                </div>
                <div class="profile-value">
                    <form:input path="gender" cssClass="input-field" placeholder="<spring:message code='placeholder.gender'/>"/>
                </div>
                <form:errors path="gender" cssClass="error-message" element="div"/>
            </div>

            <div class="profile-field">
                <div class="profile-label">
                    <form:label path="language"><spring:message code="label.language"/></form:label>
                </div>
                <div class="profile-value">
                    <form:select path="language" cssClass="form-select">
                        <form:option value="" label="<spring:message code='select.default'/>"/>
                        <form:option value="es" label="<spring:message code='language.option.es'/>"/>
                        <form:option value="en" label="<spring:message code='language.option.en'/>"/>
                    </form:select>
                </div>
                <form:errors path="language" cssClass="error-message" element="div"/>
            </div>

            <div class="profile-actions">
                <input type="submit" value="<spring:message code='profile.saveChanges'/>" class="btn-submit"/>
            </div>
        </form:form>
    </div>
</div>
</body>
</html>
