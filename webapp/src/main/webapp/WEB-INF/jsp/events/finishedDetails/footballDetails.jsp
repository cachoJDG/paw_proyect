<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="l" tagdir="/WEB-INF/tags/layout" %>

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

    <script src="https://cdn.jsdelivr.net/npm/uikit@3.7.6/dist/js/uikit.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.7.6/dist/js/uikit-icons.min.js"></script>

</head>
<body>
<l:header user="${loggedUser}"/>

<div class="uk-container uk-margin-top uk-margin-bottom">
    <div class="uk-card uk-card-default uk-card-body fade-in">
        <div class="back-button-container">
            <a href="${pageContext.request.contextPath}/session/${sessionId}/events/"
               class="back-button">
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
                            <table class="uk-table uk-table-divider uk-table-striped">
                                <thead>
                                <tr class="primary-color">
                                    <th class="on-primary-color"><spring:message code="event.stats.userMail" /></th>
                                    <th class="on-primary-color"><spring:message code="event.stats.team" /></th>
                                    <th class="on-primary-color"><spring:message code="event.stats.goals" /></th>
                                    <th class="on-primary-color"><spring:message code="event.stats.assists" /></th>
                                    <th class="on-primary-color"><spring:message code="event.stats.card_status" /></th>
                                    <th class="on-primary-color"><spring:message code="event.stats.minutes_played" /></th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="stat" items="${team1}">
                                    <tr>
                                        <td class="uk-text-bold uk-text-primary"><c:out value="${stat.user.mail}"/></td>
                                        <td><spring:message code="event.form.stats.team.option.1"/></td>
                                        <td><c:out value="${stat.event.goals}"/></td>
                                        <td><c:out value="${stat.event.assists}"/></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${stat.event.card_status == 'yellow'}">
                                                    <span class="uk-label" style="background-color: #FFD700;"></span>
                                                </c:when>
                                                <c:when test="${stat.event.card_status == 'red'}">
                                                    <span class="uk-label" style="background-color: #FF0000;"></span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="uk-label"><spring:message code="event.form.stats.cards.options.none"/></span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td><c:out value="${stat.event.minutes_played}"/></td>
                                    </tr>
                                </c:forEach>

                                <c:forEach var="stat" items="${team2}">
                                    <tr>
                                        <td class="uk-text-bold uk-text-primary"><c:out value="${stat.user.mail}"/></td>
                                        <td><spring:message code="event.form.stats.team.option.2"/></td>
                                        <td><c:out value="${stat.event.goals}"/></td>
                                        <td><c:out value="${stat.event.assists}"/></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${stat.event.card_status == 'yellow'}">
                                                    <span class="uk-label" style="background-color: #FFD700;"></span>
                                                </c:when>
                                                <c:when test="${stat.event.card_status == 'red'}">
                                                    <span class="uk-label" style="background-color: #FF0000;"></span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="uk-label" ><spring:message code="event.form.stats.cards.options.none"/></span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td><c:out value="${stat.event.minutes_played}"/></td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </c:when>
                        <c:otherwise>
                            <div class="uk-alert-primary uk-padding" uk-alert>
                                <p><spring:message code="event.stats.noStats" /></p>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </li>


            <li>
                <div class="uk-overflow-auto">
                    <h2 class="stats-title"><spring:message code="event.tab.participants"/></h2>
                    <c:choose>
                        <c:when test="${not empty team1 or not empty team2}">
                            <table class="uk-table uk-table-divider uk-table-striped">
                                <thead>
                                <tr class="primary-color">
                                    <th class="on-primary-color">#</th>
                                    <th class="on-primary-color"><spring:message code="event.stats.userMail"/></th>
                                    <th class="on-primary-color"><spring:message code="profile.firstName"/></th>
                                    <th class="on-primary-color"><spring:message code="profile.lastName"/></th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="userStat" items="${team1}" varStatus="status1">
                                    <tr>
                                        <td>${status1.index + 1}</td>
                                        <td><c:out value="${userStat.user.mail}"/></td>
                                        <td><c:out value="${userStat.user.firstName}"/></td>
                                        <td><c:out value="${userStat.user.lastName}"/></td>
                                    </tr>
                                </c:forEach>
                                <c:forEach var="userStat" items="${team2}" varStatus="status2">
                                    <tr>
                                        <td>${team1.size() + status2.index + 1}</td>
                                        <td><c:out value="${userStat.user.mail}"/></td>
                                        <td><c:out value="${userStat.user.firstName}"/></td>
                                        <td><c:out value="${userStat.user.lastName}"/></td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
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

<%--              <!-- Botones  TODO GAGO INPLEMENT-->
    <%--        <div class="uk-margin-top uk-flex uk-flex-right">--%>
<%--            <button class="uk-button primary-color on-primary-color primary-color-hover"><spring:message code="event.edit.stats"/></button>--%>
<%--        </div>--%>
    </div>
</div>
</body>
</html>