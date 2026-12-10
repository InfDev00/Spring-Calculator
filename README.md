# 웹 계산기

Spring Core와 MVC 기초를 다지기 위한 학습용 웹 계산기. 공부한 내용을 기록한다.

## 사용 기술

| 구분 | 기술 | 버전 |
|---|---|---|
| 언어 | Java | 25 |
| 프레임워크 | Spring Core / MVC (XML 설정, Spring Boot 미사용) | 7.1.0 |
| 영속성 | MyBatis (어노테이션 매퍼) + mybatis-spring | 3.6.0 / 4.1.0 |
| DB | MySQL (mysql-connector-j) + commons-dbcp2 커넥션 풀 | 26.10.0 / 2.14.0 |
| 뷰 | JSP + JSTL | 3.0 |
| 서버 | Tomcat (Jakarta Servlet) | Servlet 6.1 |
| 빌드 / 테스트 | Maven / JUnit Jupiter | - / 6.1.3 |

## 폴더 구조

```
src/main/java
├─ controller/
│   └─ CalcController          요청 매핑 (*.do)
├─ service/
│   ├─ CalcService(Impl)       페이징 계산, 계산 후 저장
│   └─ Calculator              계산식 파서
└─ model/
    ├─ dto/CalcDto             calc 테이블 한 행
    └─ repository/CalcRepository   MyBatis 매퍼 (SQL)

src/main/resources
├─ sql/schema.sql              DB / 테이블 생성
└─ db.properties.example       DB 접속 정보 형식 (복사해서 db.properties 로 사용, gitignore 대상)

src/main/webapp
├─ WEB-INF/web.xml             ContextLoaderListener, DispatcherServlet(*.do), 인코딩 필터
├─ WEB-INF/spring/appServlet/
│   ├─ application-context.xml root 컨텍스트: Service, MyBatis, DataSource, 트랜잭션
│   └─ servlet-context.xml     servlet 컨텍스트: Controller, ViewResolver
├─ WEB-INF/views/              JSP (list: 계산기 + history, detail: 상세)
└─ css/

src/test/java
└─ service/CalculatorTest      계산 로직 단위 테스트
```

- root 컨텍스트(`ContextLoaderListener`)가 부모, servlet 컨텍스트(`DispatcherServlet`)가 자식이다.
  자식에 있는 Controller 는 부모의 Service 빈을 주입받을 수 있다.

## MyBatis

XML 매퍼 파일 없이 **인터페이스 + 어노테이션 SQL** 로 구현했다.

### 1. 빈 등록 (`application-context.xml`)
```xml
<mybatis-spring:scan base-package="model.repository" />

<bean id="sqlSessionFactory" class="org.mybatis.spring.SqlSessionFactoryBean">
    <property name="dataSource" ref="dataSource" />
</bean>
```
- `mybatis-spring:scan` 이 `model.repository` 의 매퍼 인터페이스를 찾아, 그 인터페이스를 구현하는 **프록시 객체를 빈으로 등록**한다.
  구현 클래스를 직접 만들지 않아도 `CalcServiceImpl` 생성자에 `CalcRepository` 가 주입된다.
- 프록시는 메서드가 호출되면 어노테이션의 SQL 을 `SqlSessionFactory`(→ `dataSource`) 로 실행하고 결과를 반환 타입으로 변환한다.

### 2. 매퍼 (`CalcRepository`)
```java
@Mapper
public interface CalcRepository {
    @Select("SELECT * FROM calc ORDER BY id DESC LIMIT #{size} OFFSET #{offset}")
    List<CalcDto> findAll(@Param("offset") int offset, @Param("size") int size);

    @Select("SELECT COUNT(*) FROM calc")
    int count();

    @Select("SELECT * FROM calc WHERE id = #{id}")
    CalcDto findById(int id);

    @Insert("INSERT INTO calc(expression, result) VALUES (#{expression}, #{result})")
    int insert(CalcDto dto);

    @Delete("DELETE FROM calc WHERE id = #{id}")
    int delete(int id);
}
```

### 3. 파라미터 바인딩 (`#{}`)
| 경우 | 방식 |
|---|---|
| 파라미터 1개 (`findById(int id)`) | 이름과 상관없이 `#{id}` 로 참조 |
| 객체 1개 (`insert(CalcDto dto)`) | `#{expression}` → `dto.getExpression()` 처럼 프로퍼티로 참조 |
| 파라미터 2개 이상 (`findAll`) | **`@Param` 필수**. 컴파일 옵션 `-parameters` 가 없으면 실제 이름이 사라져 `arg0`, `param1` 로만 찾을 수 있다 |

- `#{}` 는 `PreparedStatement` 의 `?` 바인딩이라 SQL 인젝션에 안전하다. (`${}` 는 문자열을 그대로 붙이므로 사용자 입력에 쓰면 안 된다.)
- 페이징 offset 은 Service 에서 `(page - 1) * size` 로 계산해 넘긴다.

### 4. 결과 매핑 (`SELECT *` → `CalcDto`)
- **컬럼 이름 = 필드 이름**이면 자동 매핑된다. 테이블 컬럼을 `createdAt` 처럼 camelCase 로 만들어 별도 `resultMap` 이나 `mapUnderscoreToCamelCase` 설정이 필요 없다.
- `CalcDto` 에는 setter 가 없다. MyBatis 는 기본 생성자로 객체를 만든 뒤, setter 가 없으면 **리플렉션으로 필드에 직접** 값을 넣는다.
- 타입 변환은 MyBatis 기본 TypeHandler 가 처리한다: `INT`→`int`, `VARCHAR`→`String`, `DECIMAL`→`BigDecimal`, `TIMESTAMP`→`LocalDateTime`.
- 조회 결과가 없으면 `findById` 는 `null` 을 반환한다.
- `insert`/`delete` 의 반환값 `int` 는 영향받은 행 수. `id`, `createdAt` 은 DB 가 채우므로 insert 후 dto 에는 들어있지 않다
  (필요하면 `@Options(useGeneratedKeys = true, keyProperty = "id")`).
