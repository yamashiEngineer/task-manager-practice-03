package com.example.task.service;

import com.example.task.entity.Task;
import com.example.task.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TaskService {

    // ALLOWED_STATUSES（許可されたステータス）
    // 設計書には記載がない定数
    private static final List<String> ALLOWED_STATUSES = List.of("未着手", "進行中", "完了");

    private final TaskRepository taskRepository;

    // 【基本】
    public List<Task> findAll() {
        return taskRepository.findAllByOrderByDueDateAsc();
    }
    // 【発展：絞込】
    public List<Task> findAll(String categoryName, LocalDate dueDate) {
        if (categoryName == null && dueDate == null) {
            return taskRepository.findAllByOrderByDueDateAsc();
        }
        return taskRepository.findByFilter(categoryName, dueDate);
    }

    public List<String> getCategories() {
        return List.of("開発", "デザイン", "資料作成", "障害対応");
    }

    // トランザクション
    @Transactional
    public void create(Task task) {
        validateTask(task);
        checkDuplicate(task);
        taskRepository.save(task);
    }

    @Transactional
    public void update(Long id, Task task) {
        Task existing = taskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("指定されたタスクが存在しません。"));

        task.setId(id);
        validateTask(task);
        checkDuplicate(task);

        existing.setTitle(task.getTitle());
        existing.setCategoryName(task.getCategoryName());
        existing.setDueDate(task.getDueDate());
        existing.setStatus(task.getStatus());
        existing.setNote(task.getNote());

        taskRepository.save(existing);
    }

    public Optional<Task> findById(Long id) {
        return taskRepository.findById(id);
    }

    @Transactional
    public void deleteById(Long id) {
        taskRepository.deleteById(id);
    }

    // 【注意】文言はアプリに合わせること
    private void validateTask(Task task) {
        // 必須チェック
        if (task.getTitle() == null || task.getTitle().isBlank()) {
            throw new IllegalArgumentException("タスク名を入力してください。");
        }
        // 必須チェック
        if (task.getCategoryName() == null || task.getCategoryName().isBlank()) {
            throw new IllegalArgumentException("タスク種別を選択してください。");
        }
        // 必須チェック
        if (task.getDueDate() == null) {
            throw new IllegalArgumentException("完了予定日を入力してください。");
        }
        // 必須チェック
        if (task.getStatus() == null || task.getStatus().isBlank()) {
            throw new IllegalArgumentException("ステータスを選択してください。");
        }
        // ステータスチェック
        if (!ALLOWED_STATUSES.contains(task.getStatus())) {
            throw new IllegalArgumentException("ステータスは「未着手」「進行中」「完了」のいずれかを選択してください。");
        }
        // 文字制限
        if (task.getTitle().length() > 200) {
            throw new IllegalArgumentException("件名は200文字以内で入力してください。");
        }
        // 文字制限
        if (task.getNote() != null && task.getNote().length() > 500) {
            throw new IllegalArgumentException("備考は500文字以内で入力してください。");
        }
    }

    private void checkDuplicate(Task task) {
        boolean duplicated;
        if (task.getId() == null) {
            duplicated = taskRepository.existsByTitleAndCategoryName(
                    task.getTitle(), task.getCategoryName());
        } else {
            duplicated = taskRepository.existsByTitleAndCategoryNameAndIdNot(
                    task.getTitle(), task.getCategoryName(), task.getId());
        }
        if (duplicated) {
            throw new IllegalArgumentException("同じタスク種別に同名のタスクが既に登録されています。");
        }
    }
}
