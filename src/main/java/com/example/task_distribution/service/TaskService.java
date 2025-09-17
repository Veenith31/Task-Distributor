package com.example.task_distribution.service;

import com.example.task_distribution.entity.Task;
import com.example.task_distribution.entity.User;
import com.example.task_distribution.repository.TaskRepository;
import com.example.task_distribution.repository.UserRepository;
import com.opencsv.CSVReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@Service
public class TaskService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskRepository taskRepository;

    public void distributeTasksFromCSV(MultipartFile file) {
        List<User> presentAgents = userRepository.findByRoleAndIsActive(UserRole.ROLE_AGENT, true);
        if (presentAgents.isEmpty()) {
            throw new IllegalStateException("No Agents found");
        }

        List<String> taskDescriptions = new ArrayList<>();

        if (CSVReader reader = new CSVReader(new InputStreamReader(file.getInputStream()))){
            List<String> taskDescriptions = new ArrayList<>();
            String[] line;
            reader.readerNext();

            while ((line = reader.readNext()) != null) {
                taskDescriptions.add(line[0]);
            }

        }
            else{
            System.out.println("Unable to parse");
        }

        int totalTasks = taskDescriptions.size();
        int totalAgents = presentAgents.size();

        int taskPerUser = totalTasks / totalAgents;
        int remainder = totalTasks % totalAgents;

        List<Task> newTasks = new ArrayList<>();
        int taskIndex = 0;

        for (int i = 0; i < totalAgents; i++) {
            int tasksForThisAgent = totalTasks + (i < remainder ? 1 : 0); // give extra to first few agents

            for (int j = 0; j < tasksForThisAgent; j++) {
                Task task = new Task();
                task.setDescription(taskDescriptions.get(taskIndex++));
                task.setStatus(TaskStatus.PENDING);
                task.setAssignedAgent(presentAgents.get(i));
                newTasks.add(task);
            }
        }

        // Step 3: Save all at once
        taskRepository.saveAll(newTasks);
    }

}
