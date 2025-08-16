package com.example.mapper;

import com.example.model.Task;
import com.example.model.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;
@Mapper
public interface TodoMapper {
    int createUser(User  user);
    User getUserByUsername(String username);

    int createTask(Task  task);
    List<Task> getTasksByUserId(Long userId, int page, int pageSize);
    Long getTaskCountByUserId(Long userId);
    int updateTaskStatus(@Param("id") int id, @Param("done") boolean done);
    int deleteTaskById(@Param("id") Long id);
    int clearCompletedTasks(Long userId);

    int updateTaskOrder(Map<String, Object> params);

    void updateEmail(long id,String email);
    void updatePasswordByUser(String username, String encodedPassword);

    Task getTaskById(Long taskId);

    void updateTask(Task task);

    void saveEmail(String sender, String receiver, String content, int status, Date sendTime);

    boolean getUserByEmail(String recipientEmail);

    List<Task> searchTasksByUserId(Long userId, String keyword, int page, int pageSize);

    int searchTaskCountByUserId(Long userId, String keyword);

    void batchUpdateTaskSortOrder(List<Task> tasks);

    User getUserByUserId(Long userId);
}
