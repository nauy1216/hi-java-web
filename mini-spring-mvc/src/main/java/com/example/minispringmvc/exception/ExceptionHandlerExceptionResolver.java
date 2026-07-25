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
    // 异常处理方法也可能返回 String、JSON 或 ModelAndView，所以复用普通返回值处理器。
    private final ReturnValueHandlerComposite returnValueHandlers;

    /**
     * 创建异常解析器。
     *
     * @param returnValueHandlers 返回值处理器组合对象
     */
    public ExceptionHandlerExceptionResolver(ReturnValueHandlerComposite returnValueHandlers) {
        // 保存返回值处理器组合，后续处理 @ExceptionHandler 方法返回值时使用。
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
        // 先在当前 Controller 类中查找能处理这个异常的方法。
        Method exceptionHandlerMethod = findExceptionHandlerMethod(handlerMethod.getBeanType(), exception);
        // 找不到 @ExceptionHandler 方法时，告诉 DispatcherServlet 继续走默认异常响应。
        if (exceptionHandlerMethod == null) {
            // 返回 false 表示当前解析器没有处理这个异常。
            return false;
        }

        // 找到异常处理方法后，使用反射调用它。
        try {
            // 允许调用非 public 的异常处理方法。
            exceptionHandlerMethod.setAccessible(true);
            // 调用 @ExceptionHandler 方法并拿到它的返回值。
            Object returnValue = invokeExceptionHandler(handlerMethod.getBean(), exceptionHandlerMethod, exception);
            // 当前版本没有 @ResponseStatus，所以异常处理方法成功执行后默认返回 200。
            response.setStatus(HttpServletResponse.SC_OK);
            // 把异常处理方法也包装成 HandlerMethod，方便返回值处理器读取 @ResponseBody。
            HandlerMethod exceptionHandler = new HandlerMethod(handlerMethod.getBean(),
                    handlerMethod.getBeanType(), exceptionHandlerMethod);
            // 委托返回值处理器把异常处理方法的返回值写入响应。
            returnValueHandlers.handleReturnValue(returnValue, exceptionHandler, request, response);
            // 返回 true 表示异常已经被处理。
            return true;
        } catch (Exception ex) {
            // 如果异常处理方法本身也失败，就包装成框架异常向上抛。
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
        // 遍历当前 Controller 中声明的所有方法。
        for (Method method : controllerType.getDeclaredMethods()) {
            // 只关心标注了 @ExceptionHandler 的方法。
            ExceptionHandler exceptionHandler = method.getAnnotation(ExceptionHandler.class);
            // 没有注解的方法不是异常处理方法。
            if (exceptionHandler == null) {
                // 继续检查下一个方法。
                continue;
            }
            // 判断这个 @ExceptionHandler 是否支持当前异常类型。
            if (supportsException(method, exceptionHandler, exception)) {
                // 找到第一个匹配的方法就返回。
                return method;
            }
        }
        // 当前 Controller 中没有匹配的异常处理方法。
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
        // 优先检查 @ExceptionHandler 注解里显式声明的异常类型。
        for (Class<? extends Throwable> exceptionType : exceptionHandler.value()) {
            // isAssignableFrom 支持父类匹配，例如 RuntimeException 可以处理 IllegalArgumentException。
            if (exceptionType.isAssignableFrom(exception.getClass())) {
                // 任意一个声明类型匹配即可支持当前异常。
                return true;
            }
        }
        // 如果注解已经显式声明了异常类型，但没有一个匹配，就不再看方法参数。
        if (exceptionHandler.value().length > 0) {
            // 返回 false 表示不支持当前异常。
            return false;
        }
        // 注解没声明异常类型时，使用唯一方法参数的类型推断支持的异常。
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
        // 无参异常处理方法不需要传入异常对象。
        if (method.getParameterCount() == 0) {
            // 直接调用无参方法。
            return method.invoke(bean);
        }
        // 单参数方法必须能接收当前异常类型。
        if (method.getParameterCount() == 1 && method.getParameterTypes()[0].isAssignableFrom(exception.getClass())) {
            // 把当前异常作为参数传给异常处理方法。
            return method.invoke(bean, exception);
        }
        // 其他参数形式当前教学版暂不支持。
        throw new IllegalStateException("@ExceptionHandler method must have no parameter or one exception parameter: "
                + method);
    }
}
