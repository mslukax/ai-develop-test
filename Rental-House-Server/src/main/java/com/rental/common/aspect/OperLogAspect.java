package com.rental.common.aspect;

import com.rental.common.annotation.OperLog;
import com.rental.common.security.SecurityContext;
import com.rental.module.system.entity.OperationLog;
import com.rental.module.system.mapper.OperationLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import java.time.LocalDateTime;

@Aspect
@Component
public class OperLogAspect {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(OperLogAspect.class);


    private final OperationLogMapper operationLogMapper;
    public OperLogAspect(OperationLogMapper operationLogMapper) { this.operationLogMapper = operationLogMapper; }

    @Around("@annotation(operLog)")
    public Object around(ProceedingJoinPoint point, OperLog operLog) throws Throwable {
        long start = System.currentTimeMillis();
        String status = "成功";
        String error = null;
        Object result;
        try {
            result = point.proceed();
        } catch (Throwable e) {
            status = "失败";
            error = e.getMessage();
            throw e;
        } finally {
            try { saveLog(point, operLog, start, status, error); }
            catch (Exception e) { log.warn("操作日志记录失败: {}", e.getMessage()); }
        }
        return result;
    }

    private void saveLog(ProceedingJoinPoint point, OperLog operLog, long start, String status, String error) {
        OperationLog log = new OperationLog();
        log.setTitle(operLog.value());
        log.setMethod(point.getSignature().getDeclaringTypeName() + "." + point.getSignature().getName());
        log.setStatus(status);
        log.setCostTime(System.currentTimeMillis() - start);
        log.setOperTime(LocalDateTime.now());
        if (error != null) log.setErrorMsg(error.length() > 500 ? error.substring(0, 500) : error);
        try { log.setOperUser(SecurityContext.currentUsername()); }
        catch (Exception ignored) { log.setOperUser("匿名"); }
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest req = attrs.getRequest();
            log.setOperUrl(req.getRequestURI());
            log.setOperIp(req.getRemoteAddr());
        }
        operationLogMapper.insert(log);
    }
}
