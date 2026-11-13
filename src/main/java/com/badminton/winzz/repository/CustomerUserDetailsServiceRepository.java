package com.badminton.winzz.repository;

import com.badminton.winzz.models.Users;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerUserDetailsServiceRepository extends JpaRepository<Users,Long> {

    Optional<Users> findByUsername(String username);


    @Query("select u from Users u " +
            "where lower(u.username) like lower(concat('%', :q, '%')) " +
            "or lower(u.firstName) like lower(concat('%', :q, '%')) " +
            "or lower(u.lastName) like lower(concat('%', :q, '%')) " +
            "order by u.username")
    List<Users> search(@Param("q") String q, PageRequest pageable);



}
