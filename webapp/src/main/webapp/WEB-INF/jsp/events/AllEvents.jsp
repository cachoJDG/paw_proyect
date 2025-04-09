<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
            <%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
                <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
                    <html>

                    <head>
                        <title>
                            <spring:message code="events.title" />
                        </title>
                        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/allEvents.css" />
                    </head>

                    <body>
                        <header>
                            <h1>
                                <spring:message code="events.subtitle" />
                            </h1>
                        </header>

                        <div class="container">
                            <button class="create-event-btn"
                                onclick="window.location.href='<c:url value='/session/${sessionId}/events/create'/>'">
                                <spring:message code="event.createNewEvent" />
                            </button>
                            <a href="<c:url value='/session/' />" class="back-btn">
                                <spring:message code="session.details.back"/>
                            </a>
                            <div class="events-grid">
                                <c:forEach var="event" items="${events}">
                                    <t:eventCard event="${event}" sessionId="${sessionId}" />
                                </c:forEach>
                            </div>
                        </div>
                    </body>

                    </html>