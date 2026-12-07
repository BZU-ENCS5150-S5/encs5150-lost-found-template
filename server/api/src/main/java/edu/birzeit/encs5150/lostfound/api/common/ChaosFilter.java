package edu.birzeit.encs5150.lostfound.api.common;

import java.io.IOException;
import java.util.concurrent.ThreadLocalRandom;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Testing aid for the TA. Set API_DELAY_MS and API_FAIL_RATE in server/.env to make
 * every team's app face the same slow or failing server during a demo.
 */
@Component
public class ChaosFilter extends OncePerRequestFilter {

    private final long delayMs;
    private final double failRate;

    public ChaosFilter(@Value("${lostfound.chaos.delay-ms}") long delayMs,
                       @Value("${lostfound.chaos.fail-rate}") double failRate) {
        this.delayMs = delayMs;
        this.failRate = failRate;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (delayMs > 0) {
            try {
                Thread.sleep(delayMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        if (failRate > 0 && ThreadLocalRandom.current().nextDouble() < failRate) {
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Simulated server failure (API_FAIL_RATE)\"}");
            return;
        }
        chain.doFilter(request, response);
    }
}
