<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
  <%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <html>

    <head>
      <jsp:include page="/WEB-INF/fragments/head.jsp"/>
      <title>
        <spring:message code="404.title" />
      </title>
      <jsp:include page="/WEB-INF/fragments/head.jsp" />
      <link href="https://fonts.googleapis.com/css2?family=Russo+One&family=Orbitron:wght@500&display=swap"
        rel="stylesheet">
      <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/css/ErrorPages/error.css">
    </head>

    <body>
      <div class="container">
        <h1 class="floating">
          <spring:message code="404.header" />
        </h1>
        <h2>
          <spring:message code="404.message" />
        </h2>
        <p>
          <spring:message code="404.posmessage" />
        </p>
        <a href="javascript:void(0);" onclick="window.history.back();" class="back-home">
          <spring:message code="404.goback" />
        </a>
      </div>
    </body>

    </html>