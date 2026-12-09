package com.ledgerflow.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.time.Instant;
import java.util.UUID;

/**
 * Structured logging utility for consistent log formatting
 */
public class StructuredLogger {

    private final Logger logger;
    private final String className;

    public StructuredLogger(Class<?> clazz) {
        this.logger = LoggerFactory.getLogger(clazz);
        this.className = clazz.getSimpleName();
    }

    public static StructuredLogger getLogger(Class<?> clazz) {
        return new StructuredLogger(clazz);
    }

    public void info(String message) {
        logger.info(formatMessage("INFO", message, null, null));
    }

    public void info(String message, String details) {
        logger.info(formatMessage("INFO", message, details, null));
    }

    public void warn(String message) {
        logger.warn(formatMessage("WARN", message, null, null));
    }

    public void warn(String message, String details) {
        logger.warn(formatMessage("WARN", message, details, null));
    }

    public void error(String message, Exception ex) {
        logger.error(formatMessage("ERROR", message, ex.getMessage(), ex.getClass().getSimpleName()), ex);
    }

    public void error(String message, String details, Exception ex) {
        logger.error(formatMessage("ERROR", message, details, ex.getClass().getSimpleName()), ex);
    }

    public void debug(String message) {
        logger.debug(formatMessage("DEBUG", message, null, null));
    }

    public void debug(String message, String details) {
        logger.debug(formatMessage("DEBUG", message, details, null));
    }

    private String formatMessage(String level, String message, String details, String exceptionType) {
        StringBuilder sb = new StringBuilder();
        sb.append("[").append(level).append("] ");
        sb.append("class=").append(className).append(" ");
        sb.append("timestamp=").append(Instant.now()).append(" ");
        sb.append("traceId=").append(MDC.get("traceId") != null ? MDC.get("traceId") : UUID.randomUUID()).append(" ");
        sb.append("message=").append(message);
        
        if (details != null) {
            sb.append(" details=").append(details);
        }
        
        if (exceptionType != null) {
            sb.append(" exceptionType=").append(exceptionType);
        }
        
        return sb.toString();
    }

    public void setTraceId(String traceId) {
        MDC.put("traceId", traceId);
    }

    public void clearTraceId() {
        MDC.remove("traceId");
    }

}
