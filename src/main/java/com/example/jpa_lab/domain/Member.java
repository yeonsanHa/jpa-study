package com.example.jpa_lab.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // + 필요한 생성자 직접 작성
//@Table(name = "members") // 테이블명
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100) // varchar(100) 문자열에 의미 있는 옵션
    private String name;
    private String phone; // varchar(225)가 default
    private String email;
//    @Column(name = "status")
    private String status;

    // id는 자동 생성이므로 외부에서 받을 수 없도록 제외
    public Member(String name, String phone, String email, String status) {
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.status = status;
    }

    public void changeName(String name) {
        this.name = name;
    }

}
