<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<html>
<head>
    <title><spring:message code="event.create.title" /></title>

    <!-- Favicon y configuraciones comunes -->
    <jsp:include page="/WEB-INF/fragments/head.jsp" />

    <!-- Estilos específicos -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Events/allEvents.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Events/createEvent.css" />

</head>
<body>
<div class="container">
    <div class="form-card">
        <h2><spring:message code="event.create.title" /></h2>
        <h4><spring:message code="event.create.subtitle" /></h4>

        <c:if test="${not empty errorMessage}">
            <div class="error-message">${errorMessage}</div>
        </c:if>

        <c:url value="/session/${sessionId}/events/create" var="postPath" />
        <form:form modelAttribute="eventCreateForm" action="${postPath}" method="post"  onsubmit="disableSubmitButton(this);">

            <!-- Location -->
            <div class="form-group">
                <form:label path="location">
                    <spring:message code="event.create.form.location" />
                </form:label>
                <form:input type="text" path="location" />
                <form:errors path="location" cssClass="formError" element="p" />
            </div>

            <!-- Date and Time -->
            <div class="form-group">
                <form:label path="scheduledAt">
                    <spring:message code="event.create.form.date" />
                </form:label>
                <form:input type="datetime-local" path="scheduledAt" step="600" />
                <form:errors path="scheduledAt" cssClass="formError" element="p" />
            </div>

            <!-- Participants -->
            <div class="form-group">
                <form:label path="max_participants">
                    <spring:message code="event.create.form.max_people" />
                </form:label>

                <c:choose>
                    <c:when test="${isFootball}">
                        <form:input type="number" path="max_participants"/>
                    </c:when>
                    <c:otherwise>
                        <form:select path="max_participants">
                            <form:option value="2">Singles </form:option>
                            <form:option value="4">Doubles</form:option>
                        </form:select>
                    </c:otherwise>
                </c:choose>
                <form:errors path="max_participants" cssClass="formError" element="p" />
            </div>

            <!-- Submit -->
            <div class="form-group center-submit">
                <input type="submit" value="<spring:message code='event.create.form.submit' />" />
            </div>
        </form:form>
    </div>
</div>

<!-- Default value fallback for participants -->
<script>

    function disableSubmitButton(form) {
        const submitButton = form.querySelector('input[type="submit"]');
        if (submitButton) {
            submitButton.disabled = true;
        }
        return true; // Para continuar con el envío del formulario
    }

    document.addEventListener('DOMContentLoaded', function() {
        const maxPlayersInput = document.querySelector('input[name="max_participants"]');
        const dateInput = document.querySelector('input[name="scheduledAt"]');

        document.querySelector('form').addEventListener('submit', function() {
            if (!maxPlayersInput.value || maxPlayersInput.value.trim() === '') {
                maxPlayersInput.value = '0';
            }
        });

        dateInput.addEventListener('change', () => {
            const date = new Date(dateInput.value);

            if (!isNaN(date.getTime())) {
                let minutes = date.getMinutes();
                let remainder = minutes % 10;

                if (remainder !== 0) {
                    // Redondear al múltiplo más cercano de 10
                    if (remainder < 5) {
                        minutes -= remainder;
                    } else {
                        minutes += (10 - remainder);
                    }

                    date.setMinutes(minutes);
                    date.setSeconds(0);
                    date.setMilliseconds(0);

                    const offsetMinutes = date.getTimezoneOffset();

                    // Restar el offset para pasar de UTC a hora local
                    date.setMinutes(date.getMinutes() - offsetMinutes);

                    // Ahora sí podemos usar toISOString
                    const iso = date.toISOString().slice(0, 16);
                    dateInput.value = iso;
                }
            }
        });

    });
</script>
</body>
</html>
