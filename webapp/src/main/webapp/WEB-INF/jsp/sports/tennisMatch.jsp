<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="l" tagdir="/WEB-INF/tags/layout" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<html>
<head>
    <title><spring:message code="events.title" /></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/tennisMatch.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Layout/header.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/global.css" />
    <jsp:include page="/WEB-INF/fragments/head.jsp"/>
    <!-- Font Awesome -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">

    <!-- UIkit CSS -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css" />

    <!-- UIkit JS -->
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit-icons.min.js"></script>

</head>
<body>
<l:header user="${loggedUser}" />
<a href="<c:url value='/session/${sessionId}/events/' />" class="floating-button">
    <span uk-icon="icon: arrow-left; ratio: 1.5"></span>
</a>

<!-- PLAYERS DISPLAY SECTION -->
<section class="players-section">
    <h2><spring:message code="label.players"/></h2>
    <div class="players-container">
        <c:forEach items="${team1}" var="player1">
            <div class="player-card" id="player1">
                <div class="player-image">
                    <img src="<c:url value='/images/users/${player1.user.u_id}'/>"
                         alt="Fallback image"
                         style="width: 55px; height: 55px; border-radius: 50%; object-fit: cover; margin-right: 10px"
                         onerror="this.src='${pageContext.request.contextPath}/images/logo.png'"/>
                </div>
                <div class="player-info">
                    <c:choose>
                        <c:when test="${empty player1.user.firstName}">
                            <p>${player1.user.mail}</p>
                        </c:when>
                        <c:otherwise>
                            <p>${player1.user.firstName} ${player1.user.lastName}</p>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </c:forEach>

        <div class="vs-indicator"><spring:message code="label.vs"/></div>

        <c:forEach items="${team2}" var="player2">
            <div class="player-card" id="player2">
                <div class="player-image">
                    <img src="<c:url value='/images/users/${player2.user.u_id}'/>"
                         alt="Fallback image"
                         style="width: 55px; height: 55px; border-radius: 50%; object-fit: cover; margin-right: 10px"
                         onerror="this.src='${pageContext.request.contextPath}/images/logo.png'"/>
                </div>
                <div class="player-info">
                    <c:choose>
                        <c:when test="${empty player2.user.firstName}">
                            <p>${player2.user.mail}</p>
                        </c:when>
                        <c:otherwise>
                            <p>${player2.user.firstName} ${player2.user.lastName}</p>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </c:forEach>
    </div>
</section>

<!-- TEAM STATS FORM SECTION -->
<c:url value="/session/${sessionId}/events/${eventId}/submitTennisStats" var="postPath"/>
<form:form modelAttribute="tStatsFormList" action="${postPath}" method="post" onsubmit="disableSubmitButton(this);">
    <section class="match-form-section">
        <h2><spring:message code="label.match.result"/></h2>
        <input type="hidden" id="isDoubles" value="${team1.size() > 1}" />

        <!-- TEAM 1 PLAYER DATA -->
        <form:hidden path="stats[0].userId" value="${team1.get(0).user.u_id}"/>
        <form:hidden path="stats[0].team" value="1"/>

        <form:hidden path="stats[1].userId" value="${team2.get(0).user.u_id}"/>
        <form:hidden path="stats[1].team" value="2"/>

        <c:if test="${team1.size() > 1}">
            <form:hidden path="stats[2].userId" value="${team1.get(1).user.u_id}"/>
            <form:hidden path="stats[2].team" value="1"/>

            <form:hidden path="stats[3].userId" value="${team2.get(1).user.u_id}"/>
            <form:hidden path="stats[3].team" value="2"/>


            <!-- HIDDEN COPIES FOR PLAYER 1’S stats[2] -->
            <form:hidden path="stats[2].set1GamesWon"      id="stats2-set1"      />
            <form:hidden path="stats[2].set2GamesWon"      id="stats2-set2"      />
            <form:hidden path="stats[2].set3GamesWon"      id="stats2-set3"      />
            <form:hidden path="stats[2].set4GamesWon"      id="stats2-set4"      />
            <form:hidden path="stats[2].set5GamesWon"      id="stats2-set5"      />

            <form:hidden path="stats[2].aces"               id="stats2-aces"      />
            <form:hidden path="stats[2].doubleFaults"       id="stats2-df"        />

            <!-- HIDDEN COPIES FOR PLAYER 2’S stats[3] -->
            <form:hidden path="stats[3].set1GamesWon"      id="stats3-set1"      />
            <form:hidden path="stats[3].set2GamesWon"      id="stats3-set2"      />
            <form:hidden path="stats[3].set3GamesWon"      id="stats3-set3"      />
            <form:hidden path="stats[3].set4GamesWon"      id="stats3-set4"      />
            <form:hidden path="stats[3].set5GamesWon"      id="stats3-set5"      />
            <form:hidden path="stats[3].aces"               id="stats3-aces"      />
            <form:hidden path="stats[3].doubleFaults"       id="stats3-df"       />


        </c:if>

