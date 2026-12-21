
package com.apiwatch.controller;

import com.apiwatch.dto.MonitoredApiRequest;
import com.apiwatch.dto.MonitoredApiActiveRequest;
import com.apiwatch.entity.MonitoredApi;
import com.apiwatch.entity.Project;
import com.apiwatch.entity.HealthCheck;
import com.apiwatch.entity.User;
import com.apiwatch.exception.GlobalExceptionHandler;
import com.apiwatch.repository.UserRepository;
import com.apiwatch.security.JwtService;
import com.apiwatch.service.MonitoredApiService;
import com.apiwatch.service.ManualProbeService;
import com.apiwatch.service.HealthCheckService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MonitoredApiController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class MonitoredApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MonitoredApiService monitoredApiService;

    @MockitoBean
    private ManualProbeService manualProbeService;

    @MockitoBean
    private HealthCheckService healthCheckService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private JwtService jwtService;

    private static final String EMAIL = "deepika@example.com";

    private TestingAuthenticationToken authentication() {
        return new TestingAuthenticationToken(EMAIL, null);
    }

    // Create a real monitored API entity.
    private MonitoredApi monitoredApi() {

        Project project = new Project();

        ReflectionTestUtils.setField(project, "id", 1L);

        MonitoredApi api = new MonitoredApi();

        ReflectionTestUtils.setField(api, "id", 10L);

        api.setProject(project);
        api.setName("Test API");
        api.setUrl("https://example.com");
        api.setHttpMethod("GET");
        api.setIntervalSeconds(60);
        api.setTimeoutMs(5000);
        api.setSlowThresholdMs(2000);
        api.setIsActive(true);
        api.setCurrentStatus("UP");

        api.setLastCheckedAt(
                LocalDateTime.of(2026, 12, 20, 10, 0)
        );

        api.setNextCheckAt(
                LocalDateTime.of(2026, 12, 20, 10, 1)
        );

        return api;
    }

    // Create a real health check entity.
    private HealthCheck healthCheck() {

        HealthCheck healthCheck = new HealthCheck();

        MonitoredApi api = monitoredApi();

        ReflectionTestUtils.setField(healthCheck, "id", 100L);

        healthCheck.setMonitoredApi(api);
        healthCheck.setStatus("UP");
        healthCheck.setHttpStatusCode(200);
        healthCheck.setResponseTimeMs(150L);
        healthCheck.setErrorType(null);
        healthCheck.setErrorMessage(null);

        healthCheck.setCheckedAt(
                LocalDateTime.of(2026, 12, 20, 10, 0)
        );

        return healthCheck;
    }

    private String validRequestJson() {

        return """
                {
                    "name": "Test API",
                    "url": "https://example.com",
                    "httpMethod": "GET",
                    "intervalSeconds": 60,
                    "timeoutMs": 5000,
                    "slowThresholdMs": 2000
                }
                """;
    }

    @Test
    void addMonitoredApi_ShouldReturnCreatedApi() throws Exception {

        when(monitoredApiService.addMonitoredApi(
                eq(1L),
                any(MonitoredApiRequest.class),
                eq(EMAIL)
        )).thenReturn(monitoredApi());

        mockMvc.perform(post("/api/projects/1/apis")
                        .principal(authentication())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequestJson()))

                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.projectId").value(1))
                .andExpect(jsonPath("$.name").value("Test API"))
                .andExpect(jsonPath("$.url").value("https://example.com"))
                .andExpect(jsonPath("$.httpMethod").value("GET"))
                .andExpect(jsonPath("$.isActive").value(true))
                .andExpect(jsonPath("$.currentStatus").value("UP"));

        verify(monitoredApiService).addMonitoredApi(
                eq(1L),
                any(MonitoredApiRequest.class),
                eq(EMAIL)
        );
    }

    @Test
    void getMonitoredApis_ShouldReturnApiList() throws Exception {

        when(monitoredApiService.getMonitoredApis(1L, EMAIL))
                .thenReturn(List.of(monitoredApi()));

        mockMvc.perform(get("/api/projects/1/apis")
                        .principal(authentication()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].name").value("Test API"));

        verify(monitoredApiService).getMonitoredApis(1L, EMAIL);
    }

    @Test
    void getMonitoredApiById_ShouldReturnApi() throws Exception {

        when(monitoredApiService.getMonitoredApiById(10L, EMAIL))
                .thenReturn(monitoredApi());

        mockMvc.perform(get("/api/apis/10")
                        .principal(authentication()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.name").value("Test API"));

        verify(monitoredApiService).getMonitoredApiById(10L, EMAIL);
    }

    @Test
    void updateMonitoredApi_ShouldReturnUpdatedApi() throws Exception {

        when(monitoredApiService.updateMonitoredApi(
                eq(10L),
                any(MonitoredApiRequest.class),
                eq(EMAIL)
        )).thenReturn(monitoredApi());

        mockMvc.perform(put("/api/apis/10")
                        .principal(authentication())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequestJson()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.name").value("Test API"));

        verify(monitoredApiService).updateMonitoredApi(
                eq(10L),
                any(MonitoredApiRequest.class),
                eq(EMAIL)
        );
    }

    @Test
    void updateMonitoredApiActive_ShouldReturnUpdatedStatus() throws Exception {

        when(monitoredApiService.updateMonitoredApiActive(
                eq(10L),
                any(MonitoredApiActiveRequest.class),
                eq(EMAIL)
        )).thenReturn(monitoredApi());

        mockMvc.perform(patch("/api/apis/10/active")
                        .principal(authentication())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "isActive": false
                                }
                                """))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.name").value("Test API"));

        verify(monitoredApiService).updateMonitoredApiActive(
                eq(10L),
                any(MonitoredApiActiveRequest.class),
                eq(EMAIL)
        );
    }

    @Test
    void probeApi_ShouldReturnHealthCheck() throws Exception {

        User user = mock(User.class);

        when(user.getId()).thenReturn(5L);

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        when(manualProbeService.probeApi(10L, 5L))
                .thenReturn(healthCheck());

        mockMvc.perform(post("/api/apis/10/probe")
                        .principal(authentication()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(100))
                .andExpect(jsonPath("$.monitoredApiId").value(10))
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.httpStatusCode").value(200))
                .andExpect(jsonPath("$.responseTimeMs").value(150));

        verify(userRepository).findByEmail(EMAIL);
        verify(manualProbeService).probeApi(10L, 5L);
    }

    @Test
    void getHealthCheckHistory_ShouldReturnHistory() throws Exception {

        when(monitoredApiService.getMonitoredApiById(10L, EMAIL))
                .thenReturn(monitoredApi());

        when(healthCheckService.getHealthCheckHistory(
                eq(10L),
                any()
        )).thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/api/apis/10/checks")
                        .principal(authentication())
                        .param("page", "0")
                        .param("size", "10"))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());

        verify(monitoredApiService).getMonitoredApiById(10L, EMAIL);

        verify(healthCheckService).getHealthCheckHistory(
                eq(10L),
                any()
        );
    }

    @Test
    void getHealthCheckHistory_WithInvalidPage_ShouldReturnBadRequest()
            throws Exception {

        when(monitoredApiService.getMonitoredApiById(10L, EMAIL))
                .thenReturn(monitoredApi());

        mockMvc.perform(get("/api/apis/10/checks")
                        .principal(authentication())
                        .param("page", "-1")
                        .param("size", "10"))

                .andExpect(status().isBadRequest());

        verify(monitoredApiService).getMonitoredApiById(10L, EMAIL);

        verifyNoInteractions(healthCheckService);
    }

    @Test
    void getHealthCheckHistory_WithInvalidSize_ShouldReturnBadRequest()
            throws Exception {

        when(monitoredApiService.getMonitoredApiById(10L, EMAIL))
                .thenReturn(monitoredApi());

        mockMvc.perform(get("/api/apis/10/checks")
                        .principal(authentication())
                        .param("page", "0")
                        .param("size", "101"))

                .andExpect(status().isBadRequest());

        verifyNoInteractions(healthCheckService);
    }

    @Test
    void getApiUptime_ShouldReturnUptimePercentage() throws Exception {

        LocalDate from = LocalDate.of(2026, 12, 1);
        LocalDate to = LocalDate.of(2026, 12, 20);

        when(monitoredApiService.getMonitoredApiById(10L, EMAIL))
                .thenReturn(monitoredApi());

        when(healthCheckService.calculateUptime(10L, from, to))
                .thenReturn(99.5);

        mockMvc.perform(get("/api/apis/10/uptime")
                        .principal(authentication())
                        .param("from", "2026-12-01")
                        .param("to", "2026-12-20"))

                .andExpect(status().isOk())
                .andExpect(content().string("99.5"));

        verify(healthCheckService).calculateUptime(10L, from, to);
    }

    @Test
    void deleteMonitoredApi_ShouldReturnNoContent() throws Exception {

        doNothing().when(monitoredApiService)
                .deleteMonitoredApi(10L, EMAIL);

        mockMvc.perform(delete("/api/apis/10")
                        .principal(authentication()))

                .andExpect(status().isNoContent());

        verify(monitoredApiService).deleteMonitoredApi(10L, EMAIL);
    }

    @Test
    void addMonitoredApi_WithBlankName_ShouldReturnBadRequest()
            throws Exception {

        String invalidJson = """
                {
                    "name": " ",
                    "url": "https://example.com",
                    "httpMethod": "GET",
                    "intervalSeconds": 60,
                    "timeoutMs": 5000,
                    "slowThresholdMs": 2000
                }
                """;

        mockMvc.perform(post("/api/projects/1/apis")
                        .principal(authentication())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))

                .andExpect(status().isBadRequest());

        verifyNoInteractions(monitoredApiService);
    }

    @Test
    void updateMonitoredApiActive_WithMissingValue_ShouldReturnBadRequest()
            throws Exception {

        mockMvc.perform(patch("/api/apis/10/active")
                        .principal(authentication())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))

                .andExpect(status().isBadRequest());

        verifyNoInteractions(monitoredApiService);
    }
}
