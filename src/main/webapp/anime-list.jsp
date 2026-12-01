<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <style>
  * {
    box-sizing: border-box;
  }

  body {
    margin: 0;
    padding: 28px 16px 48px;
    font-family: "Segoe UI", Arial, sans-serif;
    background: #f4f6fb;
    color: #1e293b;
    line-height: 1.5;
  }

  /* Container width without needing extra wrapper elements */
  body > *:not(style):not(script) {
    max-width: 920px;
    margin-left: auto;
    margin-right: auto;
  }

  /* Top user/logout bar */
  body > p:first-of-type {
    background: #ffffff;
    border: 1px solid #e2e8f0;
    border-radius: 10px;
    padding: 10px 16px;
    margin-bottom: 18px;
    font-size: 0.92rem;
    color: #475569;
    box-shadow: 0 2px 6px rgba(15, 23, 42, 0.04);
  }

  a {
    color: #4f46e5;
    text-decoration: none;
    font-weight: 600;
  }

  a:hover {
    text-decoration: underline;
  }

  h1 {
    margin: 0 0 18px;
    font-size: 1.75rem;
    color: #0f172a;
    letter-spacing: -0.02em;
  }

  h2, h3 {
    margin: 22px 0 10px;
    font-size: 1.15rem;
    color: #1e293b;
  }

  /* Forms & controls */
  form {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
    align-items: center;
    margin: 10px 0;
  }

  body > form:first-of-type {
    background: #ffffff;
    border: 1px solid #e2e8f0;
    border-radius: 12px;
    padding: 16px;
    box-shadow: 0 4px 12px rgba(15, 23, 42, 0.05);
  }

  input[type="text"],
  input[type="number"],
  input[type="date"],
  select {
    padding: 8px 11px;
    border: 1px solid #cbd5e1;
    border-radius: 8px;
    background: #ffffff;
    color: #0f172a;
    font-size: 0.92rem;
    outline: none;
    transition: border-color 0.15s ease, box-shadow 0.15s ease;
  }

  input:focus,
  select:focus {
    border-color: #4f46e5;
    box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.14);
  }

  button,
  input[type="submit"] {
    padding: 8px 14px;
    border: none;
    border-radius: 8px;
    background: #4f46e5;
    color: #ffffff;
    font-size: 0.9rem;
    font-weight: 600;
    cursor: pointer;
    transition: background 0.15s ease, transform 0.08s ease;
  }

  button:hover,
  input[type="submit"]:hover {
    background: #4338ca;
  }

  button:active,
  input[type="submit"]:active {
    transform: translateY(1px);
  }

  /* Delete button styling when a delete form has a button */
  form[action*="delete"] button,
  form[action*="Delete"] button,
  button[name*="delete"] {
    background: #dc2626;
  }

  form[action*="delete"] button:hover,
  form[action*="Delete"] button:hover,
  button[name*="delete"]:hover {
    background: #b91c1c;
  }

  hr {
    border: none;
    border-top: 1px solid #cbd5e1;
    margin: 24px 0;
  }

  /* Reviews list */
  ul {
    margin: 10px 0 4px;
    padding-left: 20px;
  }

  li {
    background: #ffffff;
    border: 1px solid #e2e8f0;
    border-radius: 8px;
    padding: 8px 12px;
    margin-bottom: 8px;
    color: #334155;
  }
</style>
    <title>Anime Catalog &amp; Reviews</title>
    <script>
        function validateAnimeForm() {
            const name = document.getElementById("animeName").value.trim();
            const runtime = parseInt(document.getElementById("runtimeMinutes").value, 10);
            if (name.length < 2) {
                alert("Anime name must be at least 2 characters.");
                return false;
            }
            if (isNaN(runtime) || runtime <= 0 || runtime > 300) {
                alert("Runtime must be between 1 and 300 minutes.");
                return false;
            }
            return true;
        }
    </script>
</head>
<body>
    <div>
        <span>Logged in as: <strong><c:out value="${sessionScope.loggedInUser}" /></strong></span>
        | <a href="${pageContext.request.contextPath}/logout">Logout</a>
    </div>

    <h2>Anime Catalog &amp; User Reviews</h2>

    <c:if test="${not empty sessionScope.flashMsg}">
        <p style="color: green;"><c:out value="${sessionScope.flashMsg}" /></p>
        <c:remove var="flashMsg" scope="session" />
    </c:if>
    <c:if test="${not empty errorMsg}">
        <p style="color: red;"><c:out value="${errorMsg}" /></p>
    </c:if>

    <h3>Add New Anime</h3>
    <form action="${pageContext.request.contextPath}/anime" method="post" onsubmit="return validateAnimeForm()">
        <input type="hidden" name="action" value="addAnime" />
        <input type="text" id="animeName" name="animeName" placeholder="Anime Name" required />
        <input type="number" id="runtimeMinutes" name="runtimeMinutes" placeholder="Runtime (min)" min="1" max="300" required />
        <input type="date" name="airedDate" required />
        <select name="authorId" required>
            <c:forEach var="au" items="${authors}">
                <option value="${au.authorId}"><c:out value="${au.authorName}" /></option>
            </c:forEach>
        </select>
        <button type="submit">Add Anime</button>
    </form>

    <hr/>

    <c:forEach var="a" items="${animeList}">
        <div>
            <h4>
                <c:out value="${a.animeName}" />
                (<c:out value="${a.runtimeMinutes}" /> min | Aired: <c:out value="${a.airedDate}" /> | Author: <c:out value="${a.author.authorName}" />)
            </h4>

            <!-- Update Runtime -->
            <form action="${pageContext.request.contextPath}/anime" method="post" style="display:inline;">
                <input type="hidden" name="action" value="updateRuntime" />
                <input type="hidden" name="animeId" value="${a.animeId}" />
                <input type="number" name="newRuntime" value="${a.runtimeMinutes}" min="1" max="300" required />
                <button type="submit">Update Runtime</button>
            </form>

            <!-- Delete Anime -->
            <form action="${pageContext.request.contextPath}/anime" method="post" style="display:inline;">
                <input type="hidden" name="action" value="deleteAnime" />
                <input type="hidden" name="animeId" value="${a.animeId}" />
                <button type="submit">Delete Anime</button>
            </form>

            <!-- Short User Review Form -->
            <form action="${pageContext.request.contextPath}/anime" method="post" style="margin-top:8px;">
                <input type="hidden" name="action" value="addReview" />
                <input type="hidden" name="animeId" value="${a.animeId}" />
                <input type="text" name="reviewerName" placeholder="Your Name" required />
                <input type="number" name="rating" placeholder="Rating (1-10)" min="1" max="10" required />
                <input type="text" name="reviewText" placeholder="Short review sentence..." maxlength="255" required />
                <button type="submit">Post Review</button>
            </form>

            <!-- Existing Reviews -->
            <ul>
                <c:forEach var="r" items="${a.reviews}">
                    <li>
                        <strong><c:out value="${r.reviewerName}" /></strong> (<c:out value="${r.rating}" />/10):
                        "<c:out value="${r.reviewText}" />"
                    </li>
                </c:forEach>
                <c:if test="${empty a.reviews}">
                    <li>No reviews yet.</li>
                </c:if>
            </ul>
        </div>
        <hr/>
    </c:forEach>
</body>
</html>