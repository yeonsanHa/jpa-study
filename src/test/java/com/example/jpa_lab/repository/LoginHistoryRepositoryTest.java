package com.example.jpa_lab.repository;

import com.example.jpa_lab.domain.LoginHistory;
import com.example.jpa_lab.domain.Member;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class LoginHistoryRepositoryTest {

    @Autowired
    MemberRepository memberRepository;

    @Autowired
    LoginHistoryRepository loginHistoryRepository;

    Member member;

    @Autowired
    EntityManager entityManager;

    @BeforeEach
    void setMember(){
        this.member = new Member("연산", "00011112222", "ys@email.com", "1");
    }

    /*LoginHistory 저장*/
    @Disabled
    @Test
    @Transactional
    void saveLoginHistory(){

        Member savedMember = memberRepository.save(member);

        LoginHistory history = new LoginHistory("127.0.0.1", savedMember);
        loginHistoryRepository.save(history);

        entityManager.flush();
        entityManager.clear();

        LoginHistory foundHistory = loginHistoryRepository.findById(history.getId()).get();

        assertThat(foundHistory.getIpAdress()).isEqualTo("127.0.0.1");

    }

    /*Lazy Loading 확인*/
    @Disabled
    @Test
    @Transactional
    void checkLazyLoading(){

        Member savedMember = memberRepository.save(member);

        LoginHistory history = new LoginHistory("127.0.0.1", savedMember);
        loginHistoryRepository.save(history);

        entityManager.flush();
        entityManager.clear();

        System.out.println(">>>> select LoginHistory");
        LoginHistory foundHistory = loginHistoryRepository.findById(history.getId()).get();

        Member foundMember = foundHistory.getMember();
        System.out.println(">>>> foundMember getClass >> Member$HibernateProxy 예상 :: " + foundMember.getClass());
        // >>>> getMember class :: class com.example.jpa_lab.domain.Member$HibernateProxy
        // Hibernate 프록시 객체가 들어와 있다

        System.out.println(">>>> foundMember id 확인 >> Proxy");
        assertThat(foundMember.getId()).isEqualTo(member.getId());

        System.out.println(">>>> foundMember name 확인 >> lazy loading >> select");
        assertThat(foundMember.getName()).isEqualTo(member.getName());

    }

    @Disabled
    @Test
    @Transactional
    void findAll() {

        System.out.println(">>>> save Member1,2,3");
        Member member1 = memberRepository.save(new Member("하연산", "000", "0@email.com", "0"));
        Member member2 = memberRepository.save(new Member("김연산", "111", "1@email.com", "1"));
        Member member3 = memberRepository.save(new Member("박연산", "222", "2@email.com", "1"));

        System.out.println(">>>> save LoginHistory member1,2,3");
        loginHistoryRepository.save(new LoginHistory("127.0.0.1", member1));
        loginHistoryRepository.save(new LoginHistory("127.0.0.2", member2));
        loginHistoryRepository.save(new LoginHistory("127.0.0.3", member3));

        entityManager.flush();
        entityManager.clear();

        System.out.println(">>>> findAll LoginHistory");
        List<LoginHistory> historyList = loginHistoryRepository.findAll();

        for (LoginHistory history : historyList) {
            System.out.println(">>>> memeber name 확인 >> select :: " + history.getMember().getName());
        }
    }

    @Disabled
    @Test
    @Transactional
    void findHistoryFetch(){

        System.out.println(">>>> save Member1,2,3");
        Member member1 = memberRepository.save(new Member("하연산","000","0@email.com","0"));
        Member member2 = memberRepository.save(new Member("김연산","111","1@email.com","1"));
        Member member3 = memberRepository.save(new Member("박연산","222","2@email.com","1"));

        System.out.println(">>>> save LoginHistory member1,2,3");
        loginHistoryRepository.save(new LoginHistory("127.0.0.1", member1));
        loginHistoryRepository.save(new LoginHistory("127.0.0.2", member2));
        loginHistoryRepository.save(new LoginHistory("127.0.0.3", member3));

        entityManager.flush();
        entityManager.clear();

        System.out.println(">>>> findAll LoginHistory >> fetch join");
        List<LoginHistory> historyList = loginHistoryRepository.findHistoryByFetch();
        /*    select
                lh1_0 + m1_0 두 테이블 다 포함
            from
                login_history lh1_0
            join
                member m1_0
        */
        for(LoginHistory history : historyList) {
            System.out.println(">>>> member getClass >> jpa_lab.domain.Member 예상 :: " + history.getMember().getClass());
            System.out.println(">>>> member name 확인 :: " + history.getMember().getName());
        }

    }

    @Test
    @Transactional
    void findHistoryJoin() {

        System.out.println(">>>> save Member1,2,3");
        Member member1 = memberRepository.save(new Member("하연산", "000", "0@email.com", "0"));
        Member member2 = memberRepository.save(new Member("김연산", "111", "1@email.com", "1"));
        Member member3 = memberRepository.save(new Member("박연산", "222", "2@email.com", "1"));

        System.out.println(">>>> save LoginHistory member1,2,3");
        loginHistoryRepository.save(new LoginHistory("127.0.0.1", member1));
        loginHistoryRepository.save(new LoginHistory("127.0.0.2", member2));
        loginHistoryRepository.save(new LoginHistory("127.0.0.3", member3));

        entityManager.flush();
        entityManager.clear();

        System.out.println(">>>> find LoginHistory by name >> join");
        // @Query("select lh from LoginHistory lh join lh.member m where m.name =:name ")
        List<LoginHistory> historyList = loginHistoryRepository.findHistoryByJoin("하연산");

        assertThat(historyList).hasSize(1);

        for (LoginHistory history : historyList) {
            System.out.println(">>>> member getClass >> Proxy 예상 :: " + history.getMember().getClass());
            System.out.println(">>>> memeber name 확인 >> select :: " + history.getMember().getName());
        }
    }

    @Test
    @Transactional
    void findHistoryMemberJoin() {

        System.out.println(">>>> save Member1,2,3");
        Member member1 = memberRepository.save(new Member("하연산", "000", "0@email.com", "0"));
        Member member2 = memberRepository.save(new Member("김연산", "111", "1@email.com", "1"));
        Member member3 = memberRepository.save(new Member("박연산", "222", "2@email.com", "1"));

        System.out.println(">>>> save LoginHistory member1,2,3");
        loginHistoryRepository.save(new LoginHistory("127.0.0.1", member1));
        loginHistoryRepository.save(new LoginHistory("127.0.0.2", member2));
        loginHistoryRepository.save(new LoginHistory("127.0.0.3", member3));

        entityManager.flush();
        entityManager.clear();

        System.out.println(">>>> find findHistoryMember by name >> join");
        // @Query("select lh, m from LoginHistory lh join lh.member m where m.name =:name ")
        List<Object[]> joinList = loginHistoryRepository.findHistoryMemberByJoin("하연산");

        assertThat(joinList).hasSize(1);

        for (Object[] history : joinList) {
            LoginHistory login = (LoginHistory) history[0];
            Member member = (Member) history[1];

            System.out.println(">>>> member getClass >> jpa_lab.domain.Member 예상 :: " + member.getClass());
            System.out.println(">>>> memeber name 확인 :: " + member.getName());
        }
    }

    @Test
    @Transactional
    void findHistoryMemberFetch() {

        System.out.println(">>>> save Member1,2,3");
        Member member1 = memberRepository.save(new Member("하연산", "000", "0@email.com", "0"));
        Member member2 = memberRepository.save(new Member("김연산", "111", "1@email.com", "1"));
        Member member3 = memberRepository.save(new Member("박연산", "222", "2@email.com", "1"));

        System.out.println(">>>> save LoginHistory member1,2,3");
        loginHistoryRepository.save(new LoginHistory("127.0.0.1", member1));
        loginHistoryRepository.save(new LoginHistory("127.0.0.2", member2));
        loginHistoryRepository.save(new LoginHistory("127.0.0.3", member3));

        entityManager.flush();
        entityManager.clear();

        System.out.println(">>>> find findHistoryMember by name >> fetch join");
        // @Query("select lh from LoginHistory lh join fetch lh.member m where m.name =:name ")
        List<LoginHistory> fetchList = loginHistoryRepository.findHistoryMemberByFetch("하연산");

        assertThat(fetchList).hasSize(1);

        for (LoginHistory history : fetchList) {
            System.out.println(">>>> member getClass >> jpa_lab.domain.Member 예상 :: " + history.getMember().getClass());
            System.out.println(">>>> memeber name 확인 :: " + history.getMember().getName());
        }
    }

}
