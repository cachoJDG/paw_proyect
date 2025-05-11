<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<html class="background-color">
<head>
    <title><spring:message code="editGroup.title"/></title>
    <jsp:include page="/WEB-INF/fragments/head.jsp"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/global.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Events/createEvent.css"/>

    <!-- UIkit CSS -->
    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css"/>
    <!-- UIkit JS -->
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit-icons.min.js"></script>
</head>

<body>
<div class="uk-container uk-margin-large-top">
    <div class="uk-card uk-card-default uk-card-body uk-width-1-2@m uk-margin-auto uk-border-rounded uk-box-shadow-large">
        <div class="uk-flex uk-flex-between uk-flex-middle">
            <h2 class="uk-card-title text-primary-color uk-text-bold"><spring:message code="editGroup.header"/></h2>
            <a href="${pageContext.request.contextPath}/session/${sessionId}/events/" class="uk-icon-button" uk-icon="close"></a>
        </div>

        <c:url value="/session/${sessionId}/edit" var="postUrl"/>
        <form:form modelAttribute="editGroupForm" action="${postUrl}" method="post"
                   class="uk-form-stacked" onsubmit="disableSubmitButton(this);">

            <form:hidden path="sessionID" value="${sessionId}"/>
            <form:errors cssClass="form-error global-error" element="div" />
            <%-- Group Name --%>
            <div class="uk-margin">
                <form:label path="groupName" cssClass="uk-form-label">
                    <spring:message code="session.create.form.groupname"/>
                </form:label>
                <div class="uk-form-controls">
                    <div class="uk-inline uk-width-1-1">
                        <span class="uk-form-icon" uk-icon="icon: tag"></span>
                        <form:input path="groupName" cssClass="uk-input"/>
                    </div>
                    <form:errors path="groupName" cssClass="uk-text-danger uk-text-small" element="p"/>
                </div>
            </div>

            <%-- Description --%>
            <div class="uk-margin">
                <form:label path="description" cssClass="uk-form-label">
                    <spring:message code="session.create.form.description"/>
                </form:label>
                <div class="uk-form-controls">
                    <div class="uk-inline uk-width-1-1">
                        <span class="uk-form-icon" uk-icon="icon: file-text"></span>
                        <form:input path="description" cssClass="uk-input"/>
                    </div>
                    <form:errors path="description" cssClass="uk-text-danger uk-text-small" element="p"/>
                </div>
            </div>

            <div class="uk-margin">
                <form:label path="location" cssClass="uk-form-label">
                    <spring:message code="session.filters.location"/>
                </form:label>
                <div class="uk-form-controls">
                    <div class="uk-inline uk-width-1-1">
                        <span class="uk-form-icon" uk-icon="icon: location"></span>
                        <form:select path="location" cssClass="uk-select uk-select-correction">
                            <spring:message var="locationHint" code="session.create.form.location"/>
                            <form:option value="" label="${locationHint}"/>
                            <c:forEach items="${locations}" var="loc">
                                <form:option value="${loc.displayName}" label="${loc.displayName}"/>
                            </c:forEach>
                        </form:select>
                    </div>
                    <form:errors path="location" cssClass="uk-text-danger uk-text-small" element="p"/>
                </div>
            </div>


            <%-- Max Players --%>
            <div class="uk-margin">
                <form:label path="maxPlayers" cssClass="uk-form-label">
                    <spring:message code="session.create.form.maxplayers"/>
                </form:label>
                <div class="uk-form-controls">
                    <div class="uk-inline uk-width-1-1">
                        <span class="uk-form-icon" uk-icon="icon: users"></span>
                        <form:input path="maxPlayers" type="number" cssClass="uk-input"/>
                    </div>
                    <form:errors path="maxPlayers" cssClass="uk-text-danger uk-text-small" element="p"/>

                    <c:if test="${not empty currentParticipants}">
                        <p class="uk-text-meta uk-margin-small-top">
                            <spring:message code="editGroup.currentParticipants" arguments="${currentParticipants}"/>
                        </p>
                    </c:if>
                </div>
            </div>

            <div class="uk-margin uk-text-center">
                <a href="${pageContext.request.contextPath}/session/${sessionId}/events/"
                   class="uk-button uk-button-default uk-border-pill uk-margin-right">
                    <span uk-icon="icon: close" class="uk-margin-small-right"></span>
                    <spring:message code="form.cancel"/>
                </a>
                <button type="submit" class="uk-button primary-color on-primary-color uk-border-pill">
                    <span uk-icon="icon: check" class="uk-margin-small-right"></span>
                    <spring:message code="form.submit"/>
                </button>
            </div>
        </form:form>
    </div>
</div>

<script>
    function disableSubmitButton(form) {
        var submitButton = form.querySelector('button[type="submit"]');
        if (submitButton) {
            submitButton.disabled = true;
            submitButton.innerHTML = '<div uk-spinner></div> <spring:message code="form.processing"/>';
        }
        return true;
    }
</script>
</body>
</html>