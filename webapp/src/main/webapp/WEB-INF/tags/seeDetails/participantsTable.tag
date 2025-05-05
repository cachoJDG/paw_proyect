<%@ tag language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ attribute name="team1" required="true" type="java.util.List" %>
<%@ attribute name="team2" required="true" type="java.util.List" %>

<table class="uk-table uk-table-divider uk-table-striped">
    <thead>
    <tr class="primary-color">
        <th class="on-primary-color">#</th>
        <th class="on-primary-color"><spring:message code="event.stats.userMail"/></th>
        <th class="on-primary-color"><spring:message code="profile.firstName"/></th>
        <th class="on-primary-color"><spring:message code="profile.lastName"/></th>
    </tr>
    </thead>
    <tbody>
    <c:forEach var="userStat" items="${team1}" varStatus="status1">
        <tr>
            <td>${status1.index + 1}</td>
            <td><c:out value="${userStat.user.mail}"/></td>
            <td><c:out value="${userStat.user.firstName}"/></td>
            <td><c:out value="${userStat.user.lastName}"/></td>
        </tr>
    </c:forEach>
    <c:forEach var="userStat" items="${team2}" varStatus="status2">
        <tr>
            <td>${team1.size() + status2.index + 1}</td>
            <td><c:out value="${userStat.user.mail}"/></td>
            <td><c:out value="${userStat.user.firstName}"/></td>
            <td><c:out value="${userStat.user.lastName}"/></td>
        </tr>
    </c:forEach>
    </tbody>
</table>