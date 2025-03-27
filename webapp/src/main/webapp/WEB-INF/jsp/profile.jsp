<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <link href="${pageContext.request.contextPath}/css/main.css" rel="stylesheet">
</head>
<body>
<h2>Hello <c:out value="${user.username}" escapeXml="true"/></h2>
<h2>ID: <c:out value="${user.id}" escapeXml="true"/></h2>
</body>
</html>
