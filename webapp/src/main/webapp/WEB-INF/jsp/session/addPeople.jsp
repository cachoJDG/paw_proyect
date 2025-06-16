<%@ page language="java" contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="l" tagdir="/WEB-INF/tags/layout" %>

<!DOCTYPE html>
<html class="background-color">
<head>
    <meta charset="UTF-8" />
    <title><spring:message code="invite.users.title" /></title>
    <jsp:include page="/WEB-INF/fragments/head.jsp" />
    <link rel="stylesheet" href="<c:url value='/css/Utils/global.css'/>" />
    <link rel="stylesheet" href="<c:url value='/css/Layout/header.css'/>" />
    <link rel="stylesheet" href="<c:url value='/css/invite-users.css'/>" />
    <link rel="stylesheet" href="<c:url value='/css/Utils/Components/buttons.css'/>" />
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css" />
</head>
<body>
<l:header user="${loggedUser}" />

<div class="uk-container uk-margin-large-top">

    <!-- Toolbar -->
    <div class="uk-flex uk-flex-between uk-flex-middle uk-margin-bottom">
        <h1 class="uk-heading-line"><span><spring:message code="invite.people" /></span></h1>
    </div>
    <div class="back-button-container">
        <a href="${pageContext.request.contextPath}/session/${sessionId}/events/" class="back-button">
            <span uk-icon="icon: arrow-left"></span>
        </a>
    </div>

    <!-- Filter Row -->
<%--    <c:if test="${not empty friendsFeedback}">--%>
<%--        <div class="uk-alert uk-alert-${friendsFeedback == 'success' ? 'success' : friendsFeedback == 'NotFound' ? 'danger' : 'warning'}" uk-alert>--%>
<%--            <a class="uk-alert-close" uk-close></a>--%>
<%--            <p><spring:message code="friends.request.sent.${friendsFeedback}"/></p>--%>
<%--        </div>--%>
<%--    </c:if>--%>
    <c:if test="${not empty success}">
        <div class="uk-alert uk-alert-success" uk-alert>
            <a class="uk-alert-close" uk-close></a>
            <p><spring:message code="${success}" /></p>
        </div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="uk-alert uk-alert-danger"uk-alert>
            <a class="uk-alert-close" uk-close></a>
            <p><spring:message code="${error}" /></p>
        </div>
    </c:if>
    <div class="uk-flex uk-flex-middle uk-grid-small uk-margin-medium-bottom" uk-grid>
        <div class="uk-width-expand">
            <c:url var="inviteNewUrl" value="/session/${sessionId}/invite/new/" />
            <form:form action="${inviteNewUrl}" method="POST" modelAttribute="userInvitationForm">
                <label class="uk-form-label uk-text-muted">
                    <spring:message code="invite.email.title" />
                    <spring:message code="manage.people.search.placeholder" var="searchPlaceholder" />
                    <form:input class="uk-input uk-form-large" path="email" id="newEmail" type="text" placeholder="${searchPlaceholder}"/>
                    <form:errors path="email" cssClass="form-error" element="div" />
                </label>
        </div>
        <div class="uk-width-auto">
            <button class="uk-button primary-color on-primary-color primary-color-hover" type="submit"><spring:message code="invite.email.send" /></button>
        </div>
        </form:form>
    </div>

    <!-- Friends List Section -->
    <div class="uk-card uk-card-default uk-margin-medium-bottom">
        <div class="uk-card-header primary-color">
            <h3 class="uk-card-title on-primary-color"><spring:message code="invite.friends.title" /></h3>
        </div>

        <div class="uk-card-body">
            <c:choose>
                <c:when test="${empty friendsListToInvite}">
                    <div class="uk-alert-primary" uk-alert>
                        <p class="uk-text-center"><spring:message code="invite.friends.empty" /></p>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="uk-flex uk-flex-center uk-margin-large-top">
                        <ul class="uk-pagination">
                            <li class="${friendsPage <= 1 ? 'uk-disabled':''}">
                                <c:url var="prevU" value="/session/${sessionId}/add-people">
                                    <c:param name="friendsPage" value="${friendsPage-1}"/>
                                </c:url>
                                <a href="${prevU}" uk-pagination-previous></a>
                            </li>
                            <li class="${!hasNextFriendsPage ? 'uk-disabled':''}">
                                <c:url var="nextU" value="/session/${sessionId}/add-people">
                                    <c:param name="friendsPage" value="${friendsPage+1}"/>
                                </c:url>
                                <a href="${nextU}" uk-pagination-next></a>
                            </li>
                        </ul>
                    </div>
                    <c:url var="inviteFriendsUrl" value="/session/${sessionId}/invite/friends" />
                    <form action="${inviteFriendsUrl}" method="post">
                        <div class="uk-margin-bottom uk-text-right">
                            <button type="button" id="selectAllFriendsBtn" class="uk-button uk-button-default"
                                    data-select-text="<spring:message code="invite.friends.selectAll" />"
                                    data-deselect-text="<spring:message code="invite.friends.deselectAll" />">
                                <span uk-icon="icon: check"></span> <spring:message code="invite.friends.selectAll" />
                            </button>
                        </div>
                        <div class="uk-child-width-1-1 uk-child-width-1-2@s uk-child-width-1-3@m uk-grid-small uk-grid-match" uk-grid>
                            <c:forEach items="${friendsListToInvite}" var="friend">
                                <div>
                                    <div class="uk-card uk-card-default uk-card-small">
                                        <div class="uk-card-body">
                                            <div class="uk-flex uk-flex-middle">
                                                <div class="uk-margin-right">
                                                    <c:choose>
                                                        <c:when test="${not empty friend.profileImg}">
                                                            <img src="${pageContext.request.contextPath}/images/users/${friend.uId}"
                                                                 class="uk-border-circle" width="50" height="50" alt="Avatar" />
                                                        </c:when>
                                                        <c:otherwise>
                                                            <div class="uk-background-muted uk-border-circle uk-flex uk-flex-center uk-flex-middle"
                                                                 style="width: 50px; height: 50px;">
                                                                <span uk-icon="icon: user; ratio: 1.2"></span>
                                                            </div>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </div>
                                                <div class="uk-width-expand">
                                                    <h4 class="uk-margin-remove">${friend.firstName} ${friend.lastName}</h4>
                                                    <p class="uk-text-meta uk-margin-remove">${friend.mail}</p>
                                                </div>
                                                <div class="uk-margin-left">
<%--                                                    como se llaman siempre friendIds, te lo agarra como arrayList en el controller--%>
                                                    <input class="uk-checkbox" type="checkbox" name="friendIds" value="${friend.uId}">
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                </div>

                            </c:forEach>
                        </div>

                        <div class="uk-margin-medium-top uk-text-center">
                            <button type="submit" class="uk-button uk-button-primary primary-color on-primary-color primary-color-hover">
                                <span uk-icon="icon: users"></span> <spring:message code="invite.friends.send" />
                            </button>
                        </div>
                    </form>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

</div>

<script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit-icons.min.js"></script>
<script src="<c:url value='/js/inviteUsers.js'/>"></script>
</body>
</html>
