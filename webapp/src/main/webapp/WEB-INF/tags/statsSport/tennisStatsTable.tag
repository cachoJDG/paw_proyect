<%@ tag description="Tabla de estadísticas de sesión para tenis" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ attribute name="statsList" required="true" type="java.util.List" %>

<c:choose>
    <c:when test="${not empty statsList}">
        <table class="uk-table uk-table-divider uk-table-striped">
            <thead>
            <tr class="primary-color">
                <th class="on-primary-color"><spring:message code="session.stats.userMail"/></th>
                <th class="on-primary-color"><spring:message code="session.stats.gamesWon"/></th>
                <th class="on-primary-color"><spring:message code="session.stats.gamesLost"/></th>
                <th class="on-primary-color"><spring:message code="session.stats.setsWon"/></th>
                <th class="on-primary-color"><spring:message code="session.stats.setsLost"/></th>
<%--                <th class="on-primary-color"><spring:message code="session.stats.set5"/></th>--%>
                <th class="on-primary-color"><spring:message code="session.stats.aces"/></th>
                <th class="on-primary-color"><spring:message code="session.stats.doubleFaults"/></th>
<%--                Son como los de futbol los de aca abajo--%>
                <th class="on-primary-color"><spring:message code="session.stats.wins"/></th>
                <th class="on-primary-color"><spring:message code="session.stats.defeats"/></th>
                <th class="on-primary-color"><spring:message code="session.stats.winrate"/></th>
                <th class="on-primary-color"><spring:message code="session.stats.participations"/></th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="stat" items="${statsList}">
                <tr>
                    <td class="uk-text-bold uk-text-primary"><c:out value="${stat.user.mail}"/></td>
                    <td><c:out value="${stat.sessionStats.gamesWon}"/></td>
                    <td><c:out value="${stat.sessionStats.gamesLost}"/></td>
                    <td><c:out value="${stat.sessionStats.setsWon}"/></td>
                    <td><c:out value="${stat.sessionStats.setsLost}"/></td>
<%--                    <td><c:out value="${stat}"/></td>--%>
                    <td><c:out value="${stat.sessionStats.aces}"/></td>
                    <td><c:out value="${stat.sessionStats.doubleFaults}"/></td>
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
