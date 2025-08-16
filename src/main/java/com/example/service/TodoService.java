package com.example.service;

import com.example.mapper.TodoMapper;
import com.example.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class TodoService {
    @Autowired
    private TodoMapper todoMapper;

    // 创建任务
    public void createTask(Task task) {
        todoMapper.createTask(task);
    }
    // 创建用户
    public void createUser(User user) {
        todoMapper.createUser(user);
    }

    // 获取用户任务
    public List<Task> getTasksByUserId(Long userId,int page, int pageSize) {
        return todoMapper.getTasksByUserId(userId, page, pageSize);
    }

    /**
     * 获取用户任务总数
     * @param userId 用户ID
     * @return 任务总数
     */
    public Long getTaskCountByUserId(Long userId) {
        return todoMapper.getTaskCountByUserId(userId);
    }


    // 删除任务
    public void deleteTaskById(Long id) {
        todoMapper.deleteTaskById(id);
    }


    // 搜索任务
    public List<Task> searchTasksByUserId(Long userId, String keyword, int page, int pageSize){
        return todoMapper.searchTasksByUserId(userId, keyword, page, pageSize);
    }

    public int searchTaskCountByUserId(Long userId, String keyword) {
        return todoMapper.searchTaskCountByUserId(userId, keyword);
    }

    // 获取用户信息
    public User getUserByUsername(String username) {
        return todoMapper.getUserByUsername(username);
    }

    public void updateEmail(Long id,String  email) {
        todoMapper.updateEmail(id,email);
    }

    public void updatePasswordByUser(String username, String encodedPassword) {
        todoMapper.updatePasswordByUser(username, encodedPassword);
    }

    public Task getTaskById(Long taskId) {
        return todoMapper.getTaskById(taskId);
    }

    public void updateTask(Task task) {
        todoMapper.updateTask(task);
    }

    public void saveEmail(String sender, String receiver, String content, int status, Date sendTime) {
        todoMapper.saveEmail(sender, receiver, content, status, sendTime);
    }

    public boolean getUserByEmail(String recipientEmail) {
        return todoMapper.getUserByEmail(recipientEmail);
    }

    public void batchUpdateTaskSortOrder(List<Task> tasks) {
        todoMapper.batchUpdateTaskSortOrder(tasks);
    }


    public User getUserByUserId(Long userId) {
        return todoMapper.getUserByUserId(userId);
    }



}
