<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"><title>Notes</title></head>
<body>
  <h1>Notes</h1>
  <form method="post" action="${pageContext.request.contextPath}/notes">
    <input name="text" maxlength="200" required>
    <button type="submit">Add</button>
  </form>
  <ul>
    <c:forEach var="n" items="${notes}">
      <li><c:out value="${n.text}"/> <small>(${n.createdAt})</small></li>
    </c:forEach>
  </ul>
</body>
</html>