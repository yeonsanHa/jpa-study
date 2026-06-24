## 회원(Member)과 로그인 이력(LoginHistory)을 만들어서 아래 흐름을 직접 확인한다.
1. Entity 매핑
2. Repository 사용
3. 연관관계
4. Dirty Checking
5. Lazy Loading
    - FetchType.LAZY: LoginHistory 조회 시 Member는 프록시로 두고, member.getName()처럼 실제 필드 접근 시 select가 발생한다.
    - FetchType.EAGER: LoginHistory 조회 시점에 left join으로 Member까지 함께 조회한다.
6. N+1 문제
   - 처음 목록 조회 1번 + 연관 데이터 조회 N번 = 총 N+1번 SQL 발생
7. fetch join으로 해결
   - join fetch는 연관 엔티티까지 함께 조회해서 영속성 컨텍스트에 올린다.
   - 따라서 LAZY 연관관계에서 N+1 문제를 해결할 때는 join이 아니라 fetch join을 사용한다.
8. join
   - `select lh, m`처럼 두 엔티티를 모두 조회할 수도 있지만, 반환 타입이 `List<Object[]>`가 되어 사용이 번거롭다.
   - `LoginHistory`를 중심으로 조회하면서 `history.getMember()`까지 함께 초기화하고 싶다면 `fetch join`이 더 적합하다.
   - 이 방식은 `LoginHistory`와 `Member`를 각각 별도 결과로 받고 싶을 때 사용한다.
   - `select new com.example.dto.LoginHistoryMemberDto(lh.id, lh.ipAddress, m.name)` 엔티티 그래프를 채우는 게 아니라 화면/응답용 데이터만 뽑는 방식으로 사용 가능하다.
   
## API 목록
POST /members
GET /members/{id}
PATCH /members/{id}
POST /members/{id}/login-histories