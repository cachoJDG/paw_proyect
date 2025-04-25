<%@ tag language="java" body-content="empty"%>
<%@ attribute name="modelAttribute" required="true" %>
<%@ attribute name="sessionId"      required="true" %>

<%@ taglib prefix="form"  uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!-- action = /session/{id}/events/create -->
<c:url value="/session/${sessionId}/events/create" var="postPath"/>

<form:form modelAttribute="${modelAttribute}" action="${postPath}" method="post"
           cssClass="create-event-form uk-form-stacked" onsubmit="disableSubmitButton(this);">

    <!-- Location -->
    <div class="uk-margin">
        <form:label path="location" cssClass="uk-form-label">
            <spring:message code="event.create.form.location"/>
        </form:label>
        <div class="uk-form-controls">
            <form:input path="location" cssClass="uk-input"/>
            <form:errors path="location" cssClass="formError" element="p"/>
        </div>
    </div>

    <!-- Date & time -->
    <div class="uk-margin">
        <form:label path="scheduledAt" cssClass="uk-form-label">
            <spring:message code="event.create.form.date"/>
        </form:label>
        <div class="uk-form-controls">
            <form:input path="scheduledAt" type="datetime-local" step="600" cssClass="uk-input"/>
            <form:errors path="scheduledAt" cssClass="formError" element="p"/>
        </div>
    </div>

    <!-- Participants -->
    <div class="uk-margin">
        <form:label path="max_participants" cssClass="uk-form-label">
            <spring:message code="event.create.form.max_people"/>
        </form:label>
        <div class="uk-form-controls">
            <form:input path="max_participants" type="number" cssClass="uk-input"/>
            <form:errors path="max_participants" cssClass="formError" element="p"/>
        </div>
    </div>

    <!-- Submit -->
    <div class="uk-text-center uk-margin-large-top">
        <input type="submit" value="<spring:message code='event.create.form.submit'/>"
               class="uk-button uk-button-primary"/>
    </div>
</form:form>

<script>
    function disableSubmitButton(form) {
        const createEventButton = form.querySelector('input[type="submit"]');
        if (createEventButton) {
            createEventButton.disabled=true;
        }
        return true;
    }
</script>
