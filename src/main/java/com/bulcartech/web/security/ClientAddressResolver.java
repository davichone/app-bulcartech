package com.bulcartech.web.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.web.util.matcher.IpAddressMatcher;
import org.springframework.stereotype.Component;
import java.net.InetAddress;
import java.util.Arrays;
import java.util.List;

/** Trust forwarded addresses only when every traversed proxy is explicitly configured. */
@Component
public class ClientAddressResolver {
    private final List<IpAddressMatcher> trusted;
    public ClientAddressResolver(@Value("${security.login.trusted-proxies:}") String proxies) {
        trusted = Arrays.stream(proxies.split(",")).map(String::trim).filter(s -> !s.isEmpty()).map(IpAddressMatcher::new).toList();
    }
    public String resolve(HttpServletRequest request) {
        String current = request.getRemoteAddr();
        String header = request.getHeader("X-Forwarded-For");
        if (!isTrusted(current) || header == null || header.isBlank()) return current;
        String[] hops = header.split(",", -1);
        if (hops.length > 16) return current;
        for (int i = hops.length - 1; i >= 0 && isTrusted(current); i--) {
            try { current = InetAddress.ofLiteral(hops[i].trim()).getHostAddress(); }
            catch (IllegalArgumentException exception) { return request.getRemoteAddr(); }
        }
        return current;
    }
    private boolean isTrusted(String address) {
        return address != null && trusted.stream().anyMatch(proxy -> proxy.matches(address));
    }
}
