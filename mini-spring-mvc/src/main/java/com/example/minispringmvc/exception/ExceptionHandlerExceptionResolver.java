package com.example.minispringmvc.exception;

import com.example.minispringmvc.annotation.ExceptionHandler;
import com.example.minispringmvc.handler.HandlerMethod;
import com.example.minispringmvc.response.ReturnValueHandlerComposite;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * 简化版异常处理器解析器。
 *
 * <p>真实 Spring MVC 的异常处理机制非常完整，支持全局 ControllerAdvice、异常继承排序、
 * 参数绑定、响应状态注解等。教学版先只做最容易理解的一条线：
 * 在当前 Controller 中查找 {@code @ExceptionHandler} 方法。</p>
 */
public class ExceptionHandlerExceptionResolver {
    private final ReturnValueHandlerComposite returnValueHandlers;

    /**
     * 创建异常解析器。
     *
     * @param returnValueHandlers 返回值处理器组合对象
     */
    public ExceptionHandlerExceptionResolver(ReturnValueHandlerComposite returnValueHandlers) {
        this.returnValueHandlers = returnValueHandlers;
    }

    /**
     * 尝试处理 Controller 抛出的异常。
     *
     * @param exception 原始异常
     * @param handlerMethod 当前 Controller 方法
     * @param request HTTP 请求
     * @param response HTTP 响应
     * @return 找到异常处理方法并成功处理返回 true
     */
    public boolean resolveException(Exception exception,
                                    HandlerMethod handlerMethod,
                                    HttpServletRequest request,
                                    HttpServletResponse response) {
        Method exceptionHandlerMethod = findExceptionHandlerMethod(handlerMethod.getBeanType(), exception);
        if (exceptionHandlerMethod == null) {
            return false;
        }

        try {
            exceptionHandlerMethod.setAccessible(true);
            Object returnValue = invokeExceptionHandler(handlerMethod.getBean(), exceptionHandlerMethod, exception);
            response.setStatus(HttpServletResponse.SC_OK);
            HandlerMethod exceptionHandler = new HandlerMethod(handlerMethod.getBean(),
                    handlerMethod.getBeanType(), exceptionHandlerMethod);
            returnValueHandlers.handleReturnValue(returnValue, exceptionHandler, request, response);
            return true;
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to invoke @ExceptionHandler method: "
                    + exceptionHandlerMethod, ex);
        }
    }

    /**
     * 查找匹配当前异常的处理方法。
     *
     * @param controllerType Controller 类型
     * @param exception 当前异常
     * @return 匹配的方法，找不到返回 null
     */
    private Method findExceptionHandlerMethod(Class<?> controllerType, Exception exception) {
        for (Method method : controllerType.getDeclaredMethods()) {
            ExceptionHandler exceptionHandler = method.getAnnotation(ExceptionHandler.class);
            if (exceptionHandler == null) {
                continue;
            }
            if (supportsException(method, exceptionHandler, exception)) {
                return method;
            }
        }
        return null;
    }

    /**
     * 判断异常处理方法是否支持当前异常。
     *
     * @param method 异常处理方法
     * @param exceptionHandler 注解
     * @param exception 当前异常
     * @return 支持返回 true
     */
    private boolean supportsException(Method method, ExceptionHandler exceptionHandler, Exception exception) {
        for (Class<? extends Throwable> exceptionType : exceptionHandler.value()) {
            if (exceptionType.isAssignableFrom(exception.getClass())) {
                return true;
            }
        }
        if (exceptionHandler.value().length > 0) {
            return false;
        }
        return method.getParameterCount() == 1 && method.getParameterTypes()[0].isAssignableFrom(exception.getClass());
    }

    /**
     * 调用异常处理方法。
     *
     * @param bean Controller Bean
     * @param method 异常处理方法
     * @param exception 当前异常
     * @return 方法返回值
     * @throws InvocationTargetException 反射调用异常
     * @throws IllegalAccessException 方法不可访问
     */
    private Object invokeExceptionHandler(Object bean, Method method, Exception exception)
            throws InvocationTargetException, IllegalAccessException {
        if (method.getParameterCount() == 0) {
            return method.invoke(bean);
        }
        if (method.getParameterCount() == 1 && method.getParameterTypes()[0].isAssignableFrom(exception.getClass())) {
            return method.invoke(bean, exception);
        }
        throw new IllegalStateException("@ExceptionHandler method must have no parameter or one exception parameter: "
                + method);
    }
}
