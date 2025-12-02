package com.example.todolist.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.todolist.entity.Account;

public interface AccountRepository extends JpaRepository<Account, Integer> {
	Optional<Account> findByLoginId(String loginId);
}
