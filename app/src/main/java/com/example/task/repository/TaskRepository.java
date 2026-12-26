package com.example.task.repository;

import com.example.task.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

// class ⇒ interfaceに変更しておく
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findAllByOrderByDueDateAsc();

    // 【発展：絞込】
    @Query("SELECT e FROM Task e WHERE (:categoryName IS NULL OR :categoryName = ''  OR e.categoryName = :categoryName) AND (:dueDate IS NULL OR e.dueDate = :dueDate)ORDER BY e.dueDate ASC")
    List<Task> findByFilter(
            @Param("categoryName") String categoryName,
            @Param("dueDate") LocalDate dueDate);

    // 新規登録用（同一のタスク名・タスク種別（文字列）を持つデータがDB上に存在するか判定）
    // メソッドの引数（titleとcategoryName）の値が、:titleと:categoryNameに渡される
    @Query("SELECT COUNT(e) > 0 FROM Task e WHERE e.title = :title AND e.categoryName = :categoryName")
    boolean existsByTitleAndCategoryName(
            @Param("title") String title,
            @Param("categoryName") String categoryName);

    // 更新用（自分自身のIDを除外した上で、同一のタスク名・タスク種別（文字列）を持つデータが存在するか判定）
    @Query("SELECT COUNT(e) > 0 FROM Task e WHERE e.title = :title AND e.categoryName = :categoryName AND e.id <> :id")
    boolean existsByTitleAndCategoryNameAndIdNot(
            @Param("title") String title,
            @Param("categoryName") String categoryName,
            @Param("id") Long id);


}
