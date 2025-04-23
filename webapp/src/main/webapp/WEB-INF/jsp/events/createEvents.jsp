<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="l" tagdir="/WEB-INF/tags/layout" %>
<html class="background-color">
<head>
    <title><spring:message code="event.create.title" /></title>
    <jsp:include page="/WEB-INF/fragments/head.jsp" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Events/createEvent.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/global.css" />
    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css"/>

    <!-- UIkit JS -->
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit-icons.min.js"></script>

</head>

<body>
<%--<l:header user="${loggedUser}"/>--%>

<div class="uk-container uk-margin-large-top">
    <div class="uk-card uk-card-default uk-card-body uk-width-1-2@m uk-margin-auto uk-border-rounded uk-box-shadow-large event-card">
        <div class="uk-flex uk-flex-between uk-flex-middle">
            <h2 class="uk-card-title text-primary-color uk-text-bold"><spring:message code="event.create.title" /></h2>
            <a href="${pageContext.request.contextPath}/session/${sessionId}/events/" class="uk-icon-button" uk-icon="close"></a>
        </div>
        <p class="uk-text-meta"><spring:message code="event.create.subtitle" /></p>

        <c:url value="/session/${sessionId}/events/create" var="postPath" />
        <form:form modelAttribute="eventCreateForm" action="${postPath}" method="post" onsubmit="disableSubmitButton(this);" class="uk-form-stacked">

            <!-- Location -->
            <div class="uk-margin">
                <form:label path="location" cssClass="uk-form-label">
                    <spring:message code="event.create.form.location" />
                </form:label>
                <div class="uk-form-controls">
                    <div class="uk-inline uk-width-1-1">
                        <span class="uk-form-icon" uk-icon="icon: location"></span>
                        <spring:message var="locationHint" code="event.create.form.hint.location"/>
                        <form:input type="text" path="location" cssClass="uk-input" placeholder="${locationHint}" />
                    </div>
                    <form:errors path="location" cssClass="uk-text-danger uk-text-small" element="p" />
                </div>
            </div>

            <!-- Date and Time -->
            <div class="uk-margin">
                <form:label path="scheduledAt" cssClass="uk-form-label">
                    <spring:message code="event.create.form.date" />
                </form:label>
                <div class="uk-form-controls">
                    <div class="uk-inline uk-width-1-1">
                        <span class="uk-form-icon" uk-icon="icon: calendar"></span>
                        <form:input type="datetime-local" path="scheduledAt" step="600" cssClass="uk-input" />
                    </div>
                    <form:errors path="scheduledAt" cssClass="uk-text-danger uk-text-small" element="p" />
                </div>
            </div>

            <!-- Participants -->
            <div class="uk-margin">
                <c:choose>
                <c:when test="${isFootball}">
                <form:label path="max_participants" cssClass="uk-form-label">
                    <spring:message code="event.create.form.max_people" />
                </form:label>
                <div class="uk-form-controls">
                    <div class="uk-inline uk-width-1-1">
                        <span class="uk-form-icon" uk-icon="icon: users"></span>
                        <form:input type="number" path="max_participants" cssClass="uk-input" min="2" />
                    </div>
                    <form:errors path="max_participants" cssClass="uk-text-danger uk-text-small" element="p" />
                </div>
                </c:when>
                    <c:otherwise>
                        <form:label path="max_participants" cssClass="uk-form-label">
                            <spring:message code="event.create.form.tennis_max_people" />
                        </form:label>
                        <form:select path="max_participants" cssClass="uk-select">
                            <form:option value="2"><spring:message code="event.create.form.tennis_singles" /></form:option>
                            <form:option value="4"><spring:message code="event.create.form.tennis_doubles" /></form:option>
                        </form:select>
                        <form:errors path="max_participants" cssClass="uk-text-danger uk-text-small" element="p" />
                    </c:otherwise>
                </c:choose>
            </div>

            <!-- Submit -->
            <div class="uk-margin uk-text-center">
                <button type="submit" class="uk-button primary-color on-primary-color uk-button-large uk-border-pill">
                    <span uk-icon="icon: plus-circle" class="uk-margin-small-right"></span>
                    <spring:message code="event.create.form.submit" />
                </button>
            </div>
        </form:form>
    </div>
</div>

<script>
    function disableSubmitButton(form) {
        const submitButton = form.querySelector('button[type="submit"]');
        if (submitButton) {
            submitButton.disabled = true;
            submitButton.classList.add('uk-disabled');
        }
        return true;
    }

    document.addEventListener('DOMContentLoaded', function() {
        const dateInput = document.querySelector('input[name="scheduledAt"]');

            const maxPlayersInput = document.querySelector('input[name="max_participants"]');
            document.querySelector('form').addEventListener('submit', function() {
                if (!maxPlayersInput.value || maxPlayersInput.value.trim() === '') {
                    maxPlayersInput.value = '0';
                }
            })
        dateInput.addEventListener('change', () => {
            const date = new Date(dateInput.value);

            if (!isNaN(date.getTime())) {
                let minutes = date.getMinutes();
                let remainder = minutes % 10;

                if (remainder !== 0) {
                    if (remainder < 5) {
                        minutes -= remainder;
                    } else {
                        minutes += (10 - remainder);
                    }

                    date.setMinutes(minutes);
                    date.setSeconds(0);
                    date.setMilliseconds(0);

                    const offsetMinutes = date.getTimezoneOffset();
                    date.setMinutes(date.getMinutes() - offsetMinutes);
                    const iso = date.toISOString().slice(0, 16);
                    dateInput.value = iso;
                }
            }
        });
    });
</script>
</body>
</html>