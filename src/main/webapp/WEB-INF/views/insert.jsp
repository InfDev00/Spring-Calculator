<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>계산식 입력</title>
</head>
<body>
<h1>계산식 입력</h1>
<form action="insert.do" method="get">
    <input type="text" name="expression" placeholder="예: 1+2" required>
    <button type="submit">저장</button>
</form>
<a href="list.do">목록</a>
</body>
</html>
