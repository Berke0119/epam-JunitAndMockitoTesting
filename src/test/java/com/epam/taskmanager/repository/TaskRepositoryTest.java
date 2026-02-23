package com.epam.taskmanager.repository;

import com.epam.taskmanager.entity.Task;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class TaskRepositoryTest {

    @Autowired
    TaskRepository taskRepository;

    @Test
    public void testSaveTask(){

        //arrange
        Task task = new Task();
        task.setTitle("Test task");
        task.setStatus("To do");

        //act
        Task savedTask = taskRepository.save(task);

        //assert
        assertNotNull(savedTask);
        assertEquals("Test task", savedTask.getTitle());
    }

    @Test
    public void testDeleteTask(){
        //arange
        Task task = new Task();
        task.setTitle("Tast to delete");
        task.setStatus("Done");
        taskRepository.save(task);

        //act
        taskRepository.delete(task);
        Optional<Task> deletedTask = taskRepository.findById(task.getId());

        //assert
        assertFalse(deletedTask.isPresent());
    }

    @Test
    public void testFindAllTasks(){
        //arrange
        Task task = new Task("Task 1", "To Do");
        taskRepository.save(task);

        Task task2 = new Task("Task 2", "Done");
        taskRepository.save(task2);

        //act
        List<Task> listOfTasks = taskRepository.findAll();

        //assert
        assertEquals(2, listOfTasks.size());
    }

    @Test
    public void testFindTaskById(){

        //arrange
        Task task = new Task("Task 1", "To Do");
        taskRepository.save(task);

        //act
        Optional<Task> optionalTask = taskRepository.findById(task.getId());

        //assert
        assertEquals(task.getId(), optionalTask.get().getId());
    }

    @Test
    public void testUpdateTask(){

        //arrange
        Task task = new Task("Task 1", "To Do");
        taskRepository.save(task);

        //act
        task.setStatus("Done");
        taskRepository.save(task);
        Optional<Task> optionalTask = taskRepository.findById(task.getId());

        //assert
        assertFalse(optionalTask.isEmpty());
        assertEquals("Done", optionalTask.get().getStatus());
    }
}
