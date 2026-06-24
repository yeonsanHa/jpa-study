# JPA Study

Spring Boot와 Spring Data JPA를 사용해 JPA의 핵심 동작을 테스트 코드로 확인한 학습 프로젝트

## 학습 목표

1. Entity 매핑
2. Repository 사용
3. 연관관계
4. Dirty Checking
5. Lazy Loading
6. N+1 문제
7. fetch join으로 해결

## 기술 스택

* Java
* Spring Boot
* Spring Data JPA
* H2 Database
* JUnit
* AssertJ

## 주요 학습 내용

### 1. Entity 매핑

`Member`, `LoginHistory` 엔티티를 생성하고 JPA 어노테이션을 사용해 테이블과 매핑

* `@Entity`
* `@Id`
* `@GeneratedValue`
* 기본 컬럼 매핑

### 2. Repository 사용

`JpaRepository`를 상속한 Repository를 생성하고 기본 CRUD 동작을 테스트

* `save`
* `findById`
* `findAll`
* `delete`

### 3. 연관관계

`Member`와 `LoginHistory`는 1:N 관계

* 한 명의 Member는 여러 LoginHistory를 가질 수 있습니다.
* 하나의 LoginHistory는 하나의 Member에 속합니다.
* `LoginHistory`에서 `@ManyToOne`과 `@JoinColumn(name = "member_id")`를 사용해 FK 관계를 매핑

```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "member_id")
private Member member;
```

DB 기준으로는 `login_history.member_id`가 `member.id`를 참조합니다.

### 4. Dirty Checking

`@Transactional` 안에서 영속 상태의 엔티티 값을 변경하면, 별도의 `save()` 호출 없이 flush 또는 commit 시점에 update SQL이 발생하는 것을 확인

```java
Member foundMember = memberRepository.findById(member.getId()).get();
foundMember.changeName("updatedName");
```

### 5. Lazy Loading

`FetchType.LAZY` 설정 시 `LoginHistory`를 조회해도 연관된 `Member`는 바로 조회되지 않고 프록시 객체로 관리됩니다.

이후 `member.getName()`처럼 실제 필드에 접근하는 시점에 select SQL이 발생하는 것을 확인

* `FetchType.LAZY`: 실제 필드 접근 시 select 발생
* `FetchType.EAGER`: `LoginHistory` 조회 시점에 `Member`까지 함께 조회

### 6. N+1 문제

`LoginHistory` 목록을 조회한 뒤 반복문에서 `history.getMember().getName()`을 호출하면, 목록 조회 1번 이후 각 연관 객체 조회가 N번 추가로 발생할 수 있습니다.

즉, 총 SQL이 `1 + N`번 발생합니다.

### 7. fetch join

`join fetch`를 사용해 `LoginHistory` 조회 시 연관된 `Member`까지 한 번에 조회하도록 처리

```java
@Query("select lh from LoginHistory lh join fetch lh.member")
List<LoginHistory> findAllWithMember();
```

fetch join을 사용하면 반복문에서 `history.getMember().getName()`을 호출해도 추가 select가 발생하지 않습니다.

## join vs fetch join

| JPQL                                                  | 반환 타입                | 목적               | 연관 객체 추가 select |
| ----------------------------------------------------- | -------------------- | ---------------- | --------------- |
| `select lh from LoginHistory lh join lh.member m`     | `List<LoginHistory>` | 조건/필터링용 조인       | 발생 가능           |
| `select lh, m from LoginHistory lh join lh.member m`  | `List<Object[]>`     | 두 엔티티를 결과로 함께 받기 | 보통 발생하지 않음      |
| `select lh from LoginHistory lh join fetch lh.member` | `List<LoginHistory>` | 연관 엔티티까지 함께 로딩   | 발생하지 않음         |

일반 `join`은 주로 조건을 걸기 위한 조인이고, `fetch join`은 연관 엔티티를 함께 로딩하기 위한 조인
N+1 문제 해결 목적이라면 일반 `join`이 아니라 `fetch join`을 사용하는 것이 적합

## 테스트로 확인한 내용

* Entity 저장 시 insert SQL 발생
* `flush()`와 `clear()`를 통한 SQL 실행 시점 확인
* Dirty Checking으로 update SQL 발생 확인
* Lazy Loading 시 프록시 객체 확인
* EAGER 설정 시 left join 조회 확인
* N+1 문제 발생 확인
* fetch join으로 추가 select 제거 확인
* fetch join과 join 비교