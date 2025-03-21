<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<html>
<head>
    <title>Registro de Usuario</title>
</head>
<body>
<h2>Formulario de Registro</h2>

<form action="register.jsp" method="post">
    <label for="name">Nombre:</label><br>
    <input type="text" id="name" name="name" required><br><br>

    <label for="surname">Apellido:</label><br>
    <input type="text" id="surname" name="surname" required><br><br>

    <label for="email">Correo electrónico:</label><br>
    <input type="email" id="email" name="email" required><br><br>

<%--    <input type="submit" value="Registrarse"> When i submit it directs me to another page register.jsp that doesnt works--%>
</form>

</body>
</html>
