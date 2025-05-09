<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="l" tagdir="/WEB-INF/tags/layout" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ tag description="Upload Tennis Match Stats" pageEncoding="UTF-8" %>
<%@ attribute name="team1" required="true" type="java.util.List" %>
<%@ attribute name="team2" required="true" type="java.util.List" %>
<%@ attribute name="sessionId" required="true" type="java.lang.String" %>
<%@ attribute name="eventId" required="true" type="java.lang.String" %>
<%@ attribute name="statsFormList" required="true" type="ar.edu.itba.paw.webapp.form.stats.StatFormList" %>

<div id="set-config" data-current-set="3" data-max-sets="5"></div>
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
<form:form modelAttribute="statsFormList" action="${postPath}" method="post" onsubmit="disableSubmitButton(this);">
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




            <!-- HIDDEN COPIES FOR PLAYER 1’S stats[2] -->
            <form:hidden path="stats[2].set1GamesWon"      id="stats2-set1"      />
            <form:hidden path="stats[2].set2GamesWon"      id="stats2-set2"      />
            <form:hidden path="stats[2].set3GamesWon"      id="stats2-set3"      />
            <form:hidden path="stats[2].set4GamesWon"      id="stats2-set4"      />
            <form:hidden path="stats[2].set5GamesWon"      id="stats2-set5"      />

            <form:hidden path="stats[2].aces"               id="stats2-aces"      />
            <form:hidden path="stats[2].doubleFaults"       id="stats2-df"        />

        </c:if>

            <!-- HIDDEN COPIES FOR PLAYER 2’S stats[3] -->
        <c:if test="${team2.size() > 1}">
            <form:hidden path="stats[3].userId" value="${team2.get(1).user.u_id}"/>
            <form:hidden path="stats[3].team" value="2"/>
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
<style>
    /* Base styles with your specified color scheme */
    :root {
        --primary-color: #1b264f;    /* Dark blue */
        --secondary-color: #274690;  /* Medium blue */
        --accent-color: #576ca8;     /* Light blue */
        --text-color: #302b27;       /* Dark brown */
        --background-color: #f5f3f5; /* Off-white */
        --border-color: #576ca8;     /* Light blue for borders */
        --shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
    }

    * {
        margin: 0;
        padding: 0;
        box-sizing: border-box;
    }

    body {
        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
        line-height: 1.6;
        color: var(--text-color);
        background-color: var(--background-color);
    }

    header {
        background-color: var(--primary-color);
        color: var(--background-color);
        text-align: center;
        padding: 1.5rem 0;
        margin-bottom: 2rem;
        box-shadow: var(--shadow);
    }

    main {
        max-width: 1200px;
        margin: 0 auto;
        padding: 0 1rem;
    }

    section {
        margin-bottom: 3rem;
        background-color: var(--background-color);
        border-radius: 8px;
        padding: 1.5rem;
        box-shadow: var(--shadow);
    }

    h2 {
        color: var(--primary-color);
        margin-bottom: 1.5rem;
        padding-bottom: 0.5rem;
        border-bottom: 2px solid var(--accent-color);
    }

    h3 {
        margin-bottom: 0.5rem;
        color: var(--secondary-color);
    }

    a {
        color: var(--accent-color);
        text-decoration: none;
    }

    a:hover {
        text-decoration: underline;
    }

    /* Players section */
    .players-container {
        display: flex;
        justify-content: space-around;
        align-items: center;
        flex-wrap: wrap;
        gap: 1rem;
    }

    .player-card {
        display: flex;
        flex-direction: column;
        align-items: center;
        padding: 1rem;
        border-radius: 8px;
        background-color: var(--background-color);
        width: 200px;
        box-shadow: var(--shadow);
        transition: transform 0.3s ease;
        border: 1px solid var(--border-color);
    }

    .player-card:hover {
        transform: translateY(-5px);
    }

    .player-image img {
        width: 150px;
        height: 150px;
        border-radius: 50%;
        object-fit: cover;
        border: 3px solid var(--secondary-color);
    }

    .player-info {
        text-align: center;
        margin-top: 1rem;
    }

    .player-info h3[contenteditable="true"] {
        padding: 0.25rem;
        border-radius: 4px;
        cursor: text;
    }

    .vs-indicator {
        font-size: 2rem;
        font-weight: bold;
        color: var(--secondary-color);
        margin: 0 1rem;
    }

    label {
        display: block;
        margin-bottom: 0.5rem;
        font-weight: 600;
        color: var(--text-color);
    }

    input, textarea {
        width: 100%;
        padding: 0.75rem;
        border: 1px solid var(--border-color);
        border-radius: 4px;
        font-family: inherit;
        color: var(--text-color);
        background-color: var(--background-color);
    }

    input:focus, textarea:focus {
        outline: none;
        border-color: var(--secondary-color);
        box-shadow: 0 0 0 2px rgba(39, 70, 144, 0.2);
    }

    .sets-container {
        margin-bottom: 1.5rem;
    }

    .set {
        background-color: var(--background-color);
        border: 1px solid var(--border-color);
        border-radius: 6px;
        padding: 1rem;
        margin-bottom: 1rem;
    }

    .set-header {
        margin-bottom: 0.5rem;
        font-weight: 600;
        color: var(--secondary-color);
    }

    .set-scores {
        display: flex;
        gap: 1rem;
    }

    .player-score {
        flex: 1;
    }

    .player-score input {
        width: 60px;
    }

    button {
        cursor: pointer;
        padding: 0.75rem 1.5rem;
        background-color: var(--primary-color);
        color: var(--background-color);
        border: none;
        border-radius: 4px;
        font-weight: 600;
        transition: background-color 0.3s ease;
    }

    button:hover {
        background-color: #131c3a; /* Darker shade of primary color */
    }

    #addSetBtn {
        background-color: var(--secondary-color);
        color: var(--background-color);
        border: none;
        margin-bottom: 1rem;
    }

    #addSetBtn:hover {
        background-color: #1d3670; /* Darker shade of secondary color */
    }

    .submit-btn {
        display: block;
        width: 100%;
        padding: 1rem;
        font-size: 1.1rem;
        background-color: var(--primary-color);
    }

    /* Footer */
    footer {
        text-align: center;
        padding: 1.5rem 0;
        margin-top: 2rem;
        background-color: var(--primary-color);
        color: var(--background-color);
    }

    /* Form buttons */
    .form-buttons {
        display: flex;
        gap: 1rem;
        margin-top: 1rem;
    }

    .cancel-btn {
        flex: 1;
        background-color: transparent;
        color: var(--text-color);
        border: 1px solid var(--border-color);
    }

    .cancel-btn:hover {
        background-color: rgba(0, 0, 0, 0.05);
    }

    .submit-btn {
        flex: 2;
    }

    /* Animation for form visibility */
    .match-form-section {
        transition: all 0.3s ease;
    }

    /* Animation for form visibility */
    .match-form-section {
        transition: all 0.3s ease;
    }

    /* Responsive design */
    @media (max-width: 768px) {
        .players-container {
            flex-direction: column;
        }

        .vs-indicator {
            margin: 1rem 0;
        }

        .set-scores {
            flex-direction: column;
            gap: 0.5rem;
        }
    }
</style>
