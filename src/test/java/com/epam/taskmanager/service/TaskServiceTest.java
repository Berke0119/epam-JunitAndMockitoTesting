package com.epam.taskmanager.service;

import com.epam.taskmanager.entity.Task;
import com.epam.taskmanager.exception.TaskNotFoundException;
import com.epam.taskmanager.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    public void testGetAllTasks(){
        //arrange
        List<Task> taskList = Arrays.asList(
                new Task(1L, "Task 1", "To Do"),
                new Task(2L, "Task 2", "Done")
        );
        when(taskRepository.findAll()).thenReturn(taskList);

        //act
        List<Task> retrievedTasks = taskService.getAllTasks();

        //assert
        assertNotNull(retrievedTasks);
        assertEquals(taskList.size(), retrievedTasks.size());
        verify(taskRepository, times(1)).findAll();

    }

    @Test
    public void testGetTaskById() {
        //arrange
        Task task = new Task(1L, "Task 1", "To Do");
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        //act
        Task retrievedTask = taskService.getTaskById(1L);

        //assert
        assertNotNull(retrievedTask);
        assertEquals(task.getId(), retrievedTask.getId());
        verify(taskRepository, times(1)).findById(1L);
    }


    @Test
    void testGetTaskById_taskNotFound(){
        //arrange
        when(taskRepository.findById(1L)).thenReturn(Optional.empty());

        //act & assert
        assertThrows(TaskNotFoundException.class, () -> taskService.getTaskById(1L));
        verify(taskRepository, times(1)).findById(1L);
    }

    @Test
    void testCreateTask(){
        //arrange
        Task task = new Task(1L, "Task 1", "To Do");
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        //act
        Task createdTask = taskService.createTask(task);

        //assert
        assertNotNull(createdTask);
        assertEquals(task.getId(), createdTask.getId());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    public void testUpdateTaskStatus(){
        //arrange
        Task task = new Task(1L, "Existing task", "To Do");

        when(taskRepository.findById(task.getId())).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenReturn(task);


        //act
        Task updatedTask = taskService.updateTaskStatus(1L, "In Progress");

        //assert
        assertNotNull(updatedTask);
        assertEquals("In Progress", updatedTask.getStatus());
        verify(taskRepository, times(1)).findById(task.getId());
        verify(taskRepository, times(1)).save(task);
    }

    @Test
    void testUpdateTask(){
        //arrange
        Task existingTask = new Task(1L, "Existing task", "To Do");
        Task updateTaskData = new Task("Updated Task", "Done");

        when(taskRepository.findById(existingTask.getId())).thenReturn(Optional.of(existingTask));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        //act
        Task updatedTask = taskService.updateTask(1L, updateTaskData);

        //assert
        assertNotNull(updatedTask);
        assertEquals("Done", updatedTask.getStatus());
        assertEquals("Updated Task", updatedTask.getTitle());
        verify(taskRepository, times(1)).findById(existingTask.getId());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    public void testDeleteTask(){
        //arrange
        Task existingTask = new Task(1L, "Task 1", "To Do");
        when(taskRepository.findById(existingTask.getId())).thenReturn(Optional.of(existingTask));

        //act
        taskService.deleteTask(existingTask.getId());

        //assert
        verify(taskRepository, times(1)).delete(existingTask);
        verify(taskRepository, times(1)).findById(existingTask.getId());
    }


    @Test
    public void testDeleteTask_taskNotFound(){
        //arrange
        when(taskRepository.findById(1L)).thenReturn(Optional.empty());

        //act & assert
        assertThrows(TaskNotFoundException.class, () -> taskService.deleteTask(1L));
        verify(taskRepository, times(1)).findById(1L);
    }



}
