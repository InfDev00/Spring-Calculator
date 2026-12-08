<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>계산 목록</title>
</head>
<body>
<h1>계산 목록</h1>
<a href="insertForm.do">새 계산식 입력</a>

<table border="1">
    <tr>
        <th>ID</th>
        <th>계산식</th>
        <th>생성일</th>
        <th></th>
    </tr>
    <c:forEach var="dto" items="${list}">
        <tr>
            <td>${dto.id}</td>
            <td><a href="detail.do?id=${dto.id}"><c:out value="${dto.expression}" /></a></td>
            <td>${dto.createdAt}</td>
            <td><a href="delete.do?id=${dto.id}">삭제</a></td>
        </tr>
    </c:forEach>
    <c:if test="${empty list}">
        <tr><td colspan="4">저장된 계산식이 없습니다.</td></tr>
    </c:if>
</table>
</body>
</html>
