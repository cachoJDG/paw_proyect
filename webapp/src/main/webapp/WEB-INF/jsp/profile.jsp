<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<html>
<head>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/main.css" />
    <jsp:include page="/WEB-INF/fragments/head.jsp" />

</head>
<body>
<h2><spring:message code="user.greeting" arguments="${user.mail}"/></h2>
<h5><spring:message code="user.id" arguments="${user.u_id}"/></h5>
</body>
</html>