package com.realestate.leasetenant.config;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class LoggingAspect {

    // ==================== CONTROLLER LOGGING ====================

    @Pointcut("within(com.realestate.leasetenant.controller..*)")
    public void controllerMethods() {}

    @Pointcut("within(com.realestate.leasetenant.service..*)")
    public void serviceMethods() {}

    @Pointcut("within(com.realestate.leasetenant.config..*) && !within(com.realestate.leasetenant.config.JwtAuthenticationFilter) && !within(com.realestate.leasetenant.config.LoggingAspect)")
    public void configMethods() {}

    // Log all controller method entries and exits with execution time
    @Around("controllerMethods()")
    public Object logController(ProceedingJoinPoint joinPoint) throws Throwable {
        Logger log = LoggerFactory.getLogger(joinPoint.getTarget().getClass());
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        log.info("▶ REQUEST  | {}.{}() | Args: {}", 
                joinPoint.getTarget().getClass().getSimpleName(), methodName, sanitizeArgs(args));

        long startTime = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startTime;
            log.info("◀ RESPONSE | {}.{}() | Duration: {}ms | Result: {}", 
                    joinPoint.getTarget().getClass().getSimpleName(), methodName, duration, summarizeResult(result));
            return result;
        } catch (Throwable ex) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("✖ ERROR    | {}.{}() | Duration: {}ms | Exception: {} - {}", 
                    joinPoint.getTarget().getClass().getSimpleName(), methodName, duration, 
                    ex.getClass().getSimpleName(), ex.getMessage());
            throw ex;
        }
    }

    // Log all service method entries and exits
    @Around("serviceMethods()")
    public Object logService(ProceedingJoinPoint joinPoint) throws Throwable {
        Logger log = LoggerFactory.getLogger(joinPoint.getTarget().getClass());
        String methodName = joinPoint.getSignature().getName();

        log.debug("➤ SERVICE CALL | {}.{}()", 
                joinPoint.getTarget().getClass().getSimpleName(), methodName);

        long startTime = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startTime;
            log.debug("✔ SERVICE DONE | {}.{}() | Duration: {}ms", 
                    joinPoint.getTarget().getClass().getSimpleName(), methodName, duration);
            return result;
        } catch (Throwable ex) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("✖ SERVICE ERROR | {}.{}() | Duration: {}ms | Exception: {} - {}", 
                    joinPoint.getTarget().getClass().getSimpleName(), methodName, duration, 
                    ex.getClass().getSimpleName(), ex.getMessage());
            throw ex;
        }
    }

    // Log JWT filter and security config actions
    @AfterThrowing(pointcut = "configMethods()", throwing = "ex")
    public void logConfigErrors(JoinPoint joinPoint, Throwable ex) {
        Logger log = LoggerFactory.getLogger(joinPoint.getTarget().getClass());
        log.error("✖ CONFIG ERROR | {}.{}() | Exception: {} - {}", 
                joinPoint.getTarget().getClass().getSimpleName(),
                joinPoint.getSignature().getName(),
                ex.getClass().getSimpleName(), ex.getMessage());
    }

    // ==================== HELPER METHODS ====================

    private String sanitizeArgs(Object[] args) {
        if (args == null || args.length == 0) return "[]";
        return Arrays.stream(args)
                .map(arg -> {
                    if (arg == null) return "null";
                    String className = arg.getClass().getSimpleName();
                    // Don't log sensitive objects fully
                    if (className.contains("HttpServletRequest") || className.contains("HttpServletResponse")) {
                        return className;
                    }
                    String str = arg.toString();
                    return str.length() > 100 ? str.substring(0, 100) + "..." : str;
                })
                .toList().toString();
    }

    private String summarizeResult(Object result) {
        if (result == null) return "null";
        String str = result.toString();
        return str.length() > 150 ? str.substring(0, 150) + "..." : str;
    }
}
