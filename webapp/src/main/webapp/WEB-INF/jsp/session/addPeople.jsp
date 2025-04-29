<%@ page language="java" contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>


<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title><spring:message code="invite.users.title"/></title>
    <link rel="stylesheet" href="<c:url value='/css/global.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/invite-users.css'/>">
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.7.6/dist/js/uikit.min.js"></script>
</head>
<body class="background-color">
<div class="container">
    <h1 class="on-background"><spring:message code="invite.users.header"/></h1>

    <div class="tab-container">
        <ul class="tab-list" uk-tab>
            <li class="tab-item active"><a href="#" onclick="showTab('existing-user')"><spring:message code="invite.users.existing"/></a></li>
            <li class="tab-item"><a href="#" onclick="showTab('new-user')"><spring:message code="invite.users.new"/></a></li>
        </ul>

        <div class="tab-content">
            <!-- Tab para usuarios existentes -->
            <div id="existing-user" class="tab-pane active">
                <c:url var="inviteExistingUrl" value="/session/${sessionId}/invite/existing/" />
                <form:form action="${inviteExistingUrl}" method="post" modelAttribute="userInvitationForm">
                    <form:hidden path="name"/>
                    <form:hidden path="message"/>
                    <div class="form-group">
                        <label for="email" class="on-background"><spring:message code="invite.users.email"/>:</label>
                        <form:input path="email" id="email" type="email" required="true" cssClass="form-control"/>
                    </div>
                    <div class="form-group">
                        <button type="submit" class="btn primary-color on-primary-color">
                            <spring:message code="invite.users.send"/>
                        </button>
                    </div>
                </form:form>
            </div>

            <!-- Tab para usuarios nuevos -->
            <div id="new-user" class="tab-pane">
                <c:url var="inviteNewUrl" value="/session/${sessionId}/invite/new/" />
                <form:form action="${inviteNewUrl}" method="post" modelAttribute="userInvitationForm">
                    <div class="form-group">
                        <label for="name" class="on-background"><spring:message code="invite.users.name"/>:</label>
                        <form:input path="name" id="name" required="true" cssClass="form-control"/>
                    </div>
                    <div class="form-group">
                        <label for="newEmail" class="on-background"><spring:message code="invite.users.email"/>:</label>
                        <form:input path="email" id="newEmail" type="email" required="true" cssClass="form-control"/>
                    </div>
                    <div class="form-group">
                        <label for="message" class="on-background"><spring:message code="invite.users.message"/>:</label>
                        <form:textarea path="message" id="message" rows="4" cssClass="form-control"/>
                    </div>
                    <div class="form-group">
                        <button type="submit" class="btn primary-color on-primary-color">
                            <spring:message code="invite.users.send"/>
                        </button>
                    </div>
                </form:form>
            </div>
        </div>
    </div>
</div>

<script>
    function showTab(tabId) {
        var tabPanes = document.getElementsByClassName('tab-pane');
        for (var i = 0; i < tabPanes.length; i++) {
            tabPanes[i].classList.remove('active');
        }

        document.getElementById(tabId).classList.add('active');

        var tabItems = document.getElementsByClassName('tab-item');
        for (var i = 0; i < tabItems.length; i++) {
            tabItems[i].classList.remove('active');
        }

        if (tabId === 'existing-user') {
            tabItems[0].classList.add('active');
        } else {
            tabItems[1].classList.add('active');
        }

        return false;
    }
</script>
</body>
</html>
