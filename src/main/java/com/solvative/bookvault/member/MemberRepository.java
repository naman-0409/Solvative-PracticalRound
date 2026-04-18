package com.solvative.bookvault.member;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface MemberRepository extends JpaRepository<Member, UUID> {

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, UUID id);

    @Query("""
            select m from Member m
            where lower(m.name) like lower(concat('%', :query, '%'))
               or lower(m.email) like lower(concat('%', :query, '%'))
            order by m.name asc
            """)
    List<Member> searchByNameOrEmail(String query);
}
