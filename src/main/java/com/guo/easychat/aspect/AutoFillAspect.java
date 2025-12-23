package com.guo.easychat.aspect;

import com.guo.easychat.annotation.AutoFill;
import com.guo.easychat.constant.AutoFillConstant;
import com.guo.easychat.util.UserContext;
import com.guo.easychat.util.OperationType;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

@Aspect
@Component
@Slf4j
public class AutoFillAspect {
    /*
     * 切入点
     */
    @Pointcut("execution(* com.guo.easychat.mapper.*.*(..)) && @annotation(com.guo.easychat.annotation.AutoFill)")
    public void autoFillPointcut(){}

    /**
     * 前置通知，在方法执行前自动填充字段
     */
    @Before("autoFillPointcut()")
    public void autoFill(JoinPoint jp){
        log.info("开始自动填充字段...");
        //1、获取当前被拦截的方法的数据库操作类型
        MethodSignature signature = (MethodSignature) jp.getSignature();
        AutoFill af = signature.getMethod().getAnnotation(AutoFill.class);
        log.info("拦截到方法：{}", signature.getMethod().getName());
        OperationType operationType = af.value();


        //2、获取当前被拦截的方法的参数--实体对象
        Object[] args = jp.getArgs();
        if(args == null || args.length == 0){
            return;
        }
        Object entity = args[0];//获取第一个参数，约定是实体对象

        LocalDateTime now = LocalDateTime.now();
        Long currentId = UserContext.getUserId();

        //3、根据数据库操作类型，通过反射为当前参数实体对象的字段赋值
        if(operationType == OperationType.INSERT){
            //为插入操作赋值
            try {
                Method setCreateTime = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_CREATE_TIME, LocalDateTime.class);
                Method setUpdateTime = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class);

                setCreateTime.invoke(entity,now);
                setUpdateTime.invoke(entity,now);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }else if(operationType == OperationType.UPDATE){
            //为更新操作赋值
            try {

                Method setUpdateTime = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class);

                setUpdateTime.invoke(entity,now);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }
}
