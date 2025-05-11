<%@ tag language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ attribute name="team1" required="true" type="java.util.List" %>
<%@ attribute name="team2" required="true" type="java.util.List" %>

<table class="uk-table uk-table-divider uk-table-striped">
    <thead>
    <tr class="primary-color">
        <th class="on-primary-color"><spring:message code="event.stats.userMail"/></th>
        <th class="on-primary-color"><spring:message code="event.stats.team"/></th>
        <th class="on-primary-color">Set 1</th>
        <th class="on-primary-color">Set 2</th>
        <th class="on-primary-color">Set 3</th>
        <th class="on-primary-color">Set 4</th>
        <th class="on-primary-color">Set 5</th>
        <th class="on-primary-color">Aces</th>
        <th class="on-primary-color"><spring:message code="session.stats.doubleFaults"/> </th>
    </tr>
    </thead>
    <tbody>
    <c:forEach var="stat" items="${team1}">
        <tr>
            <td class="uk-text-bold uk-text-primary"><c:out value="${stat.user.mail}"/></td>
            <td><spring:message code="event.form.stats.team.option.1"/></td>
            <td><c:out value="${stat.event.set1GamesWon}"/></td>
            <td><c:out value="${stat.event.set2GamesWon}"/></td>
            <td><c:out value="${stat.event.set3GamesWon}"/></td>
            <td><c:out value="${stat.event.set4GamesWon}"/></td>
            <td><c:out value="${stat.event.set5GamesWon}"/></td>
            <td><c:out value="${stat.event.aces}"/></td>
            <td><c:out value="${stat.event.doubleFaults}"/></td>
        </tr>
    </c:forEach>

    <c:forEach var="stat" items="${team2}">
        <tr>
            <td class="uk-text-bold uk-text-primary"><c:out value="${stat.user.mail}"/></td>
            <td><spring:message code="event.form.stats.team.option.2"/></td>
            <td><c:out value="${stat.event.set1GamesWon}"/></td>
            <td><c:out value="${stat.event.set2GamesWon}"/></td>
            <td><c:out value="${stat.event.set3GamesWon}"/></td>
            <td><c:out value="${stat.event.set4GamesWon}"/></td>
            <td><c:out value="${stat.event.set5GamesWon}"/></td>
            <td><c:out value="${stat.event.aces}"/></td>
            <td><c:out value="${stat.event.doubleFaults}"/></td>
        </tr>
    </c:forEach>
    </tbody>
</table>