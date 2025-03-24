<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<body>
<h2>Register!</h2>
<c:url var="registerUrl" value="/register" />
<form action="${registerUrl}" method="post">
    <div>
        <label>username:
            <input type="text" name="username"/>
        </label>
    </div>
    <div>
        <label>Password:
            <input type="password" name="password"/>
        </label>
    </div>
    <div>
        <input type="submit" value="Les go!"/>
    </div>
</form>
</body>
</html>
