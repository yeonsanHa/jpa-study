package com.example.jpa_lab.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor
public class LoginHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime loginAt;

    private String ipAdress;

//    @ManyToOne(fetch = FetchType.EAGER)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id") // referencedColumnName = "id"
    private Member member;
    /*alter table if exists login_history
       add constraint FK6xil9qawblbt4abrfw6rnb1qh
       foreign key (member_id)
       references member*/

    public LoginHistory(String ipAdress, Member member) {
        this.ipAdress = ipAdress;
        this.member = member;
    }
}
