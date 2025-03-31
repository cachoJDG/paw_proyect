<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<html>
<head>
    <link rel="stylesheet" href="<c:url value="${pageContext.request.contextPath}/css/main.css"/>" />
    <title>SessionDetails</title>
</head>
<body>
<%--<h1>FALTA i18n !!!!!!</h1>--%>
<%--<h2>Sport: ${sessionDetails.session.sport}</h2>--%>
<%--<h5>Description: ${sessionDetails.session.description}</h5>--%>
<%--<h5>Location: ${sessionDetails.session.location}</h5>--%>
<%--<h5>Max Players: ${sessionDetails.session.max_players}</h5>--%>
<%--<h5>Date Created: ${sessionDetails.session.date_created}</h5>--%>
<%--<h1>Created By: ${sessionDetails.creator.username}</h1>--%>
<%--<h1>Session ID: ${sessionDetails.session.s_id}</h1>--%>
<%--<h1>Creator ID: ${sessionDetails.creator.id}</h1>--%>
<h2><spring:message code="session.details.sport" arguments="${sessionDetails.session.sport}"/></h2>
<h5><spring:message code="session.details.description" arguments="${sessionDetails.session.description}"/></h5>
<h5><spring:message code="session.details.location" arguments="${sessionDetails.session.location}"/></h5>
<h5><spring:message code="session.details.maxPlayers" arguments="${sessionDetails.session.max_players}"/></h5>
<h5><spring:message code="session.details.date" arguments="${sessionDetails.session.date_created}"/></h5>
<h1><spring:message code="session.details.createdBy" arguments="${sessionDetails.creator.username}"/></h1>
</body>
</html>
