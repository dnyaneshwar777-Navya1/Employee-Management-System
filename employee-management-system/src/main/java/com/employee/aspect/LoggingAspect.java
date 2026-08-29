package com.employee.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;

@Aspect
@Component
public class LoggingAspect {

    @Before("execution(* com.employee.service.*.*(..))")
    public void logBeforeMethod(JoinPoint joinPoint) {

        System.out.println("\n========== AOP LOG ==========");

        System.out.println("Class Name  : "
                + joinPoint.getTarget().getClass().getSimpleName());

        System.out.println("Method Name : "
                + joinPoint.getSignature().getName());

        Object[] args = joinPoint.getArgs();

        if (args.length > 0) {
            System.out.println("Arguments   :");

            for (Object arg : args) {
                System.out.println("   -> " + arg);
            }
        } else {
            System.out.println("Arguments   : None");
        }

        System.out.println("=============================\n");
    }
    
    @AfterReturning(
            pointcut = "execution(* com.employee.service.*.*(..))",
            returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {

        System.out.println("========== METHOD COMPLETED ==========");

        System.out.println("Method : "
                + joinPoint.getSignature().getName());

        System.out.println("Returned : " + result);

        System.out.println("======================================");
    }
    
    @AfterThrowing(
            pointcut = "execution(* com.employee.service.*.*(..))",
            throwing = "exception")
    public void logAfterThrowing(
            JoinPoint joinPoint,
            Exception exception) {

        System.out.println("========== EXCEPTION ==========");

        System.out.println("Method : "
                + joinPoint.getSignature().getName());

        System.out.println("Error : "
                + exception.getMessage());

        System.out.println("===============================");
    }
    
    @Around("execution(* com.employee.service.*.*(..))")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {

        long start = System.currentTimeMillis();

        Object result = joinPoint.proceed();

        long end = System.currentTimeMillis();

        System.out.println("========== EXECUTION TIME ==========");
        System.out.println("Method : " + joinPoint.getSignature().getName());
        System.out.println("Execution Time : " + (end - start) + " ms");
        System.out.println("====================================");

        return result;
    }
}