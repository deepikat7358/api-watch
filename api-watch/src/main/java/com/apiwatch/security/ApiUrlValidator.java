

package com.apiwatch.security;

import java.net.IDN;
import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.UnknownHostException;
import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class ApiUrlValidator {

    private static final List<String> BLOCKED_IPV4_RANGES = List.of(
            "0.0.0.0/8",
            "10.0.0.0/8",
            "100.64.0.0/10",
            "127.0.0.0/8",
            "169.254.0.0/16",
            "172.16.0.0/12",
            "192.0.0.0/24",
            "192.0.2.0/24",
            "192.88.99.0/24",
            "192.168.0.0/16",
            "198.18.0.0/15",
            "198.51.100.0/24",
            "203.0.113.0/24",
            "224.0.0.0/4",
            "240.0.0.0/4",
            "255.255.255.255/32"
    );

    public void validate(String rawUrl) {

        try {
            if (rawUrl == null || rawUrl.isBlank()) {
                throw badUrl();
            }

            URI uri = new URI(rawUrl.trim());

            String scheme = uri.getScheme();

            if (scheme == null ||
                    !(scheme.equalsIgnoreCase("http")
                    || scheme.equalsIgnoreCase("https"))) {
                throw badUrl();
            }

            if (uri.getRawUserInfo() != null) {
                throw badUrl();
            }

            String host = uri.getHost();

            if (host == null || host.isBlank()) {
                throw badUrl();
            }

            host = host.toLowerCase(Locale.ROOT);

            if (host.startsWith("[") && host.endsWith("]")) {
                host = host.substring(1, host.length() - 1);
            }

            if (!host.contains(":")) {
                host = IDN.toASCII(host);
            }

            host = host.replaceAll("\\.$", "");

            if (isBlockedHostname(host)) {
                throw badUrl();
            }

            // DNS rebinding risk:
            // The hostname is resolved and validated here.
            // However, it could resolve to a different IP when the HTTP
            // connection is made later. The HTTP probe must address this risk.
            InetAddress[] addresses = InetAddress.getAllByName(host);

            if (addresses.length == 0) {
                throw badUrl();
            }

            for (InetAddress address : addresses) {
                if (isBlockedAddress(address)) {
                    throw badUrl();
                }
            }

        } catch (URISyntaxException | UnknownHostException
                | IllegalArgumentException exception) {

            throw badUrl();
        }
    }

    private boolean isBlockedHostname(String host) {

        return host.equals("localhost")
                || host.endsWith(".localhost")
                || host.endsWith(".local")
                || host.endsWith(".internal")
                || host.equals("metadata.google.internal")
                || host.equals("instance-data.ec2.internal");
    }

    private boolean isBlockedAddress(InetAddress address) {

        if (address.isAnyLocalAddress()
                || address.isLoopbackAddress()
                || address.isLinkLocalAddress()
                || address.isSiteLocalAddress()
                || address.isMulticastAddress()) {
            return true;
        }

        byte[] bytes = address.getAddress();

        if (bytes.length == 4) {
            return isBlockedIPv4(bytes);
        }

        if (bytes.length == 16) {

            // IPv4-mapped IPv6 address
            if (isIPv4MappedIPv6(bytes)) {
                byte[] ipv4 = new byte[4];

                System.arraycopy(bytes, 12, ipv4, 0, 4);

                return isBlockedIPv4(ipv4);
            }

            // Allow only global unicast IPv6 range
            if (!isInRange(bytes, "2000::/3")) {
                return true;
            }

            // Block documentation and special-purpose ranges
            return isInRange(bytes, "2001:db8::/32")
                    || isInRange(bytes, "2001::/23")
                    || isInRange(bytes, "2002::/16");
        }

        return true;
    }

    private boolean isBlockedIPv4(byte[] address) {

        for (String range : BLOCKED_IPV4_RANGES) {
            if (isInRange(address, range)) {
                return true;
            }
        }

        // Additional cloud metadata addresses
        return isInRange(address, "100.100.100.200/32")
                || isInRange(address, "168.63.129.16/32");
    }

    private boolean isIPv4MappedIPv6(byte[] address) {

        for (int i = 0; i < 10; i++) {
            if (address[i] != 0) {
                return false;
            }
        }

        return address[10] == (byte) 0xff
                && address[11] == (byte) 0xff;
    }

    private boolean isInRange(byte[] address, String cidr) {

        try {
            String[] parts = cidr.split("/");

            byte[] network = InetAddress
                    .getByName(parts[0])
                    .getAddress();

            int prefix = Integer.parseInt(parts[1]);

            if (address.length != network.length) {
                return false;
            }

            int fullBytes = prefix / 8;
            int remainingBits = prefix % 8;

            for (int i = 0; i < fullBytes; i++) {
                if (address[i] != network[i]) {
                    return false;
                }
            }

            if (remainingBits > 0) {
                int mask = 0xff << (8 - remainingBits);

                if ((address[fullBytes] & mask)
                        != (network[fullBytes] & mask)) {
                    return false;
                }
            }

            return true;

        } catch (UnknownHostException | NumberFormatException exception) {
            return false;
        }
    }

    private ResponseStatusException badUrl() {

        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "URL is invalid or points to a restricted network address"
        );
    }
}

