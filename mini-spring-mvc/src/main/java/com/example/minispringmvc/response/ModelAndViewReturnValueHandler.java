package com.example.minispringmvc.response;

import com.example.minispringmvc.handler.HandlerMethod;
import com.example.minispringmvc.view.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * ModelAndView 返回值处理器。
 *
 * <p>第 5 阶段先只负责保存视图名和模型数据，不做真实页面跳转。
 * 第 6 阶段实现 ViewResolver 后，可以从 request 中取出这里保存的 ModelAndView 继续渲染。</p>
 */
public class ModelAndViewReturnValueHandler implements ReturnValueHandler {
    /**
     * 判断对象是否是 ModelAndView。
     *
     * @param returnValue Controller 返回值
     * @return 是 ModelAndView 返回 true
     */
    static boolean isModelAndView(Object returnValue) {
        return returnValue instanceof ModelAndView;
    }

    /**
     * 把 ModelAndView 暴露到 request 属性中。
     *
     * @param modelAndView 视图和模型
     * @param request HTTP 请求
     * @param response HTTP 响应
     */
    static void exposeModelAndView(ModelAndView modelAndView,
                                   HttpServletRequest request,
                                   HttpServletResponse response) {
        request.setAttribute(ModelAndView.REQUEST_ATTRIBUTE, modelAndView);
        request.setAttribute(ModelAndView.VIEW_NAME_ATTRIBUTE, modelAndView.getViewName());
        request.setAttribute(ModelAndView.MODEL_ATTRIBUTE, modelAndView.getModel());
        response.setStatus(HttpServletResponse.SC_OK);
    }

    /**
     * 只处理 ModelAndView 返回值。
     *
     * @param returnValue Controller 返回值
     * @param handlerMethod 当前 Controller 方法
     * @return 支持返回 true
     */
    @Override
    public boolean supportsReturnValue(Object returnValue, HandlerMethod handlerMethod) {
        return isModelAndView(returnValue);
    }

    /**
     * 保存 ModelAndView，等待后续视图解析阶段使用。
     *
     * @param returnValue Controller 返回值
     * @param handlerMethod 当前 Controller 方法
     * @param request HTTP 请求
     * @param response HTTP 响应
     */
    @Override
    public void handleReturnValue(Object returnValue,
                                  HandlerMethod handlerMethod,
                                  HttpServletRequest request,
                                  HttpServletResponse response) {
        exposeModelAndView((ModelAndView) returnValue, request, response);
    }
}
