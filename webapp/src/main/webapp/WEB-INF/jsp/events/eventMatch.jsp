<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="t"   tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<html>
<head>
    <title><spring:message code="event.assign.title"/></title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css"/>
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
            <spring:message code="event.stats.title" arguments="${eventId}"/>
        </h1>
    </div>

    <c:url value="/session/${sessionId}/events/${eventId}/submitStats" var="postPath"/>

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
                    <form:option value="0" label="—"/>
                    <form:option value="1"
                                 label="<spring:message code='event.form.stats.team.option.1'/>"/>
                    <form:option value="2"
                                 label="<spring:message code='event.form.stats.team.option.2'/>"/>
                </form:select>
                <form:errors path="winTeam" cssClass="uk-text-danger"/>
            </div>
        </div>

        <!-- PLAYERS STATS GRID -->
        <div class="uk-child-width-1-2@s uk-grid-small uk-grid-match" uk-grid>

<%--            varStatus te da un objeto que tiene metadata de la iteracion. tiene metodos utiles como--%>
<%--            idx.index: zero‐based index of the current iteration (0 for the first, 1 for the second, etc.)--%>
<%--            idx.first: true if this is the first iteration--%>
<%--            etc--%>
<%--            https://blog.andrewbeacock.com/2009/04/jstl-foreach-looping-tricks-using.html--%>

    <c:set var="playerCounter" value="0"/>
            <c:forEach items="${team1}" var="userWithStat" varStatus="idx">

                <div>
                    <div class="uk-card uk-card-default uk-card-body">
                        <h3 class="uk-card-title">
                            <spring:message code="event.form.stats.title"
                                            arguments="${userWithStat.user.mail}"/>
                        </h3>

<%--                        stats es el atributo del formulario FstatsFormList que es la lista--%>
                        <!-- Hidden userId -->
                        <form:hidden path="stats[${playerCounter}].userId" value="${userWithStat.user.u_id}"/>
                        <form:hidden path="stats[${playerCounter}].team" value="${userWithStat.event.team}"/>

<%--                        TODO remove--%>
                        TEAM ${userWithStat.event.team}

                        <!-- Goals -->
                        <div class="uk-margin">

<%--                            https://developer.mozilla.org/en-US/docs/Web/HTML/Reference/Attributes/for--%>
<%--                            aca hay un ejemplo de para que sirve el label for que hay. lo que va adentro es el--%>
<%--                            id del input al que se refiere el label. EN CASO DE JSP, por default--%>
<%--                            el form:input le mete un id que es igual a lo que esta en el atributo path
                                Sirve para cosas como clickear la label y que haga focus en el input. nada muy grande--%>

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

<%--                        El min=0 y otras son validaciones pero las hace ANTES de intentar postear al backend.--%>

                        <!-- Assists -->
                        <div class="uk-margin">
                            <label class="uk-form-label"
                                   for="stats[${playerCounter}].assists">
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
                            <label class="uk-form-label"
                                   for="stats[${playerCounter}].minutesPlayed">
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

                        <!-- Team -->
