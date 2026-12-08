package com.learnsphere.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

/**
 * Assigns a per-request correlation ID to SLF4J MDC and records request latency.
 */
public class RequestLoggingFilter implements Filter {

    private static final Logger LOG = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        long startNs = System.nanoTime();
        String requestId = UUID.randomUUID().toString().substring(0, 8);
        MDC.put("requestId", requestId);

        try {
            chain.doFilter(request, response);
        } finally {
            if (request instanceof HttpServletRequest req && response instanceof HttpServletResponse resp) {
                String uri = req.getRequestURI();
                if (!uri.contains("/assets/")) {
                    long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;
                    LOG.info("{} {} -> {} ({} ms)", req.getMethod(), uri, resp.getStatus(), elapsedMs);
                }
            }
            MDC.remove("requestId");
        }
    }
}
