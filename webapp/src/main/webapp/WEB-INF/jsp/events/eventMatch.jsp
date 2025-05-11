<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="t"   tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<html>
<head>
    <title><spring:message code="event.assign.title"/></title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css"/>
    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css"/>
    <jsp:include page="/WEB-INF/fragments/head.jsp"/>
    <!-- UIkit JS -->
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit-icons.min.js"></script>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Events/eventMatch.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/global.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Layout/header.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/Components/buttons.css"/>
</head>
<body class="background-color">
<l:header user="${loggedUser}"/>

<div class="uk-container uk-height-viewport uk-align-center uk-padding-large">
    <div class="back-button-container uk-text-center">
        <a href="${pageContext.request.contextPath}/session/${sessionId}/events/"
           class="back-button">
            <span uk-icon="icon: arrow-left"></span>
        </a>
        <h1 class="uk-heading-medium text-primary-color">
            <spring:message code="event.stats.title"/>
            <fmt:parseDate value="${event.scheduled_at}" pattern="yyyy-MM-dd HH:mm:ss" var="parsedDate" type="both"/>
            <fmt:formatDate value="${parsedDate}" type="Date" dateStyle="long" timeStyle="short"/>
        </h1>
    </div>

    <c:url value="/session/${sessionId}/events/${eventId}/submitFootballStats" var="postPath"/>

    <!-- MAIN FORM -->
    <form:form action="${postPath}"
               method="post"
               modelAttribute="fStatsFormList"
               class="uk-form-stacked">

        <!-- WINNER SELECTION -->
        <div class="uk-margin winner-selection-container">
            <label for="winTeam" class="uk-form-label">
                <spring:message code="event.stats.selectWinner"/>
            </label>
            <div class="uk-form-controls">
                <form:select path="winTeam" id="winTeam"
                             cssClass="uk-select">
                    <spring:message var="draw" code="event.form.stats.team.option.0"/>
                    <form:option value="0" label="${draw}"/>
                    <spring:message var="team1Label" code="event.form.stats.team.option.1"/>
                    <form:option value="1"
                                 label="${team1Label}"/>
                    <spring:message var="team2label" code="event.form.stats.team.option.2"/>
                    <form:option value="2"
                                 label="${team2label}"/>
                </form:select>
                <form:errors path="winTeam" cssClass="uk-text-danger"/>
            </div>
        </div>

        <!-- PLAYERS STATS GRID -->
        <div class="uk-grid-small uk-grid-match" uk-grid>
            <!-- TEAM 1 -->
            <div class="uk-width-1-2@s">
                <div class="uk-card uk-card-default uk-card-small uk-card-body uk-margin-bottom primary-color">
                    <h2 class="uk-card-title uk-text-center on-primary-color">
                        <spring:message code="event.form.stats.team.option.1"/>
                    </h2>
                </div>

                <c:set var="playerCounter" value="0"/>
                <c:forEach items="${team1}" var="userWithStat">
                    <div class="uk-margin-bottom">
                        <div class="uk-card uk-card-default uk-card-body">
                            <h3 class="uk-card-title">
                                <spring:message code="event.form.stats.title" arguments="${userWithStat.user.mail}"/>
                            </h3>

                            <form:hidden path="stats[${playerCounter}].userId" value="${userWithStat.user.u_id}"/>
                            <form:hidden path="stats[${playerCounter}].team" value="${userWithStat.event.team}"/>

                            <!-- Goals -->
                            <div class="uk-margin">
                                <label class="uk-form-label" for="stats[${playerCounter}].goals">
                                    <spring:message code="label.goals"/>
                                </label>
                                <div class="uk-form-controls">
                                    <form:input path="stats[${playerCounter}].goals"
                                                type="number"
                                                min="0"
                                                cssClass="uk-input"
                                                value="${userWithStat.event.goals}"/>
                                    <form:errors path="stats[${playerCounter}].goals"
                                                 cssClass="uk-text-danger"/>
                                </div>
                            </div>

                            <!-- Assists -->
                            <div class="uk-margin">
                                <label class="uk-form-label" for="stats[${playerCounter}].assists">
                                    <spring:message code="event.form.stats.assists"/>
                                </label>
                                <div class="uk-form-controls">
                                    <form:input path="stats[${playerCounter}].assists"
                                                type="number"
                                                min="0"
                                                cssClass="uk-input"
                                                value="${userWithStat.event.assists}"/>
                                    <form:errors path="stats[${playerCounter}].assists"
                                                 cssClass="uk-text-danger"/>
                                </div>
                            </div>

                            <!-- Minutes Played -->
                            <div class="uk-margin">
                                <label class="uk-form-label" for="stats[${playerCounter}].minutesPlayed">
                                    <spring:message code="event.form.stats.minutesPlayed"/>
                                </label>
                                <div class="uk-form-controls">
                                    <form:input path="stats[${playerCounter}].minutesPlayed"
                                                type="number"
                                                min="0"
                                                max="90"
                                                cssClass="uk-input"
                                                value="${userWithStat.event.minutesPlayed}"/>
                                    <form:errors path="stats[${playerCounter}].minutesPlayed"
                                                 cssClass="uk-text-danger"/>
                                </div>
                            </div>

                            <!-- Card Status -->
                            <div class="uk-margin">
                                <label class="uk-form-label" for="stats[${playerCounter}].cardStatus">
                                    <spring:message code="event.form.stats.cards"/>
                                </label>
                                <div class="uk-form-controls">
                                    <form:select path="stats[${playerCounter}].cardStatus"
                                                 cssClass="uk-select">
                                        <spring:message var="nonecards" code="event.form.stats.cards.options.none"/>
                                        <form:option value="none"
                                                     label="${nonecards}"/>
                                        <spring:message var="yellow" code="event.form.stats.cards.options.yellow"/>
                                        <form:option value="yellow"
                                                     label="${yellow}"/>
                                        <spring:message var="red" code="event.form.stats.cards.options.red"/>
                                        <form:option value="red"
                                                     label="${red}"/>
                                    </form:select>
                                    <form:errors path="stats[${playerCounter}].cardStatus"
                                                 cssClass="uk-text-danger"/>
                                </div>
                            </div>
                        </div>
                    </div>
                    <c:set var="playerCounter" value="${playerCounter + 1}"/>
                </c:forEach>
            </div>

            <!-- TEAM 2 -->
            <div class="uk-width-1-2@s">
                <div class="uk-card uk-card-default uk-card-small uk-card-body uk-margin-bottom primary-color">
                    <h2 class="uk-card-title uk-text-center on-primary-color">
                        <spring:message code="event.form.stats.team.option.2"/>
                    </h2>
                </div>

                <c:forEach items="${team2}" var="userWithStat">
                    <div class="uk-margin-bottom">
                        <div class="uk-card uk-card-default uk-card-body">
                            <h3 class="uk-card-title">
                                <spring:message code="event.form.stats.title" arguments="${userWithStat.user.mail}"/>
                            </h3>

                            <form:hidden path="stats[${playerCounter}].userId" value="${userWithStat.user.u_id}"/>
                            <form:hidden path="stats[${playerCounter}].team" value="${userWithStat.event.team}"/>

                            <!-- Goals -->
                            <div class="uk-margin">
                                <label class="uk-form-label" for="stats[${playerCounter}].goals">
                                    <spring:message code="label.goals"/>
                                </label>
                                <div class="uk-form-controls">
                                    <form:input path="stats[${playerCounter}].goals"
                                                type="number"
                                                min="0"
                                                cssClass="uk-input"
                                                value="${userWithStat.event.goals}"/>
                                    <form:errors path="stats[${playerCounter}].goals"
                                                 cssClass="uk-text-danger"/>
                                </div>
                            </div>

                            <!-- Assists -->
                            <div class="uk-margin">
                                <label class="uk-form-label" for="stats[${playerCounter}].assists">
                                    <spring:message code="event.form.stats.assists"/>
                                </label>
                                <div class="uk-form-controls">
                                    <form:input path="stats[${playerCounter}].assists"
                                                type="number"
                                                min="0"
                                                cssClass="uk-input"
                                                value="${userWithStat.event.assists}"/>
                                    <form:errors path="stats[${playerCounter}].assists"
                                                 cssClass="uk-text-danger"/>
                                </div>
                            </div>

                            <!-- Minutes Played -->
                            <div class="uk-margin">
                                <label class="uk-form-label" for="stats[${playerCounter}].minutesPlayed">
                                    <spring:message code="event.form.stats.minutesPlayed"/>
                                </label>
                                <div class="uk-form-controls">
                                    <form:input path="stats[${playerCounter}].minutesPlayed"
                                                type="number"
                                                min="0"
                                                max="90"
                                                cssClass="uk-input"
                                                value="${userWithStat.event.minutesPlayed}"/>
                                    <form:errors path="stats[${playerCounter}].minutesPlayed"
                                                 cssClass="uk-text-danger"/>
                                </div>
                            </div>

                            <!-- Card Status -->
                            <div class="uk-margin">
                                <label class="uk-form-label" for="stats[${playerCounter}].cardStatus">
                                    <spring:message code="event.form.stats.cards"/>
                                </label>
                                <div class="uk-form-controls">
                                    <form:select path="stats[${playerCounter}].cardStatus"
                                                 cssClass="uk-select">
                                        <spring:message var="nonecards" code="event.form.stats.cards.options.none"/>
                                        <form:option value="none"
                                                     label="${nonecards}"/>
                                        <spring:message var="yellow" code="event.form.stats.cards.options.yellow"/>
                                        <form:option value="yellow"
                                                     label="${yellow}"/>
                                        <spring:message var="red" code="event.form.stats.cards.options.red"/>
                                        <form:option value="red"
                                                     label="${red}"/>
                                    </form:select>
                                    <form:errors path="stats[${playerCounter}].cardStatus"
                                                 cssClass="uk-text-danger"/>
                                </div>
                            </div>
                        </div>
                    </div>
                    <c:set var="playerCounter" value="${playerCounter + 1}"/>
                </c:forEach>
            </div>
        </div>

        <!-- SUBMIT BUTTON -->
        <div class="uk-margin uk-text-center">
            <button type="submit"
                    class="uk-button uk-button-primary uk-width-1-3@s">
                <spring:message code="event.stats.saveMatch"/>
            </button>
        </div>

    </form:form>
</div>
</body>
</html>
