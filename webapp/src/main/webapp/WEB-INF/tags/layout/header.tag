<%@ tag pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://www.springframework.org/tags" prefix="spring" %>
<%@ attribute name="user" required="true" type="ar.edu.itba.paw.models.User"%>

<header class="site-header primary-color">
    <div class="header-content">
        <c:url value="/" var="homeUrl"/>
        <h1 class="site-title on-primary-color">
            <a href="${homeUrl}" class="uk-link-heading">
                <spring:message code="index.title"/>
            </a>
        </h1>

        <c:choose>
            <c:when test="${user == null}">
              <div class="container-button">
                  <button class="uk-button uk-button-secondary " onclick="window.location.href='<c:url value='${pageContext.request.contextPath}/login'/>'"><spring:message code="login.title"/>
                  <button class="uk-button uk-button-secondary " onclick="window.location.href='<c:url value='${pageContext.request.contextPath}/register'/>'"><spring:message code="register.form.submit"/></button>
              </div>
            </c:when>
            <c:otherwise>
                <div class="user-info on-primary-color">
                    <c:choose>
                        <c:when test="${user.firstName != null}">
                            <span class="user-email on-primary-color">
                                <spring:message code="user.greeting" arguments="${user.firstName}" />
                            </span>
                        </c:when>
                        <c:otherwise>
                            <span class="user-email on-primary-color">
                            <spring:message code="user.greeting" arguments="${user.mail}" />
                             </span>
                        </c:otherwise>
                    </c:choose>
                    <a href="<c:url value='/${user.u_id}'/>" class="profile-button" title="<spring:message code='profile.title' />">
                        <i class="fas fa-user"></i>
                    </a>
                </div>
            </c:otherwise>

        </c:choose>

    </div>
</header>