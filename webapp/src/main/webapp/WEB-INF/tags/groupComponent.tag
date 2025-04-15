<%@ attribute name="creatorEmail" required="true" type="java.lang.String" %>
<%@ tag language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<div class="group-component">
    <div class="group-emoji">⚽</div>
    <div class="group-creator">
        <p class="creator-label"><spring:message code="group.creator" /></p>
        <p class="creator-email">${creatorEmail}</p>
    </div>
    <div class="group-buttons">
        <button class="group-btn">
            <spring:message code="group.see.details" />
        </button>
        <button class="group-btn">
            <spring:message code="group.see.members" />
        </button>
        <button class="group-btn">
            <spring:message code="group.see.stats" />
        </button>
    </div>
</div> 