<%--        <c:set var="playerCounter" value="0"/>--%>
<%--        <c:forEach items="${team1}" var="player" varStatus="status">--%>
<%--            <form:hidden path="stats[${playerCounter}].userId" value="${player.user.u_id}"/>--%>
<%--            <form:hidden path="stats[${playerCounter}].team" value="1"/>--%>
<%--            <c:set var="playerCounter" value="${playerCounter + 1}"/>--%>
<%--        </c:forEach>--%>

<%--        <!-- TEAM 2 PLAYER DATA -->--%>
<%--        <c:forEach items="${team2}" var="player" varStatus="status">--%>
<%--            <form:hidden path="stats[${playerCounter}].userId" value="${player.user.u_id}"/>--%>
<%--            <form:hidden path="stats[${playerCounter}].team" value="2"/>--%>
<%--            <c:set var="playerCounter" value="${playerCounter + 1}"/>--%>
<%--        </c:forEach>--%>

        <!-- WINNER SELECTION -->
        <div class="winner-selection">
            <h3><spring:message code="event.form.stats.winner"/></h3>
            <div class="uk-form-controls">
                <form:select path="winTeam" cssClass="uk-select">
                    <form:option value="0"><spring:message code="event.form.stats.winner.option.tie"/></form:option>
                    <form:option value="1"><spring:message code="event.form.stats.team.option.1"/></form:option>
                    <form:option value="2"><spring:message code="event.form.stats.team.option.2"/></form:option>
                </form:select>
                <form:errors path="winTeam" cssClass="uk-text-danger"/>
            </div>
        </div>

        <!-- SETS CONTAINER -->
        <div class="sets-container">
            <h3><spring:message code="label.sets"/></h3>

            <!-- SET 1 -->
            <div class="set">
                <div class="set-header">
                    <span><spring:message code="label.set1"/></span>
                </div>
                <div class="set-scores">
                    <div class="player-score">
                        <label><spring:message code="label.team1"/></label>
                        <form:input path="stats[0].set1GamesWon" type="number" min="0" max="7" class="p1-score"/>
                        <form:errors path="stats[0].set1GamesWon" cssClass="formError" element="p" />
                    </div>
                    <div class="player-score">
                        <label><spring:message code="label.team2"/></label>
                        <form:input path="stats[1].set1GamesWon" type="number" min="0" max="7" class="p2-score"/>
                        <form:errors path="stats[1].set1GamesWon" cssClass="formError" element="p" />
                    </div>
                </div>
            </div>

            <!-- SET 2 -->
            <div class="set">
                <div class="set-header">
                    <span><spring:message code="label.set2"/></span>
                </div>
                <div class="set-scores">
                    <div class="player-score">
                        <label><spring:message code="label.team1"/></label>
                        <form:input path="stats[0].set2GamesWon" type="number" min="0" max="7" class="p1-score"/>
                        <form:errors path="stats[0].set2GamesWon" cssClass="formError" element="p" />
                    </div>
                    <div class="player-score">
                        <label><spring:message code="label.team2"/></label>
                        <form:input path="stats[1].set2GamesWon" type="number" min="0" max="7" class="p2-score"/>
                        <form:errors path="stats[1].set2GamesWon" cssClass="formError" element="p" />
                    </div>
                </div>
            </div>

            <div id="sets-container">
                <!-- Additional sets will be added here -->
            </div>

            <button type="button" id="addSetBtn">+ Add Set</button>

            <!-- ADDITIONAL STATS -->
            <div class="stats-container">
                <h3><spring:message code="label.addstats"/></h3>
                <div class="stat-group">
                    <div class="stat">
                        <label><spring:message code="label.aces"/><spring:message code="label.team1"/></label>
                        <form:input path="stats[0].aces" type="number" min="0" max="35"/>
                        <form:errors path="stats[0].aces" cssClass="formError" element="p" />
                    </div>
                    <div class="stat">
                        <label><spring:message code="label.aces"/><spring:message code="label.team2"/></label>
                        <form:input path="stats[1].aces" type="number" min="0" max="35"/>
                        <form:errors path="stats[1].aces" cssClass="formError" element="p" />
                    </div>
                </div>
                <div class="stat-group">
                    <div class="stat">
                        <label><spring:message code="label.doblefaults"/><spring:message code="label.team1"/></label>
                        <form:input path="stats[0].doubleFaults" type="number" min="0" max="35"/>
                        <form:errors path="stats[0].doubleFaults" cssClass="formError" element="p" />
                    </div>
                    <div class="stat">
                        <label><spring:message code="label.doblefaults"/><spring:message code="label.team2"/></label>
                        <form:input path="stats[1].doubleFaults" type="number" min="0" max="35"/>
                        <form:errors path="stats[1].doubleFaults" cssClass="formError" element="p" />
                    </div>
                </div>
            </div>
        </div>

        <div class="form-buttons">
            <button type="button" id="cancelFormBtn" class="cancel-btn"><spring:message code="event.cancel"/></button>
            <button type="submit" class="submit-btn"><spring:message code="event.stats.saveMatch"/></button>
        </div>
    </section>
</form:form>

