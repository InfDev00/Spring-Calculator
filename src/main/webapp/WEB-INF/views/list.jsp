<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 페이지 번호는 10개씩 묶어서 표시: 1~10, 11~20 ... --%>
<c:set var="startPage" value="${page - (page - 1) % 10}" />
<c:set var="endPage" value="${startPage + 9 < totalPage ? startPage + 9 : totalPage}" />
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>계산기</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/calc.css">
</head>
<body>

<section class="panel">
    <div class="panel-head">Calculator</div>
    <div class="panel-body">
        <%-- 백엔드가 flash 속성 last(성공) / error(실패)를 넘기면 표시 --%>
        <div class="display">
            <c:choose>
                <c:when test="${not empty error}"><span class="error"><c:out value="${error}" /></span></c:when>
                <c:when test="${not empty last}">
                    <c:out value="${last.expression}" /> = <b>${last.result.stripTrailingZeros().toPlainString()}</b>
                </c:when>
            </c:choose>
        </div>
        <form id="calc" action="insert.do" method="post">
            <input type="text" id="expr" name="expression" value="<c:out value='${expression}' />"
                   placeholder="0" aria-label="계산식" required autofocus autocomplete="off">
            <div class="keys">
                <button type="button" class="key op" onclick="clr()">C</button>
                <button type="button" class="key op" onclick="back()" aria-label="지우기">←</button>
                <button type="button" class="key op" onclick="put('(')">(</button>
                <button type="button" class="key op" onclick="put(')')">)</button>
                <button type="button" class="key" onclick="put('7')">7</button>
                <button type="button" class="key" onclick="put('8')">8</button>
                <button type="button" class="key" onclick="put('9')">9</button>
                <button type="button" class="key op" onclick="put('÷')" aria-label="나누기">÷</button>
                <button type="button" class="key" onclick="put('4')">4</button>
                <button type="button" class="key" onclick="put('5')">5</button>
                <button type="button" class="key" onclick="put('6')">6</button>
                <button type="button" class="key op" onclick="put('×')" aria-label="곱하기">×</button>
                <button type="button" class="key" onclick="put('1')">1</button>
                <button type="button" class="key" onclick="put('2')">2</button>
                <button type="button" class="key" onclick="put('3')">3</button>
                <button type="button" class="key op" onclick="put('-')" aria-label="빼기">−</button>
                <button type="button" class="key" onclick="put('0')">0</button>
                <button type="button" class="key" onclick="put('.')">.</button>
                <button type="button" class="key op" onclick="put('+')" aria-label="더하기">+</button>
                <button type="submit" class="key eq" aria-label="계산">=</button>
            </div>
        </form>
    </div>
</section>

<section class="panel">
    <div class="panel-head">History</div>
    <ul class="history">
        <%-- 최신순 정렬이라 1페이지 첫 항목이 방금 계산한 결과 --%>
        <c:forEach var="dto" items="${list}" varStatus="st">
            <li${page == 1 && st.first ? ' class="latest"' : ''}>
                <a class="item" href="detail.do?id=${dto.id}&page=${page}&size=${size}">
                    <span class="expr"><c:out value="${dto.expression}" /></span>
                    <span class="result">${dto.result.stripTrailingZeros().toPlainString()}</span>
                </a>
                <a class="del" href="delete.do?id=${dto.id}&page=${page}&size=${size}" title="삭제" aria-label="삭제">×</a>
            </li>
        </c:forEach>
        <c:if test="${empty list}">
            <li class="empty">계산 기록이 없습니다.</li>
        </c:if>
    </ul>

    <nav class="paging">
        <c:if test="${startPage > 1}"><a href="list.do?page=${startPage - 1}&size=${size}" aria-label="이전">&laquo;</a></c:if>
        <c:forEach var="p" begin="${startPage}" end="${endPage}">
            <c:choose>
                <c:when test="${p == page}"><span aria-current="page">${p}</span></c:when>
                <c:otherwise><a href="list.do?page=${p}&size=${size}">${p}</a></c:otherwise>
            </c:choose>
        </c:forEach>
        <c:if test="${endPage < totalPage}"><a href="list.do?page=${endPage + 1}&size=${size}" aria-label="다음">&raquo;</a></c:if>
    </nav>
</section>

<script>
    const expr = document.getElementById('expr');
    function put(s) { expr.value += s; expr.focus(); }
    function back() { expr.value = expr.value.slice(0, -1); expr.focus(); }
    function clr() { expr.value = ''; expr.focus(); }
    // '=' 키는 입력하지 않고 계산(제출)으로 처리. 붙여넣기로 들어온 '='는 제출 직전에 제거
    expr.addEventListener('keydown', e => {
        if (e.key === '=') { e.preventDefault(); document.getElementById('calc').requestSubmit(); }
    });
    // 키보드/붙여넣기로 들어온 * / 를 × ÷ 로 변환 (글자 수가 같아 커서 위치 유지)
    expr.addEventListener('input', () => {
        const pos = expr.selectionStart;
        const v = expr.value.replaceAll('*', '×').replaceAll('/', '÷');
        if (v !== expr.value) { expr.value = v; expr.setSelectionRange(pos, pos); }
    });
    document.getElementById('calc').addEventListener('submit', () => {
        expr.value = expr.value.replaceAll('=', '');
    });
</script>
</body>
</html>
