
package com.apiwatch.service;

import com.apiwatch.dto.MonitoredApiRequest;
import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.entity.Project;
import com.apiwatch.entity.User;
import com.apiwatch.repository.MonitoredApiRepository;
import com.apiwatch.repository.ProjectRepository;
import com.apiwatch.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class MonitoredApiService {

    private final MonitoredApiRepository monitoredApiRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public MonitoredApiService(
            MonitoredApiRepository monitoredApiRepository,
            ProjectRepository projectRepository,
            UserRepository userRepository) {

        this.monitoredApiRepository = monitoredApiRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    // Add a monitored API to a project
    @Transactional
    public MonitoredApi addMonitoredApi(
            Long projectId,
            MonitoredApiRequest request,
            String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        Project project = projectRepository
                .findByIdAndUserId(projectId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found"));

        MonitoredApi monitoredApi = new MonitoredApi();

        monitoredApi.setName(request.getName());
        monitoredApi.setUrl(request.getUrl());
        monitoredApi.setHttpMethod(request.getHttpMethod());
        monitoredApi.setIntervalSeconds(request.getIntervalSeconds());
        monitoredApi.setTimeoutMs(request.getTimeoutMs());
        monitoredApi.setSlowThresholdMs(request.getSlowThresholdMs());
        monitoredApi.setProject(project);

        return monitoredApiRepository.save(monitoredApi);
    }

    // Get all monitored APIs belonging to a project
    @Transactional(readOnly = true)
    public List<MonitoredApi> getMonitoredApis(
            Long projectId,
            String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        projectRepository.findByIdAndUserId(projectId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found"));

        return monitoredApiRepository.findByProject_Id(projectId);
    }

    // Get a specific monitored API with ownership check
    @Transactional(readOnly = true)
    public MonitoredApi getMonitoredApiById(
            Long apiId,
            String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        return monitoredApiRepository
                .findByIdAndProject_User_Id(apiId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Monitored API not found"));
    }
}

