<%@ page language="java" contentType="text/html; charset=UTF-8" %>
    <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
        <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
            <%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
                <%@ taglib prefix="l" tagdir="/WEB-INF/tags/layout" %>

                    <!DOCTYPE html>
                    <html class="background-color">

                    <head>
                        <meta charset="UTF-8" />
                        <title>
                            <spring:message code="invite.users.title" />
                        </title>
                        <jsp:include page="/WEB-INF/fragments/head.jsp" />
                        <link rel="stylesheet" href="<c:url value=" /css/Utils/global.css" />" />
                        <link rel="stylesheet" href="<c:url value='/css/Layout/header.css'/>" />
                        <link rel="stylesheet" href="<c:url value='/css/invite-users.css'/>" />
                        <link rel="stylesheet" href="<c:url value='/css/Utils/Components/buttons.css'/>" />

                        <link rel="stylesheet"
                            href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css" />
                    </head>

                    <body>
                        <l:header user="${loggedUser}" />

                        <div class="uk-container uk-margin-large-top">
                            <c:url var="sessionsUrl" value="/session/${sessionId}/events/" />

                            <div class="back-button-container">
                                <a href="${sessionsUrl}" class="back-button">
                                    <span uk-icon="icon: arrow-left"></span>
                                </a>
                            </div>

                            <h1 class="uk-heading-line uk-text-center uk-padding-small"><span>
                                    <spring:message code="invite.users.header" />
                                </span></h1>

                            <p class="uk-text-center">
                                <spring:message code="invite.users.description" />
                            </p>

                            <c:if test="${not empty error}">
                                <div class="uk-alert-danger" uk-alert>
                                    <p class="uk-text-center">
                                        <spring:message code="${error}" />
                                    </p>
                                </div>
                            </c:if>

                            <c:url var="inviteNewUrl" value="/session/${sessionId}/invite/new/" />
                            <form:form action="${inviteNewUrl}" method="POST" modelAttribute="userInvitationForm"
                                cssClass="uk-form-stacked uk-width-1-2@m uk-align-center">

                                <div class="uk-margin">
                                    <label class="uk-form-label" for="newEmail">
                                        <spring:message code="invite.users.email" />
                                    </label>
                                    <div class="uk-form-controls">
                                        <form:input path="email" id="newEmail" type="text" cssClass="uk-input" />
                                        <form:errors path="email" cssClass="form-error" element="div" />
                                    </div>
                                </div>

                                <c:if test="${not empty success}">
                                    <div class="uk-alert-success" uk-alert>
                                        <p class="uk-text-center">
                                            <spring:message code="invite.users.success" />
                                        </p>
                                    </div>
                                </c:if>

                                <div class="uk-text-center uk-margin">
                                    <button type="submit"
                                        class="uk-button primary-color on-primary-color primary-color-hover">
                                        <spring:message code="invite.users.send" />
                                    </button>
                                </div>
                            </form:form>
                        </div>

                        <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit.min.js"></script>
                        <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit-icons.min.js"></script>
                        <script src="<c:url value='/js/inviteUsers.js'/>"></script>
                    </body>


                    </html>