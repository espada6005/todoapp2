package com.example.todolist.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.todolist.entity.AttachedFile;

public interface AttachedFileRepository extends JpaRepository<AttachedFile, Integer> {
	// todoIdをキーに検索する(idの昇順)
	List<AttachedFile> findByTodoIdOrderById(Integer todoId);
}
