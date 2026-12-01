<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Anime Portal - Login</title>
    <script>
        function validateLogin() {
            const u = document.getElementById("username").value.trim();
            const p = document.getElementById("password").value.trim();
            if (!u || !p) {
                alert("Please enter both username and password.");
                return false;
            }
            return true;
        }
    </script>
</head>
<body>
    <h2>Sign In to Anime &amp; Review Portal</h2>

    <c:if test="${not empty param.loggedOut}">
        <p style="color: green;">You have been logged out. Session ended.</p>
    </c:if>
    <c:if test="${not empty errorMsg}">
        <p style="color: red;"><c:out value="${errorMsg}" /></p>
    </c:if>

    <form action="${pageContext.request.contextPath}/login" method="post" onsubmit="return validateLogin()">
        <label>Username:</label>
        <input type="text" id="username" name="username" required /><br/><br/>
        <label>Password:</label>
        <input type="password" id="password" name="password" required /><br/><br/>
        <button type="submit">Login</button>
    </form>
</body>
</html>
