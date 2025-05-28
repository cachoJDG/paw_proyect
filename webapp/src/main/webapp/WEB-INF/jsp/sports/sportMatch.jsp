<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags/uploadStats"%>
<%@ taglib prefix="l" tagdir="/WEB-INF/tags/layout"%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title><spring:message code="events.title" /></title>
    <jsp:include page="/WEB-INF/fragments/head.jsp"/>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">

    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css" />

    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit-icons.min.js"></script>


    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/global.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Layout/header.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/tennisMatch.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/footballMatch.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/Components/buttons.css"/>
</head>
<body>
<l:header user="${loggedUser}"/>
<c:choose>
    <c:when test="${session.sport == 'FOOTBALL'}">
        <t:footballMatch team1="${team1}" team2="${team2}" sessionId="${sessionId}" eventId="${eventId}" event="${event}" statsFormList="${statsFormList}"/>
    </c:when>
    <c:otherwise>
        <t:tennisMatch team1="${team1}" team2="${team2}" sessionId="${sessionId}" eventId="${eventId}" statsFormList="${statsFormList}"/>
    </c:otherwise>
</c:choose>
<c:if test="${session.sport == 'TENNIS'}">
<script src="${pageContext.request.contextPath}/js/components/tennisMatch.js"></script>
</c:if>
<script src="${pageContext.request.contextPath}/js/sessions/loadingbutton.js"></script>

</body>
</html>
