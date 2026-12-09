<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%-- 목록에서 넘어온 page/size 를 유지. 요청 파라미터 그대로라 escapeXml 로 이스케이프 --%>
<c:set var="keep" value="page=${fn:escapeXml(empty param.page ? 1 : param.page)}&size=${fn:escapeXml(empty param.size ? 10 : param.size)}" />
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>계산 상세</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/calc.css">
</head>
<body>

<section class="panel">
    <div class="panel-head">Detail</div>
    <c:choose>
        <c:when test="${empty dto}">
            <div class="panel-body"><p class="empty-msg">해당 계산식이 없습니다.</p></div>
            <div class="actions">
                <a class="key" href="list.do?${keep}">목록</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="panel-body">
                <div class="detail-expr"><c:out value="${dto.expression}" /></div>
                <div class="detail-result">${dto.result.stripTrailingZeros().toPlainString()}</div>
                <dl class="meta">
                    <dt>계산 시각</dt>
                    <dd style="margin:0">${dto.createdAt.toString().replace('T', ' ')}</dd>
                </dl>
            </div>
            <div class="actions">
                <a class="key" href="list.do?${keep}">목록</a>
                <a class="key danger" href="delete.do?id=${dto.id}&${keep}" onclick="return confirm('이 기록을 삭제할까요?')">삭제</a>
            </div>
        </c:otherwise>
    </c:choose>
</section>

</body>
</html>
