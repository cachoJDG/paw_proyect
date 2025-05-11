<%@ tag description="Upload Football Match Stats" pageEncoding="UTF-8" %>
<%@ taglib prefix="t"   tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>


<%@ attribute name="team1" required="true" type="java.util.List" %>
<%@ attribute name="team2" required="true" type="java.util.List" %>
<%@ attribute name="sessionId" required="true" type="java.lang.Long" %>
<%@ attribute name="eventId" required="true" type="java.lang.Long" %>
<%@ attribute name="event" required="true" type="ar.edu.itba.paw.models.event.Events" %>
<%@ attribute name="statsFormList" required="true" type="ar.edu.itba.paw.webapp.form.stats.StatFormList" %>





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
               modelAttribute="statsFormList"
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

<style>
    /* Base body and typography */
    body {
        background-color: #f5f3f5;
        color: #302b27;
        font-family: "Helvetica Neue", Helvetica, Arial, sans-serif;
    }

    /* Header and Footer (if applicable) */
    .header, .footer {
        background-color: #1b264f;
        color: #f5f3f5;
        padding: 1rem;
    }

    /* Primary UIkit Card style */
    .uk-card {
        background-color: #f5f3f5;
        border: 1px solid #576ca8;
        border-radius: 15px;
        color: #302b27;
    }

    /* Primary button (override UIkit primary) */
    .uk-button-primary {
        background-color: #1b264f;
        border-color: #1b264f;
        color: #f5f3f5;
    }

    /* Secondary button styling */
    .uk-button-secondary, .secondary-btn {
        background-color: #274690;
        border-color: #274690;
        color: #f5f3f5;
    }

    /* Default UIkit button override for a cohesive look */
    .uk-button {
        border-radius: 4px;
        transition: background-color 0.3s ease, border-color 0.3s ease;
    }
    .uk-button-primary:hover{
        background-color: #2a6ec9 !important;
        /*transform: scale(1.05);*/
        box-shadow: 0 6px 16px rgba(0,0,0,0.4);
        color: #f5f3f5;
    }

    /* Hover and active states for primary buttons */
    .uk-button-primary:hover,
    .uk-button-primary:active {
        background-color: #172a59;
        border-color: #172a59;
    }

    /* Link styling */
    a {
        color: #576ca8;
        text-decoration: none;
    }

    a:hover {
        text-decoration: underline;
    }

    /* Dropdown styling (UIkit dropdown customization) */
    .uk-dropdown-nav li a {
        color: #302b27;
    }
    .container {
        /*width: 100%;*/
        /*height: 100%;*/
        /*margin: 30px auto;*/
        padding: 30px;
        border-radius: 20px;
        box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
        backdrop-filter: blur(8px);
    }

    .uk-dropdown-nav li.uk-nav-divider {
        border-bottom: 1px solid #576ca8;
    }

    .gap {
        gap: 2%;
    }

    /* Example badge or secondary text elements */
    .badge, .secondary-text {
        background-color: #274690;
        color: #f5f3f5;
        padding: 0.2em 0.6em;
        border-radius: 4px;
    }

    .floating-button {
        position: sticky ;
        top: 100px;
        left: 20px;
        width: 60px;
        height: 60px;
        background-color: #1b264f;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        box-shadow: 0 4px 12px rgba(0,0,0,0.3);
        transition: all 0.3s ease;
        z-index: 999;
        color: #f5f3f5;
    }
    .floating-button:hover {
        background-color: #274690;
        transform: scale(1.05);
        box-shadow: 0 6px 16px rgba(0,0,0,0.4);
        color: #f5f3f5;
    }


    /* Accent borders for forms and inputs */
    input, select, textarea {
        border: 1px solid #576ca8;
    }

    /* Override card header (if used) */
    .uk-card .uk-card-header {
        background-color: #1b264f;
        color: #f5f3f5;
    }

    /* Optional: style for the container holding the event ID section */
    .primary-color {
        color: #302b27;
    }

    /* Example modal header styling */
    .uk-modal-dialog .uk-modal-title {
        color: #1b264f;
    }

    .uk-heading-medium{
        width: 100%;
        margin:0 !important;
    }

    /* Winner selection styles */
    .winner-selection-container {
        display: flex;
        justify-content: flex-end;
        align-items: center;
        gap: 30px;
        margin-bottom: 30px;
        margin-top: 20px;
        padding-right: 20px;
        width: 100%;
    }

    .winner-dropdown, .winner-submit {
        display: inline-block;
    }

    #dropdownButton {
        min-width: 150px;
        cursor: default;

    }

    .uk-dropdown-nav {
        min-width: 150px;
    }

    .chevron-icon {
        margin-left: 10px;
        color: #f5f3f5;
        background-color: #576ca8;
        border-radius: 50%;
        padding: 5px;
        display: inline-flex;
        width: 24px;
        height: 24px;
        align-items: center;
        justify-content: center;
        transition: transform 0.3s ease, background-color 0.3s ease;
        cursor: pointer;
    }

    #dropdownButton {
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 10px 15px;
        border-radius: 25px;
    }

    .chevron-icon:hover {
        background-color: #2a6ec9;
        transform: scale(1.1);
    }
    .chevron-icon:active {
        transform: scale(0.95);
        background-color: #2a6ec9;
    }


    /* Estilos para los botones en el contenedor de selección de ganador */
    .winner-selection-container .uk-button {
        border-radius: 25px;
        border: 2px solid #1b264f;
        transition: all 0.3s ease;
    }

    .winner-submit .uk-button-primary {
        padding: 10px 22px;
    }

</style>