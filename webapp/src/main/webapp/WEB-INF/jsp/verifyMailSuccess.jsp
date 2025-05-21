<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

            <html class="background-color">

            <head>
                <jsp:include page="/WEB-INF/fragments/head.jsp" />
                <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/uikit@3.16.19/dist/css/uikit.min.css" />
                <script src="https://cdn.jsdelivr.net/npm/uikit@3.16.19/dist/js/uikit.min.js"></script>
                <script src="https://cdn.jsdelivr.net/npm/uikit@3.16.19/dist/js/uikit-icons.min.js"></script>
                <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Login&Register/login.css" />
                <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/global.css" />
                <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Layout/header.css" />
                <title>
                    <spring:message code="verification.success.title" />
                </title>
            </head>

            <body>
                <div class="sport-emoji emoji-1">🎾</div>
                <div class="sport-emoji emoji-2">⚽</div>
                <div class="sport-emoji emoji-3">🏀</div>
                <div class="sport-emoji emoji-4">🏐</div>
                <div class="sport-emoji emoji-5">🏉</div>
                <div class="sport-emoji emoji-6">⚾</div>
                <div class="sport-emoji emoji-7">🏓</div>

                <div class="uk-container uk-height-1-1 uk-flex uk-flex-middle uk-flex-center">
                    <div class="uk-card uk-card-body uk-width-large login-card">
                        <div class="uk-text-center uk-margin-medium-bottom">
                            <span class="uk-icon uk-margin-small-right" uk-icon="icon: check; ratio: 2"></span>
                            <h1 class="uk-card-title text-primary-color">
                                <spring:message code="verification.success.header" />
                            </h1>
                        </div>

                        <div class="uk-alert-success" uk-alert>
                            <p class="uk-text-center">
                                <spring:message code="verification.success.message" />
                            </p>
                        </div>

                        <div class="uk-margin-medium-top uk-text-center">
                            <p>
                                <spring:message code="verification.success.description" />
                            </p>
                        </div>

                        <div class="uk-margin-medium-top uk-text-center">
                            <div class="uk-child-width-1-2@s uk-grid-small uk-grid">
                                <div>
                                    <a href="${pageContext.request.contextPath}/session"
                                        class="uk-button uk-width-1-1 uk-button-default text-primary-color">
                                        <spring:message code="verification.home" />
                                    </a>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </body>

            </html>