<%--                        <div class="uk-margin">--%>
<%--                            <label class="uk-form-label"--%>
<%--                                   for="stats[${idx.index}].team">--%>
<%--                                <spring:message code="event.form.stats.team"/>--%>
<%--                            </label>--%>
<%--                            <div class="uk-form-controls">--%>
<%--                                <form:select path="stats[${idx.index}].team"--%>
<%--                                             cssClass="uk-select">--%>
<%--                                    <form:option value="0" label="—"/>--%>
<%--                                    <form:option value="1"--%>
<%--                                                 label="<spring:message code='event.form.stats.team.option.1'/>"/>--%>
<%--                                    <form:option value="2"--%>
<%--                                                 label="<spring:message code='event.form.stats.team.option.2'/>"/>--%>
<%--                                </form:select>--%>
<%--                                <form:errors path="stats[${idx.index}].team"--%>
<%--                                             cssClass="uk-text-danger"/>--%>
<%--                            </div>--%>
<%--                        </div>--%>

                        <!-- Card Status -->
                        <div class="uk-margin">
                            <label class="uk-form-label"
                                   for="stats[${playerCounter}].cardStatus">
                                <spring:message code="event.form.stats.cards"/>
                            </label>
                            <div class="uk-form-controls">
                                <form:select path="stats[${playerCounter}].cardStatus"
                                             cssClass="uk-select">
                                    <form:option value="none"
                                                 label="<spring:message code='event.form.stats.cards.options.none'/>"/>
                                    <form:option value="yellow"
                                                 label="<spring:message code='event.form.stats.cards.options.yellow'/>"/>
                                    <form:option value="red"
                                                 label="<spring:message code='event.form.stats.cards.options.red'/>"/>
                                </form:select>
                                <form:errors path="stats[${playerCounter}].cardStatus"
                                             cssClass="uk-text-danger"/>
                            </div>
                        </div>

                    </div>
                </div>
                <c:set var="playerCounter" value="${playerCounter + 1}"/>
            </c:forEach>
            <c:forEach items="${team2}" var="userWithStat" varStatus="idx">

                <div>
                    <div class="uk-card uk-card-default uk-card-body">
                        <h3 class="uk-card-title">
                            <spring:message code="event.form.stats.title"
                                            arguments="${userWithStat.user.mail}"/>
                        </h3>

                            <%--                        stats es el atributo del formulario FstatsFormList que es la lista--%>
                        <!-- Hidden userId -->
                        <form:hidden path="stats[${playerCounter}].userId" value="${userWithStat.user.u_id}"/>
                        <form:hidden path="stats[${playerCounter}].team" value="${userWithStat.event.team}"/>
                        TEAM ${userWithStat.event.team}
                        <!-- Goals -->
                        <div class="uk-margin">

                                <%--                            https://developer.mozilla.org/en-US/docs/Web/HTML/Reference/Attributes/for--%>
                                <%--                            aca hay un ejemplo de para que sirve el label for que hay. lo que va adentro es el--%>
                                <%--                            id del input al que se refiere el label. EN CASO DE JSP, por default--%>
                                <%--                            el form:input le mete un id que es igual a lo que esta en el atributo path
                                                                Sirve para cosas como clickear la label y que haga focus en el input. nada muy grande--%>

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

                            <%--                        El min=0 y otras son validaciones pero las hace ANTES de intentar postear al backend.--%>

                        <!-- Assists -->
                        <div class="uk-margin">
                            <label class="uk-form-label"
                                   for="stats[${playerCounter}].assists">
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
                            <label class="uk-form-label"
                                   for="stats[${playerCounter}].minutesPlayed">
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

                        <!-- Team -->
                            <%--                        <div class="uk-margin">--%>
                            <%--                            <label class="uk-form-label"--%>
                            <%--                                   for="stats[${playerCounter}].team">--%>
                            <%--                                <spring:message code="event.form.stats.team"/>--%>
                            <%--                            </label>--%>
                            <%--                            <div class="uk-form-controls">--%>
                            <%--                                <form:select path="stats[${playerCounter}].team"--%>
                            <%--                                             cssClass="uk-select">--%>
                            <%--                                    <form:option value="0" label="—"/>--%>
                            <%--                                    <form:option value="1"--%>
                            <%--                                                 label="<spring:message code='event.form.stats.team.option.1'/>"/>--%>
                            <%--                                    <form:option value="2"--%>
                            <%--                                                 label="<spring:message code='event.form.stats.team.option.2'/>"/>--%>
                            <%--                                </form:select>--%>
                            <%--                                <form:errors path="stats[${playerCounter}].team"--%>
                            <%--                                             cssClass="uk-text-danger"/>--%>
                            <%--                            </div>--%>
                            <%--                        </div>--%>

                        <!-- Card Status -->
                        <div class="uk-margin">
                            <label class="uk-form-label"
                                   for="stats[${playerCounter}].cardStatus">
                                <spring:message code="event.form.stats.cards"/>
                            </label>
                            <div class="uk-form-controls">
                                <form:select path="stats[${playerCounter}].cardStatus"
                                             cssClass="uk-select">
                                    <form:option value="none"
                                                 label="<spring:message code='event.form.stats.cards.options.none'/>"/>
                                    <form:option value="yellow"
                                                 label="<spring:message code='event.form.stats.cards.options.yellow'/>"/>
                                    <form:option value="red"
                                                 label="<spring:message code='event.form.stats.cards.options.red'/>"/>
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
