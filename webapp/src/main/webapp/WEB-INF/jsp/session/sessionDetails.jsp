<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
        <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
            <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
                <html>

                <head>
                    <title>
                        <spring:message code="session.details.title" />
                    </title>
                    <jsp:include page="/WEB-INF/fragments/head.jsp" />
                    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Sessions/allSessions.css" />
                    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/session_details.css" />
                    <!-- UIkit CSS -->
                    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css" />

                    <!-- UIkit JS -->
                    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit.min.js"></script>
                    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit-icons.min.js"></script>
                    <title>SessionDetails</title>
                </head>

                <body>
                    <header>
                        <h1 class="uk-heading-bullet uk-text-bold uk-text-primary">
                            <c:out value="${session.sport}" />
                        </h1>
                    </header>

                    <!-- Botón de volver -->
                    <div class="uk-container uk-margin-small-top uk-text-left">
                        <a href="<c:url value='/session/' />" class="uk-button uk-button-default uk-button-small">
                            <spring:message code="session.details.back" />
                        </a>
                    </div>

                    <img src="<spring:url value='/image/session/${sessionDetails.session.s_id}'/>" alt="Session Image" class="session-image"/>

                    <div class="sessions-grid">
                        <div class="session-header"
                        <form:form method="POST" action="image/session/${sessionDetails.session.s_id}" enctype="multipart/form-data">
                            <p>Select a file to upload</p>
                            <input type="file" name="image" />
                            <input type="submit" value="Submit" />


                        </form:form>
                    </div>

                    <div class="container-details">
                        <div class="sessions-grid">
                            <div class="session-header">
                                <p class="desc">
                                    <c:out value="${sessionDetails.session.description}" />
                                </p>
                                <p><strong>
                                        <spring:message
                                            code="session.create.form.sport.${fn:toLowerCase(sessionDetails.session.sport)}" />
                                    </strong></p>
                                <p><strong>
                                        <spring:message code="session.details.location"
                                            arguments="${sessionDetails.session.location}" />
                                    </strong></p>
                                <p><strong>
                                        <spring:message code="session.details.maxPlayers"
                                            arguments="${sessionDetails.session.max_players}" />
                                    </strong></p>
                                <p><strong>
                                        <spring:message code="session.details.date"
                                            arguments="${sessionDetails.session.date_created}" />
                                    </strong></p>
                                <p class="creator">
                                    <spring:message code="session.details.createdBy"
                                        arguments="${sessionDetails.creator.mail}" />
                                </p>
                            </div>
                            <div class="sessions-header">
                                <h2>Submitted File</h2>
                                <table>
                                    <tr>
                                        <td>OriginalFileName:</td>
                                        <td>${sessionImage.originalFilename}</td>
                                    </tr>
                                    <tr>
                                        <td>Type:</td>
                                        <td>${sessionImage.contentType}</td>
                                    </tr>
                                </table>
                            </div>
                            <div class="participant-container">
                                <div class="participants">
                                    <h2 class="details-title">
                                        <spring:message code="session.details.participants" />
                                    </h2>
                                    <ul>
                                        <c:forEach var="participant" items="${participants}">
                                            <li>
                                                <div class="participant">
                                                    <a href="<c:url value='/${participant.u_id}' />"
                                                        class="details-link">${participant.mail}➔</a>
                                                </div>
                                            </li>
                                        </c:forEach>
                                    </ul>
                                </div>
                            </div>
                        </div>
                    </div>

                </body>

                </html>