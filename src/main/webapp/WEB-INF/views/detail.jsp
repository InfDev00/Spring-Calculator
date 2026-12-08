<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>계산 상세</title>
</head>
<body>
<h1>계산 상세</h1>
<c:choose>
    <c:when test="${empty dto}">
        <p>해당 계산식이 없습니다.</p>
    </c:when>
    <c:otherwise>
        <p>ID: ${dto.id}</p>
        <p>계산식: <c:out value="${dto.expression}" /></p>
        <p>생성일: ${dto.createdAt}</p>
        <a href="delete.do?id=${dto.id}">삭제</a>
    </c:otherwise>
</c:choose>
<a href="list.do">목록</a>
</body>
</html>
