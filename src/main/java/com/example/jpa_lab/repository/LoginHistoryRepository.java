package com.example.jpa_lab.repository;

import com.example.jpa_lab.domain.LoginHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LoginHistoryRepository extends JpaRepository<LoginHistory, Long> {

    @Query("select lh from LoginHistory lh join fetch lh.member")
    List<LoginHistory> findHistoryByFetch();

    @Query("select lh from LoginHistory lh join lh.member m where m.name =:name ")
    List<LoginHistory> findHistoryByJoin(@Param("name") String name);

    @Query("select lh, m from LoginHistory lh join lh.member m where m.name =:name ")
    List<Object[]> findHistoryMemberByJoin(@Param("name") String name); // [LoginHistory, Member]

    @Query("select lh from LoginHistory lh join fetch lh.member m where m.name =:name ")
    List<LoginHistory> findHistoryMemberByFetch(@Param("name") String name); // N+1

}