<script>
    let currentSet = 3;
    const maxSets = 5;
    const team1Index = 0;
    const team2Index = ${team1.size()};

    // Add more sets dynamically
    document.getElementById('addSetBtn').addEventListener('click', function () {
        if (currentSet <= maxSets) {
            const setsContainer = document.getElementById('sets-container');

            const setDiv = document.createElement('div');
            setDiv.className = 'set';

            setDiv.innerHTML = `
            <div class="set-header">
                <span>Set \${currentSet}</span>
            </div>
            <div class="set-scores">
                <div class="player-score">
                    <label>Team 1</label>
                    <input type="number" name="stats[0].set\${currentSet}GamesWon" min="0" max="7" class="p1-score" />
                    <p class="formError" id="error-set\${currentSet}-t1"></p>
                </div>
                <div class="player-score">
                    <label>Team 2</label>
                    <input type="number" name="stats[1].set\${currentSet}GamesWon" min="0" max="7" class="p2-score" />
                    <p class="formError" id="error-set\${currentSet}-t2"></p>
                </div>
            </div>
        `;

            setsContainer.appendChild(setDiv);
            currentSet++;

            if (currentSet > maxSets) {
                document.getElementById('addSetBtn').disabled = true;
            }
        }
    });

    // For doubles matches, copy stats between team members
    document.addEventListener('DOMContentLoaded', function () {
        const isDoubles = document.getElementById('isDoubles').value === 'true';
        console.log(isDoubles)

        if (isDoubles) {
            // We'll handle synchronizing team member stats on submit
            const form = document.querySelector('form');
            form.addEventListener('submit', function() {


                    //IFS ARE NECESARY BECAUSE JS WILL SILENTLY CRASH DUE TO NULL POINTERS IF NOT CAREFUL.

                    // PLAYER 1 → PLAYER 1 PARTNER
                    const p1_set1Val = document.getElementsByName('stats[0].set1GamesWon')[0].value;
                    const p1_set2Val = document.getElementsByName('stats[0].set2GamesWon')[0].value;
                    document.getElementsByName('stats[2].set1GamesWon')[0].value    = p1_set1Val;
                    document.getElementsByName('stats[2].set2GamesWon')[0].value    = p1_set2Val;

                    const p1_set3 = document.getElementsByName('stats[0].set3GamesWon');
                    if(p1_set3[0]){
                        document.getElementsByName('stats[2].set3GamesWon')[0].value    = p1_set3[0].value;
                    }
                    const p1_set4 = document.getElementsByName('stats[0].set4GamesWon');
                    if(p1_set4[0]){
                        document.getElementsByName('stats[2].set4GamesWon')[0].value    = p1_set4[0].value;
                    }
                    const p1_set5 = document.getElementsByName('stats[0].set5GamesWon');
                    if(p1_set5[0]){
                        document.getElementsByName('stats[2].set5GamesWon')[0].value    = p1_set5[0].value;
                    }

                    const p1_acesVal =   document.getElementsByName('stats[0].aces')[0].value;
                    const p1_dfVal   =   document.getElementsByName('stats[0].doubleFaults')[0].value;
                    document.getElementsByName('stats[2].aces')[0].value             = p1_acesVal;
                    document.getElementsByName('stats[2].doubleFaults')[0].value     = p1_dfVal;

                    // PLAYER 2 → PLAYER 2 PARTNER

                const p2_set1Val = document.getElementsByName('stats[1].set1GamesWon')[0].value;
                const p2_set2Val = document.getElementsByName('stats[1].set2GamesWon')[0].value;
                document.getElementsByName('stats[3].set1GamesWon')[0].value    = p2_set1Val;
                document.getElementsByName('stats[3].set2GamesWon')[0].value    = p2_set2Val;

                const p2_set3 = document.getElementsByName('stats[1].set3GamesWon');
                if(p2_set3[0]){
                    document.getElementsByName('stats[3].set3GamesWon')[0].value    = p2_set3[0].value;
                }
                const p2_set4 = document.getElementsByName('stats[1].set4GamesWon');
                if(p2_set4[0]){
                    document.getElementsByName('stats[3].set4GamesWon')[0].value    = p2_set4[0].value;
                }
                const p2_set5 = document.getElementsByName('stats[1].set5GamesWon');
                if(p2_set5[0]){
                    document.getElementsByName('stats[3].set5GamesWon')[0].value    = p2_set5[0].value;
                }

                const p2_acesVal =   document.getElementsByName('stats[1].aces')[0].value;
                const p2_dfVal   =   document.getElementsByName('stats[1].doubleFaults')[0].value;
                document.getElementsByName('stats[3].aces')[0].value             = p2_acesVal;
                document.getElementsByName('stats[3].doubleFaults')[0].value     = p2_dfVal;

            });
        }
    });
    
    
    

    function disableSubmitButton(form) {
        const submitButton = form.querySelector('.submit-btn');
        if (submitButton) {
            submitButton.disabled = true;
            submitButton.innerHTML = 'Processing...';
        }
        return true;
    }

    document.getElementById('cancelFormBtn').addEventListener('click', function() {
        window.history.back();
    });
</script>
</body>
</html>