
<%@ tag language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ attribute name="team1" required="true" type="java.util.List" %>
<%@ attribute name="team2" required="true" type="java.util.List" %>

<table class="uk-table uk-table-divider uk-table-striped">
    <thead>
    <tr class="primary-color">
        <th class="on-primary-color"><spring:message code="event.stats.userMail" /></th>
        <th class="on-primary-color"><spring:message code="event.stats.team" /></th>
        <th class="on-primary-color"><spring:message code="event.stats.goals" /></th>
        <th class="on-primary-color"><spring:message code="event.stats.assists" /></th>
        <th class="on-primary-color"><spring:message code="event.stats.card_status" /></th>
        <th class="on-primary-color"><spring:message code="event.stats.minutes_played" /></th>
    </tr>
    </thead>
    <tbody>
    <c:forEach var="stat" items="${team1}">
        <tr>
            <td class="uk-text-bold uk-text-primary"><c:out value="${stat.user.mail}"/></td>
            <td><spring:message code="event.form.stats.team.option.1"/></td>
            <td><c:out value="${stat.event.goals}"/></td>
            <td><c:out value="${stat.event.assists}"/></td>
            <td>
                <c:choose>
                    <c:when test="${stat.event.cardStatus == 'yellow'}">
                        <span class="uk-label" style="background-color: #FFD700;">T</span>
                    </c:when>
                    <c:when test="${stat.event.cardStatus == 'red'}">
                        <span class="uk-label" style="background-color: #FF0000;">T</span>
                    </c:when>
                </c:choose>
            </td>
            <td><c:out value="${stat.event.minutesPlayed}"/></td>
        </tr>
    </c:forEach>

    <c:forEach var="stat" items="${team2}">
        <tr>
            <td class="uk-text-bold uk-text-primary"><c:out value="${stat.user.mail}"/></td>
            <td><spring:message code="event.form.stats.team.option.2"/></td>
            <td><c:out value="${stat.event.goals}"/></td>
            <td><c:out value="${stat.event.assists}"/></td>
            <td>
                <c:choose>
                    <c:when test="${stat.event.cardStatus == 'yellow'}">
                        <span class="uk-label" style="background-color: #FFD700;">T</span>
                    </c:when>
                    <c:when test="${stat.event.cardStatus == 'red'}">
                        <span class="uk-label" style="background-color: #FF0000;">T</span>
                    </c:when>
                </c:choose>
            </td>
            <td><c:out value="${stat.event.minutesPlayed}"/></td>
        </tr>
    </c:forEach>
    </tbody>
</table>