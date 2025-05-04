
<%@ tag description="Tabla de estadísticas de sesión para fútbol" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ attribute name="statsList" required="true" type="java.util.List" %>


<c:choose>

    <c:when test="${not empty statsList}">
        <table class="uk-table uk-table-divider uk-table-striped">
            <thead>
            <tr class="primary-color">
                <th class="on-primary-color"><spring:message code="session.stats.userMail"/></th>
                <th class="on-primary-color"><spring:message code="session.stats.goals"/></th>
                <th class="on-primary-color"><spring:message code="session.stats.assists"/></th>
                <th class="on-primary-color"><spring:message code="session.stats.yellow_cards"/></th>
                <th class="on-primary-color"><spring:message code="session.stats.red_cards"/></th>
                <th class="on-primary-color"><spring:message code="session.stats.wins"/></th>
                <th class="on-primary-color"><spring:message code="session.stats.defeats"/></th>
                <th class="on-primary-color"><spring:message code="session.stats.winrate"/></th>
                <th class="on-primary-color"><spring:message code="session.stats.participations"/></th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="stat" items="${statsList}">
                <tr class="text-primary-color">
                    <td class="uk-text-bold uk-text-primary"><c:out value="${stat.user.mail}"/></td>
                    <td><c:out value="${stat.sessionStats.goals}"/></td>
                    <td><c:out value="${stat.sessionStats.assists}"/></td>
                    <td><c:out value="${stat.sessionStats.yellow_cards}"/></td>
                    <td><c:out value="${stat.sessionStats.red_cards}"/></td>
                    <td><c:out value="${stat.sessionStats.wins}"/></td>
                    <td><c:out value="${stat.sessionStats.defeats}"/></td>
                    <td><c:out value="${stat.sessionStats.winrate}"/>%</td>
                    <td><c:out value="${stat.sessionStats.participations}"/></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:when>
    <c:otherwise>
        <div class="uk-alert-primary uk-padding" uk-alert>
            <p><spring:message code="session.stats.noStats"/></p>
        </div>
    </c:otherwise>
</c:choose>
