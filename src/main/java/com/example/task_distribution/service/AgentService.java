package com.example.task_distribution.service;

import com.example.task_distribution.dto.AgentCreateDTO;
import com.example.task_distribution.entity.User;
import com.example.task_distribution.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class AgentService {

    @Autowired
    private UserRepository userRepository;

    public User createAgent(AgentCreateDTO agentDto) {

        if (userRepository.findByEmail(agentDto.getEmail()).isPresent()) {
            throw new IllegalStateException("Email already in use.");
        }

        User agent = new User();
        agent.setName(agentDto.getName());
        agent.setEmail(agentDto.getEmail());

        agent.setActive(true);

        return userRepository.save(agent);

    }


}
