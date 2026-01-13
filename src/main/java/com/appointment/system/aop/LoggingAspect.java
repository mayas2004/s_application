package com.appointment.system.aop;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.Arrays;

@Aspect
@Component
public class LoggingAspect {
    
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    
    @Pointcut("within(@org.springframework.web.bind.annotation.RestController *)")
    public void controllerPointcut() {}
    
    @Before("controllerPointcut()")
    public void logBefore(JoinPoint joinPoint) {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        
        logger.info("======= بدء الطلب =======");
        logger.info("الوقت: {}", LocalDateTime.now());
        logger.info("الـ IP: {}", request.getRemoteAddr());
        logger.info("الطريقة: {}", request.getMethod());
        logger.info("الرابط: {}", request.getRequestURI());
        logger.info("المتحكم: {}", joinPoint.getSignature().getDeclaringTypeName());
        logger.info("الدالة: {}", joinPoint.getSignature().getName());
        logger.info("المعاملات: {}", Arrays.toString(joinPoint.getArgs()));
    }
    
    @AfterReturning(pointcut = "controllerPointcut()", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        logger.info("الدالة {} نفذت بنجاح", joinPoint.getSignature().getName());
        logger.info("النتيجة: {}", result);
        logger.info("======= نهاية الطلب =======\n");
    }
    
    @AfterThrowing(pointcut = "controllerPointcut()", throwing = "error")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable error) {
        logger.error("حدث خطأ في الدالة: {}", joinPoint.getSignature().getName());
        logger.error("نوع الخطأ: {}", error.getClass().getName());
        logger.error("رسالة الخطأ: {}", error.getMessage());
        logger.error("سبب الخطأ: {}", error.getCause());
        logger.error("======= نهاية طلب مع خطأ =======\n");
    }
}