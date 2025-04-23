<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
    <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
        <%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
            <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
                <%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
                    <html>

                    <head>
                        <title>
                            <spring:message code="profile.title" />
                        </title>
                        <jsp:include page="/WEB-INF/fragments/head.jsp"/>
                        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Profile/profile.css" />
                        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/global.css" />
                        <link
                            href="https://fonts.googleapis.com/css2?family=Russo+One&family=Orbitron:wght@500&display=swap"
                            rel="stylesheet">
                        <!-- UIkit CSS -->
                        <link rel="stylesheet"
                            href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css" />
                        <!-- Font Awesome -->
                        <link rel="stylesheet"
                            href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">
                    </head>

                    <body>
                        <!-- UIkit JS -->
                        <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit.min.js"></script>
                        <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit-icons.min.js"></script>

                        <header>
                            <div class="user-info">
                                <a href="<c:url value='/session/'/>" class="back-to-sessions-button">
                                    <spring:message code="profile.backToSessions" />
                                </a>
                            </div>
                            <h1 class="on-secondary-color">
                                <spring:message code="profile.title" />
                            </h1>
                        </header>

                        <div class="profile-container">
                            <div class="profile-header">
                                <!-- Profile Avatar -->
                                <div class="profile-avatar-container">
                                    <c:choose>
                                        <c:when test="${user.imageId > 0}">
                                            <div class="profile-image-container">
                                                <img src="${pageContext.request.contextPath}/images/users/${user.u_id}"
                                                    alt="Profile Image" class="profile-image" />
                                                <div class="profile-initial" style="display: none;"></div>
                                            </div>
                                        </c:when>
                                        <c:otherwise>
                                            <div class="profile-initial">
                                                <c:choose>
                                                    <c:when test="${empty user.firstName && empty user.lastName}">
                                                      <c:out value="${fn:substring(user.mail,0,1)}"/>
                                                    </c:when>
                                                <c:otherwise>
                                                    <c:out value="${fn:substring(user.firstName,0,1)}${fn:substring(user.lastName,0,1)}"/>
                                                </c:otherwise>
                                                </c:choose>
                                            </div>
                                        </c:otherwise>
                                    </c:choose>
                                    <div class="image-upload-overlay"
                                        onclick="document.getElementById('profileImageUpload').click();">
                                        <i class="fas fa-pencil-alt"></i>
                                    </div>
                                    <form method="POST"
                                        action="${pageContext.request.contextPath}/images/users/${user.u_id}"
                                        enctype="multipart/form-data" class="image-upload-form">
                                        <input type="file" name="image" id="profileImageUpload"
                                            onchange="this.form.submit();" accept="image/*" />
                                        <input type="submit" value="Submit" />
                                    </form>
                                </div>

                                <!-- User Info -->
                                <div class="user-details">
                                    <h1 class="profile-title">
                                        <spring:message code="profile.title" />
                                    </h1>
                                    <p class="user-email">
                                        <c:out value="${user.mail}" />
                                    </p>
                                </div>

                                <!-- Password Change Button -->
                                <div class="password-change">
                                    <a uk-toggle="target: #modal-password" class="change-password-btn">
                                        <span uk-icon="icon: lock" class="uk-margin-small-right "></span>
                                        <spring:message code="profile.password.change" />
                                    </a>
                                </div>
                            </div>

                            <c:url value="/profile/${user.u_id}/password" var="passwordPath" />
                            <c:url value="/profile/${user.u_id}/details" var="detailsPath" />

                            <!-- Single Column Form Container -->
                            <div class="profile-edit-container">
                                <form:form action="${detailsPath}" modelAttribute="userDetailsForm" method="post"
                                    cssClass="edit-form">
                                    <h2 class="form-title">
                                        <spring:message code="profile.editProfile" />
                                    </h2>

                                    <div class="profile-field">
                                        <div class="profile-label">
                                            <form:label path="firstName">
                                                <spring:message code="label.firstName" />
                                            </form:label>
                                        </div>
                                        <div class="profile-value">
                                            <spring:message var="firsN" code="placeholder.firstName" />
                                            <form:input path="firstName" cssClass="input-field"
                                                placeholder="${firsN}" />
                                        </div>
                                        <form:errors path="firstName" cssClass="error-message" element="div" />
                                    </div>

                                    <div class="profile-field">
                                        <div class="profile-label">
                                            <form:label path="lastName">
                                                <spring:message code="label.lastName" />
                                            </form:label>
                                        </div>
                                        <div class="profile-value">
                                            <spring:message var="lastN" code="placeholder.lastName" />
                                            <form:input path="lastName" cssClass="input-field" placeholder="${lastN}" />
                                        </div>
                                        <form:errors path="lastName" cssClass="error-message" element="div" />
                                    </div>

                                    <div class="profile-field">
                                        <div class="profile-label">
                                            <form:label path="gender">
                                                <spring:message code="label.gender" />
                                            </form:label>
                                        </div>
                                        <div class="profile-value">
                                            <spring:message var="genderPlaceH" code="placeholder.gender" />
                                            <form:input path="gender" cssClass="input-field"
                                                placeholder="${genderPlaceH}" />
                                        </div>
                                        <form:errors path="gender" cssClass="error-message" element="div" />
                                    </div>

                                    <div class="profile-field">
                                        <div class="profile-label">
                                            <form:label path="language">
                                                <spring:message code="label.language" />
                                            </form:label>
                                        </div>
                                        <div class="profile-value">
                                            <form:select path="language" cssClass="form-select">
                                                <spring:message var="esPh" code="language.option.es" />
                                                <spring:message var="enPh" code="language.option.en" />
                                                <form:option value="es" label="${esPh}" />
                                                <form:option value="en" label="${enPh}" />
                                            </form:select>
                                        </div>
                                        <form:errors path="language" cssClass="error-message" element="div" />
                                    </div>

                                    <div class="profile-actions">
                                        <input type="submit" value="<spring:message code='profile.saveChanges'/>"
                                            class="btn-submit" />
                                    </div>
                                </form:form>
                            </div>
                        </div>

                        <!-- Modal para cambiar contraseña -->
                        <div id="modal-password" uk-modal>
                            <div class="uk-modal-dialog uk-modal-body">
                                <button class="uk-modal-close-default" type="button" uk-close></button>
                                <h2 class="uk-modal-title">
                                    <spring:message code="profile.password.change" />
                                </h2>
                                <form:form action="${passwordPath}" modelAttribute="userForm" method="post">
                                    <div class="uk-margin">
                                        <form:label path="password" cssClass="password-label">
                                            <spring:message code="profile.password.new" />
                                        </form:label>
                                        <spring:message var="newPassword" code="placeholder.newPassword" />
                                        <form:password path="password" cssClass="uk-input"
                                            placeholder="${newPassword}" />
                                        <form:errors path="password" cssClass="uk-text-danger" />
                                    </div>
                                    <div class="uk-margin">
                                        <form:label path="repeatPassword" cssClass="password-label">
                                            <spring:message code="profile.password.repeat" />
                                        </form:label>
                                        <spring:message var="repeatP" code="placeholder.repeatPassword" />
                                        <form:password path="repeatPassword" cssClass="uk-input"
                                            placeholder="${repeatP}" />
                                        <form:errors path="repeatPassword" cssClass="uk-text-danger" />
                                    </div>
                                    <div class="uk-text-right">
                                        <button type="submit" class="uk-button uk-button-primary">
                                            <spring:message code="profile.password.save" />
                                        </button>
                                    </div>
                                </form:form>
                            </div>
                        </div>

                    </body>

                    </html>