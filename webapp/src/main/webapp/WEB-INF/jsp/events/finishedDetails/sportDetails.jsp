<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="l" tagdir="/WEB-INF/tags/layout" %>
<%@ taglib prefix="e" tagdir="/WEB-INF/tags/seeDetails" %>

<!DOCTYPE html>
<html class="background-color">
<head>
    <meta charset="UTF-8">

    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/uikit@3.7.6/dist/css/uikit.min.css" />
    <link rel="stylesheet" href="css/styles.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/finishedEventsDetails.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/global.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Layout/header.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/Components/buttons.css"/>
    <jsp:include page="/WEB-INF/fragments/head.jsp" />

    <title>
        <spring:message code="event.details.title" />
    </title>

    <script src="https://cdn.jsdelivr.net/npm/uikit@3.7.6/dist/js/uikit.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.7.6/dist/js/uikit-icons.min.js"></script>

</head>
<body class="background-color">
<l:header user="${loggedUser}"/>
<div class="uk-container uk-margin-top uk-margin-bottom">
    <div class="uk-card uk-card-default uk-card-body fade-in">
        <div class="back-button-container">
            <a href="javascript:history.back()" class="back-button">
                <span uk-icon="icon: arrow-left"></span>
            </a>
            <h1 class="session-title uk-margin-auto">
                <c:out value="${s_name}"/>
            </h1>
        </div>

        <ul class="uk-tab" uk-tab>
            <li class="uk-active"><a href="#"><spring:message code="event.tab.stats"/></a></li>
            <li><a href="#"><spring:message code="event.tab.participants"/></a></li>
        </ul>

        <ul class="uk-switcher uk-margin">
            <!-- Tab Estadísticas Content -->
            <li>
                <div class="uk-overflow-auto">
                    <c:choose>
                        <c:when test="${not empty team1 or not empty team2}">
                            <c:choose>
                                <c:when test="${sport == 'FOOTBALL'}">
                                    <e:footballStats team1="${team1}" team2="${team2}" />
                                </c:when>
                                <c:otherwise>
                                    <e:tennisStats team1="${team1}" team2="${team2}" />
                                </c:otherwise>
                            </c:choose>
                        </c:when>
                        <c:otherwise>
                            <div class="uk-alert-primary uk-padding" uk-alert>
                                <p><spring:message code="event.stats.noStats" /></p>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </li>

            <!-- Tab Participantes -->
            <li>
                <div class="uk-overflow-auto">
                    <c:choose>
                        <c:when test="${not empty team1 or not empty team2}">
                            <e:participantsTable team1="${team1}" team2="${team2}" />
                        </c:when>
                        <c:otherwise>
                            <div class="uk-alert-warning uk-padding" uk-alert>
                                <p><spring:message code="event.form.stats.cards.options.none" text="No hay participantes registrados."/></p>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </li>
        </ul>

        <!-- Comment out buttons as in original files -->
        <%--
        <div class="uk-margin-top uk-flex uk-flex-right">
            <button class="uk-button primary-color on-primary-color primary-color-hover"><spring:message code="event.edit.stats"/></button>
        </div>
        --%>
    </div>
</div>
</body>
</html>