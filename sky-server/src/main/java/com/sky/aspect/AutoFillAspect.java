package com.sky.aspect;

import com.sky.annotation.AutoFill;
import com.sky.context.BaseContext;

import com.sky.enumeration.OperationType;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

@Slf4j
@Component
@Aspect
public class AutoFillAspect {
    /**
     * 逻辑：
     * 1. 获取方法参数：即实体对象
     * 2. 获取当前时间
     * 3. 将当前时间设置到实体对象的创建时间和更新时间上
     * 4. 将当前用户id设置到实体对象的创建人id和修改人id上
     * @param joinPoint
     */
    @Before("execution(* com.sky.mapper.*.*(..)) && @annotation(com.sky.annotation.AutoFill)")
    public void autoFill(JoinPoint joinPoint) {
        log.info("开始进行数据填充");
        //获得方法method类型
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        AutoFill autoFill = signature.getMethod().getAnnotation(AutoFill.class);
         OperationType operationType = autoFill.value();



        //获取方法参数：即实体对象
        Object[] args = joinPoint.getArgs();
        if (args == null || args.length == 0) {
            return;
        }
        Object entity = args[0];
        //准备赋值的数据
        LocalDateTime now = LocalDateTime.now();
        Long currentId = BaseContext.getCurrentId();

        //根据对应的操作类型，为对应的属性赋值
        if (operationType == OperationType.INSERT){
            //获得set方法

            try {
                Method setCreateTime = entity.getClass().getDeclaredMethod("setCreateTime", LocalDateTime.class);
                setCreateTime.invoke(entity, now);
                Method setUpdateTime = entity.getClass().getDeclaredMethod("setUpdateTime", LocalDateTime.class);
                setUpdateTime.invoke(entity, now);
                Method setCreateUser = entity.getClass().getDeclaredMethod("setCreateUser", Long.class);
                setCreateUser.invoke(entity, currentId);
                Method setUpdateUser = entity.getClass().getDeclaredMethod("setUpdateUser", Long.class);
                setUpdateUser.invoke(entity, currentId);
            }
            catch (Exception e) {
                e.printStackTrace();
            }


        }
         else if
          (operationType == OperationType.UPDATE){
            //获得set方法

            try {
                Method setUpdateTime = entity.getClass().getDeclaredMethod("setUpdateTime", LocalDateTime.class);
                setUpdateTime.invoke(entity, now);
                Method setUpdateUser = entity.getClass().getDeclaredMethod("setUpdateUser", Long.class);
                setUpdateUser.invoke(entity, currentId);
            }
            catch (Exception e) {
                e.printStackTrace();
            }


        }




    }


}
