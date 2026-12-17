
package com.apiwatch.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ApiUrlValidatorTest {

    private ApiUrlValidator validator;

    @BeforeEach
    void setUp() {
        validator = new ApiUrlValidator();
    }

    @Test
    void shouldAllowPublicHttpsAddress() {
        assertDoesNotThrow(() ->
                validator.validate("https://8.8.8.8"));
    }

    @Test
    void shouldAllowPublicHttpAddress() {
        assertDoesNotThrow(() ->
                validator.validate("http://8.8.8.8"));
    }

    @Test
    void shouldBlockLocalhost() {
        assertThrows(ResponseStatusException.class, () ->
                validator.validate("http://localhost:8080"));
    }

    @Test
    void shouldBlockLoopbackIpv4() {
        assertThrows(ResponseStatusException.class, () ->
                validator.validate("http://127.0.0.1"));
    }

    @Test
    void shouldBlockPrivateIpv4() {
        assertThrows(ResponseStatusException.class, () ->
                validator.validate("http://192.168.1.1"));
    }

    @Test
    void shouldBlockCloudMetadataAddress() {
        assertThrows(ResponseStatusException.class, () ->
                validator.validate("http://169.254.169.254"));
    }

    @Test
    void shouldBlockUnsupportedProtocol() {
        assertThrows(ResponseStatusException.class, () ->
                validator.validate("ftp://8.8.8.8"));
    }

    @Test
    void shouldBlockIpv6Loopback() {
        assertThrows(ResponseStatusException.class, () ->
                validator.validate("http://[::1]"));
    }

    @Test
    void shouldBlockIpv6PrivateAddress() {
        assertThrows(ResponseStatusException.class, () ->
                validator.validate("http://[fd00::1]"));
    }

    @Test
    void shouldBlockIpv4MappedIpv6Loopback() {
        assertThrows(ResponseStatusException.class, () ->
                validator.validate("http://[::ffff:127.0.0.1]"));
    }

    @Test
    void shouldBlockInvalidUrl() {
        assertThrows(ResponseStatusException.class, () ->
                validator.validate("not-a-valid-url"));
    }

    @Test
    void shouldBlockNullUrl() {
        assertThrows(ResponseStatusException.class, () ->
                validator.validate(null));
    }

    @Test
    void shouldBlockPrivateIpv4Range10() {
        assertThrows(ResponseStatusException.class, () ->
                validator.validate("http://10.0.0.1"));
    }

    @Test
    void shouldBlockPrivateIpv4Range172() {
        assertThrows(ResponseStatusException.class, () ->
                validator.validate("http://172.16.0.1"));
    }

    @Test
    void shouldBlockReservedIpv4Address() {
        assertThrows(ResponseStatusException.class, () ->
                validator.validate("http://192.0.2.1"));
    }

    @Test
    void shouldBlockMulticastIpv4Address() {
        assertThrows(ResponseStatusException.class, () ->
                validator.validate("http://224.0.0.1"));
    }

    @Test
    void shouldBlockInternalHostname() {
        assertThrows(ResponseStatusException.class, () ->
                validator.validate("http://service.internal"));
    }

    @Test
    void shouldBlockIpv6DocumentationAddress() {
        assertThrows(ResponseStatusException.class, () ->
                validator.validate("http://[2001:db8::1]"));
    }

    @Test
    void shouldBlockUrlWithUserInfo() {
        assertThrows(ResponseStatusException.class, () ->
                validator.validate("http://user:password@8.8.8.8"));
    }
}

