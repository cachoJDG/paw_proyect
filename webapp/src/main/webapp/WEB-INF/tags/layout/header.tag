<%@ tag pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://www.springframework.org/tags" prefix="spring" %>
<%@ taglib prefix="components" tagdir="/WEB-INF/tags/Utils" %>
<%@ attribute name="user" required="true" type="ar.edu.itba.paw.models.User"%>

<link rel="icon" type="image/x-icon" href='${pageContext.request.contextPath}/images/logo.png'/>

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
                    <button class="uk-button button-secondary text-primary-color " onclick="window.location.href='<c:url value='${pageContext.request.contextPath}/login'/>'"><spring:message code="login.title"/>
                        <button class="uk-button button-secondary text-primary-color " onclick="window.location.href='<c:url value='${pageContext.request.contextPath}/register'/>'"><spring:message code="register.form.submit"/></button>
                </div>
            </c:when>
            <c:otherwise>
                <div class="user-info on-primary-color">
                    <c:choose>
                        <c:when test="${!empty user.firstName}">
                            <span class="user-email on-primary-color">
                                <c:set var="safeFirstName"><c:out value="${user.firstName}"/></c:set>
                                <spring:message code="user.greeting" arguments="${safeFirstName}" />
                            </span>
                        </c:when>
                        <c:otherwise>
                            <span class="user-email on-primary-color">
                            <spring:message code="user.greeting" arguments="${user.mail}" />
                             </span>
                        </c:otherwise>
                    </c:choose>
                    <div>
                        <a href="" class="uk-icon-button">
                            <img src="<c:url value='${pageContext.request.contextPath}/images/users/${user.u_id}'/>" 
                                 alt="Profile" 
                                 style="width: 100%; height: 100%; object-fit: cover; border-radius: 50%;"
                                 onerror="this.style.display='none'; this.parentElement.setAttribute('uk-icon', 'icon: user');">
                        </a>
                        <div uk-dropdown="mode: click">
                            <ul class="uk-nav uk-dropdown-nav">
                                <li>
                                    <a href="<c:url value='${pageContext.request.contextPath}/profile/${user.u_id}'/>">
                                        <span uk-icon="icon: user" class="uk-margin-small-right"></span>
                                        <spring:message code="profile.title"/>
                                    </a>
                                </li>
                                <li class="uk-nav-divider"></li>
                                <li>
                                    <a href="#logout-modal" uk-toggle>
                                        <span uk-icon="icon: sign-out" class="uk-margin-small-right"></span>
                                        <spring:message code="user.logout"/>
                                    </a>
                                </li>
                            </ul>
                        </div>
                    </div>
                </div>

                <%-- Uso del tag de modal reutilizable --%>
                <components:confirmationModal
                        id="logout-modal"
                        titleKey="user.logout.confirm.title"
                        messageKey="user.logout.confirm.message"
                        confirmUrl="${pageContext.request.contextPath}/logout"
                />

            </c:otherwise>
        </c:choose>
    </div>
</header>