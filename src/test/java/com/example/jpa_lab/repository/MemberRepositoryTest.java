package com.example.jpa_lab.repository;

import com.example.jpa_lab.domain.Member;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
public class MemberRepositoryTest {
    /*JUnit이 테스트용 Spring Context를 잠깐 띄움
    끝나면 Spring Context 종료*/

    /*따라서 각 테스트는 독립적으로 실행될 수 있어야 함*/
    @Autowired
    MemberRepository memberRepository;

    Member member;

    @Autowired
    EntityManager entityManager;

    @BeforeEach
    void setMember(){
        this.member = new Member("연산", "00011112222", "ys@email.com", "0");
    }

    @Disabled
    @Test
    void saveMember(){

        Member savedMember = memberRepository.save(member);
        System.out.println(">>>> savedMember id :: " + savedMember.getId());
        System.out.println(">>>> savedMember name :: " + savedMember.getName());

    }

    @Disabled
    @Test
    @Transactional
    void findMemberById(){

        Member savedMember = memberRepository.save(member);
        System.out.println(">>>> savedMember id :: " + savedMember.getId());
        System.out.println(">>>> savedMember name :: " + savedMember.getName());

        Member foundMember = memberRepository.findById(savedMember.getId())
                .orElseThrow(); // Optional<T>는 값이 있을 수도 있고 없을 수도 있다는 걸 표현하는 wrapper 클래스
        System.out.println(">>>> foundMember id :: " + foundMember.getId());
        System.out.println(">>>> foundMember name :: " + foundMember.getName());

    }

    @Disabled
    @Test
    @Transactional
    void updateMember(){

        Member savedMember = memberRepository.save(member);
        System.out.println(">>>> savedMember id :: " + savedMember.getId());
        System.out.println(">>>> savedMember name :: " + savedMember.getName());

        entityManager.flush(); // SQL 실행
        entityManager.clear(); // 캐시 비움
        /*em.clear()
                = 영속성 컨텍스트에서 관리 대상만 제거
                = 자바 객체 변수 savedMember 자체를 삭제하는 건 아님*/

        Member foundMember = memberRepository.findById(savedMember.getId())
                .orElseThrow(); // Optional<T>는 값이 있을 수도 있고 없을 수도 있다는 걸 표현하는 wrapper 클래스
        System.out.println(">>>> foundMember id :: " + foundMember.getId());
        System.out.println(">>>> foundMember name :: " + foundMember.getName());

        foundMember.changeName("연산");
        entityManager.flush();
        entityManager.clear();

        Member updatedMember = memberRepository.findById(foundMember.getId())
                .orElseThrow();
        System.out.println(">>>> updatedMember id :: " + updatedMember.getId());
        System.out.println(">>>> updatedMember name :: " + updatedMember.getName());

    }

    @Test
    @Transactional
    void findAllMember(){

            memberRepository.save(new Member("하연산", "00011112222", "test1@test.com", "0"));
            memberRepository.save(new Member("김연산", "11122223333","test2@test.com", "1"));

            entityManager.flush();
            entityManager.clear();

            List<Member> members = memberRepository.findAll();

            for (Member member : members) {
                System.out.println(">>>> findAllmember id :: " + member.getId());
                System.out.println(">>>> findAllmember name :: " + member.getName());
            }
        }

    @Test
    @Transactional
    void deleteMember(){

        Member savedMember = memberRepository.save(member);
        entityManager.flush();
        entityManager.clear();

        Member foundMember = memberRepository.findById(savedMember.getId()).orElseThrow();
        entityManager.flush();
        entityManager.clear();
        System.out.println(">>>> foundMember id :: " + member.getId());
        System.out.println(">>>> foundMember name :: " + member.getName());

        memberRepository.deleteById(foundMember.getId());
        System.out.println(">>>> delete Member");

        boolean isPresent = memberRepository.findById(savedMember.getId()).isPresent();
        System.out.println(">>>> select Member isPresent :: " + isPresent);

    }
}
