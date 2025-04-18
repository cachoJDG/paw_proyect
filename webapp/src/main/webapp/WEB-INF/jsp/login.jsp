<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="l" tagdir="/WEB-INF/tags/layout" %>

<html>

<head>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/login.css" />

  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Layout/header.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/global.css" />

  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css" />
  <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit.min.js"></script>
  <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit-icons.min.js"></script>

  <title>
    <spring:message code="login.title" />
  </title>
</head>

      <body>
      <l:header user="${loggedUser}" />
        <div class="form-container">
          <h2 class="form-title">
            <spring:message code="login.title" />
          </h2>

          <!--
    Para spring security, el formulario de login lo hacemos con un form html, no un form:form de spring. Este
    formulario no es manejado por nosotros pero interceptado por spring-security. Ver webapp.config.WebAuthConfig.java
-->
          <c:url var="loginUrl" value="/login" />
          <form action="${loginUrl}" method="post">

            <div class="form-group">
              <spring:message code="login.form.email" />
              <label class="form-label">
                <spring:message var="userHint" code="login.form.hint.email" />
                <input class="form-input" type="text" name="username" placeholder="${userHint}" />
              </label>
            </div>


            <div class="form-group">
              <spring:message code="login.form.password" />

              <label class="form-label">

                <spring:message var="passwordHint" code="login.form.hint.password" />

                <input class="form-input" type="password" name="password" placeholder="${passwordHint}" />
              </label>

            </div>

            <div>
              <label>
                <spring:message code="login.form.rememberme" />
                <input type="checkbox" name="rememberme" />
              </label>
              <c:if test="${error != null}">
            </div>
            <label class="form-error">
              <spring:message code="login.form.loginError" />
            </label>
            <div>
              </c:if>

            </div>

            <div class="form-register-link">
              <span>
                <spring:message code="login.form.noaccount" />
              </span>
              <a href="${pageContext.request.contextPath}/register" class="form-btn-back">
                <spring:message code="login.form.register" />
              </a>
            </div>

            <div class="form-submit-highlight">
              <spring:message var="loginSub" code="login.title" />
              <input type="submit" value="${loginSub}" class="btn-submit" />
            </div>
          </form>
      </body>

      </html>