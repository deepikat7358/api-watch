



package com.apiwatch.service;

import com.apiwatch.dto.MonitoredApiRequest;
import com.apiwatch.dto.MonitoredApiActiveRequest;
import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.entity.Project;
import com.apiwatch.entity.User;
import com.apiwatch.repository.MonitoredApiRepository;
import com.apiwatch.repository.ProjectRepository;
import com.apiwatch.repository.UserRepository;
import com.apiwatch.security.ApiUrlValidator;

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
    private final ApiUrlValidator apiUrlValidator;

    public MonitoredApiService(
            MonitoredApiRepository monitoredApiRepository,
            ProjectRepository projectRepository,
            UserRepository userRepository,
            ApiUrlValidator apiUrlValidator) {

        this.monitoredApiRepository = monitoredApiRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.apiUrlValidator = apiUrlValidator;
    }

    // Add a monitored API to a project
    @Transactional
    public MonitoredApi addMonitoredApi(
            Long projectId,
            MonitoredApiRequest request,
            String email) {

        apiUrlValidator.validate(request.getUrl());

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

    // Update an existing monitored API with ownership check
    @Transactional
    public MonitoredApi updateMonitoredApi(
            Long apiId,
            MonitoredApiRequest request,
            String email) {

        apiUrlValidator.validate(request.getUrl());

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        MonitoredApi api = monitoredApiRepository
                .findByIdAndProject_User_Id(apiId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Monitored API not found"));

        api.setName(request.getName());
        api.setUrl(request.getUrl());
        api.setHttpMethod(request.getHttpMethod());
        api.setIntervalSeconds(request.getIntervalSeconds());
        api.setTimeoutMs(request.getTimeoutMs());
        api.setSlowThresholdMs(request.getSlowThresholdMs());

        return monitoredApiRepository.save(api);
    }

    // Pause or resume a monitored API with ownership check
    @Transactional
    public MonitoredApi updateMonitoredApiActive(
            Long apiId,
            MonitoredApiActiveRequest request,
            String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        MonitoredApi api = monitoredApiRepository
                .findByIdAndProject_User_Id(apiId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Monitored API not found"));

        api.setIsActive(request.getIsActive());

        return monitoredApiRepository.save(api);
    }

    // Delete a monitored API with ownership check
    @Transactional
    public void deleteMonitoredApi(Long apiId, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        MonitoredApi api = monitoredApiRepository
                .findByIdAndProject_User_Id(apiId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Monitored API not found"));

        monitoredApiRepository.delete(api);
    }
}
