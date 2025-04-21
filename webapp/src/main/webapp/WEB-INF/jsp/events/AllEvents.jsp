<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="l" tagdir="/WEB-INF/tags/layout" %>

<html>

<head>
    <title>
        <spring:message code="events.title"/>
    </title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/global.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Events/allEvents.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Events/events.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Layout/header.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/Components/buttons.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Events/groupComponent.css"/>
    <!-- UIkit CSS -->
    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css"/>
    <!-- UIkit JS -->
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit-icons.min.js"></script>
</head>

<body class="background-color">
<l:header user="${loggedUser}"/>

<div class="container events-page">
    <div class="back-button-container">
        <a href="${pageContext.request.contextPath}/session/"
           class="back-button">
            <span uk-icon="icon: arrow-left"></span>
        </a>
    </div>
    <div>
        <h1 class="session-title">
            <c:out value="${s_name}"/>
        </h1>
    </div>
    <ul uk-tab>
        <li class="uk-active"><a href="#">Matches</a></li>
        <li><a href="#">Details</a></li>
        <li><a href="#">Stats</a></li>
    </ul>

    <!-- Tab Content Switcher -->
    <ul class="uk-switcher">

        <!-- Tab Matches Content -->

        <li>
            <div class="uk-flex uk-flex-row uk-flex-between">
                <div>
                    <c:if test="${isCreator}">
                        <a href="<c:url value='/session/${sessionId}/events/create'/>"
                           class="uk-button uk-button-primary join-btn create-match-btn">
                            <spring:message code="event.create"/>
                        </a>
                    </c:if>

                    <div>
                        <div class="events-content">
                            <div class="events-grid">
                                <c:forEach var="event" items="${events}">
                                    <t:eventCard event="${event}" sessionId="${sessionId}" canJoin="${isUserInSession}"/>
                                </c:forEach>
                            </div>
                        </div>
                    </div>
                </div>
                <!-- Fixed group component -->
                <div class="group-component-container">
                    <t:groupComponent creatorEmail="${creatorEmail}" sessionId="${sessionId}"
                                      isUserInSession="${isUserInSession}"/>
                </div>
            </div>


        </li>

        <!-- Tab Details Content -->

        <li>
            <div class="uk-flex uk-flex-row uk-flex-between">
                <div>
                    <c:if test="${isCreator}">
                        <a href="<c:url value='/session/${sessionId}/events/create'/>"
                           class="pencil-button">
                            <span uk-icon="icon: pencil"></span>
                        </a>
                    </c:if>

                    <div>
                        <div class="details-tab-group-info">
                            <c:out value="${s_description}"/> <br/>
                            <c:set var="safeLocation"><c:out value="${s_location}"/></c:set>
                            <c:set var="safeDateCreated"><c:out value="${s_date_created}"/></c:set>
                            <spring:message code="session.details.location" arguments="${safeLocation}"/><br/>
                            <spring:message code="session.details.date" arguments="${safeDateCreated}"/><br/>
                            <span class="uk-badge players-badge primary-color"><c:out value ="${s_players}/${s_maxPlayers}"/> <span uk-icon="icon: users; ratio: 1"></span></span>
                        </div>

                        <h1><spring:message code="session.details.members"/></h1>

                        <div>
                            <c:forEach var="user" items="${playersList}">
                                <div class="uk-margin-bottom uk-flex-row uk-flex-between">
<%--                                    <t:userCard user="${user}" sessionId="${sessionId}"/>--%>
                                    <img src="<spring:url value='${pageContext.request.contextPath}/images/users/${user.u_id}'/>"
                                         alt="Fallback image"
                                         width="55" height="55"
                                         style="border-radius: 50%; object-fit: cover; margin-right: 10px"
                                         onerror="this.onerror=null; this.src='<spring:url value='${pageContext.request.contextPath}/images/logo.png' />';"/>
                                    <c:out value="${user.mail}"/>
                                </div>
                            </c:forEach>
                        </div>
                    </div>
                </div>

                <!-- Fixed group component -->
                <div class="group-component-container">
                    <t:groupComponent creatorEmail="${creatorEmail}" sessionId="${sessionId}"
                                      isUserInSession="${isUserInSession}"/>
                </div>
            </div>
        </li>

        <!-- Tab Stats Content -->

        <li>
            <div class="uk-overflow-auto">
                <h2 class="stats-title"><spring:message code="session.stats.title"/></h2>
                <c:choose>
                    <c:when test="${not empty s_userWithStats}">
                        <table class="uk-table uk-table-divider uk-table-striped">
                            <thead>
                            <tr class="primary-color ">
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
                            <c:forEach var="stat" items="${s_userWithStats}">
                                <tr>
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
            </div>
        </li>
    </ul>
</div>

</body>

</html>

<script>
    const sessionId = "${sessionId}";
    const canJoinMatch = "${isUserInSession}";

    document.addEventListener('DOMContentLoaded', function() {
        const joinBtnList = document.querySelectorAll('.join-match-btn');

        if (canJoinMatch === 'false') {
            joinBtnList.forEach(button => {
                button.classList.add('uk-disabled');
                button.disabled = true;
            });
        }
    });

</script>

<script src="${pageContext.request.contextPath}/js/allEventHandler.js?v=1.0"></script>