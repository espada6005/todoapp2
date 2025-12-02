package com.example.todolist.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.todolist.entity.Todo;

public interface TodoRepository extends JpaRepository<Todo, Integer> {
	//	List<Todo> findAllByOrderById();
	List<Todo> findByOwnerIdOrderById(Integer accountId);
}
