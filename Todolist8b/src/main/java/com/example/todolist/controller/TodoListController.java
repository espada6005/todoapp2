package com.example.todolist.controller;

import java.util.Locale;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import com.example.todolist.dao.TodoDaoImpl;
import com.example.todolist.entity.Todo;
import com.example.todolist.form.TodoData;
import com.example.todolist.form.TodoQuery;
import com.example.todolist.repository.TodoRepository;
import com.example.todolist.service.TodoService;

import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class TodoListController {
	private final TodoRepository todoRepository;
	private final TodoService todoService;
	private final HttpSession session;

	@PersistenceContext
	private EntityManager entityManager;
	TodoDaoImpl todoDaoImpl;

	@PostConstruct
	public void init() {
		todoDaoImpl = new TodoDaoImpl(entityManager);
	}

	// ToDo一覧表示
	@GetMapping("/todo")
	public ModelAndView showTodoList(ModelAndView mav,
			@PageableDefault(page = 0, size = 5, sort = "id") Pageable pageable) {
		// sessionから前回の検索条件を取得
		TodoQuery todoQuery = (TodoQuery) session.getAttribute("todoQuery");
		if (todoQuery == null) {
			// なければ初期値を使う
			todoQuery = new TodoQuery();
			session.setAttribute("todoQuery", todoQuery);
		}

		// sessionから前回のpageableを取得
		Pageable prevPageable = (Pageable) session.getAttribute("prevPageable");
		if (prevPageable == null) {
			// なければ@PageableDefaultを使う
			prevPageable = pageable;
			session.setAttribute("prevPageable", prevPageable);
		}

		mav.setViewName("todoList");

		// Todo検索
		Page<Todo> todoPage = todoDaoImpl.findByCriteria(todoQuery, prevPageable);
		mav.addObject("todoQuery", todoQuery); // 検索条件
		mav.addObject("todoPage", todoPage); // page情報
		mav.addObject("todoList", todoPage.getContent()); // 検索結果

		return mav;
	}

	// ToDo表示
	@GetMapping("/todo/{id}")
	public ModelAndView todoById(@PathVariable(name = "id") int id, ModelAndView mav) {
		mav.setViewName("todoForm");
		Todo todo = todoRepository.findById(id).get();
		mav.addObject("todoData", todo);
		session.setAttribute("mode", "update");
		return mav;
	}

	// ToDo入力フォーム表示
	@PostMapping("/todo/create/form")
	public ModelAndView createTodo(ModelAndView mav) {
		mav.setViewName("todoForm");
		mav.addObject("todoData", new TodoData());
		session.setAttribute("mode", "create");
		return mav;
	}

	// ToDo追加処理
	@PostMapping("/todo/create/do")
	public String createTodo(@ModelAttribute @Validated TodoData todoData, BindingResult result,
			Model model, Locale locale) {
		// エラーチェック
		boolean isValid = todoService.isValid(todoData, result, true, locale);
		if (!result.hasErrors() && isValid) {
			// エラーなし -> 追加
			Todo todo = todoData.toEntity();
			todoRepository.saveAndFlush(todo);
			return "redirect:/todo";

		} else {
			// エラーあり
			// model.addAttribute("todoData", todoData);
			return "todoForm";
		}
	}

	// ToDo更新処理
	@PostMapping("/todo/update")
	public String updateTodo(@ModelAttribute @Validated TodoData todoData, BindingResult result,
			Model model, Locale locale) {
		// エラーチェック
		boolean isValid = todoService.isValid(todoData, result, false, locale);
		if (!result.hasErrors() && isValid) {
			// エラーなし -> 更新
			Todo todo = todoData.toEntity();
			todoRepository.saveAndFlush(todo);
			return "redirect:/todo";

		} else {
			// エラーあり
			// model.addAttribute("todoData", todoData);
			return "todoForm";
		}
	}

	// ToDo削除処理
	@PostMapping("/todo/delete")
	public String deleteTodo(@ModelAttribute TodoData todoData) {
		// 削除
		todoRepository.deleteById(todoData.getId());
		return "redirect:/todo";
	}

	// ToDo検索処理
	@PostMapping("/todo/query")
	public ModelAndView queryTodo(@ModelAttribute TodoQuery todoQuery, BindingResult result,
			@PageableDefault(page = 0, size = 5, sort = "id") Pageable pageable,
			ModelAndView mav, Locale locale) {
		mav.setViewName("todoList");

		Page<Todo> todoPage = null;
		if (todoService.isValid(todoQuery, result, locale)) {
			// エラーがなければ検索
			todoPage = todoDaoImpl.findByCriteria(todoQuery, pageable);

			// 入力された検索条件をsessionへ保存
			session.setAttribute("todoQuery", todoQuery);

			mav.addObject("todoPage", todoPage);
			mav.addObject("todoList", todoPage.getContent());

		} else {
			// 検索条件エラーあり
			mav.addObject("todoPage", null);
			mav.addObject("todoList", null);
		}

		// mav.addObject("todoQuery", todoQuery);
		return mav;
	}

	// ページリンク押下時
	@GetMapping("/todo/query")
	public ModelAndView queryTodo(@PageableDefault(page = 0, size = 5, sort = "id") Pageable pageable,
			ModelAndView mav) {
		// 現在のページ位置を保存
		session.setAttribute("prevPageable", pageable);

		mav.setViewName("todoList");

		// sessionに保存されている条件で検索
		TodoQuery todoQuery = (TodoQuery) session.getAttribute("todoQuery");
		Page<Todo> todoPage = todoDaoImpl.findByCriteria(todoQuery, pageable);

		mav.addObject("todoQuery", todoQuery); // 検索条件
		mav.addObject("todoPage", todoPage); // page情報
		mav.addObject("todoList", todoPage.getContent()); // 検索結果

		return mav;
	}

	// ToDo一覧へ戻る
	@PostMapping("/todo/cancel")
	public String cancel() {
		return "redirect:/todo";
	}
}
