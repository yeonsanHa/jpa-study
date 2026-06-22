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
//    @Disabled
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
//    @Disabled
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

}
