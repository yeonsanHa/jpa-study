## 회원(Member)과 로그인 이력(LoginHistory)을 만들어서 아래 흐름을 직접 확인한다.
1. Entity 매핑
2. Repository 사용
3. 연관관계
4. Dirty Checking
5. Lazy Loading
    - FetchType.LAZY: LoginHistory 조회 시 Member는 프록시로 두고, member.getName()처럼 실제 필드 접근 시 select가 발생한다.
    - FetchType.EAGER: LoginHistory 조회 시점에 left join으로 Member까지 함께 조회한다.
6. N+1 문제
7. fetch join으로 해결

## API 목록
POST /members
GET /members/{id}
PATCH /members/{id}
POST /members/{id}/login-histories