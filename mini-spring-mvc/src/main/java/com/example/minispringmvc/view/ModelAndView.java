package com.example.minispringmvc.view;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 视图和模型对象。
 *
 * <p>ModelAndView 用来表达“渲染哪个页面”和“页面需要哪些数据”。
 * 第 5 阶段先只把它作为返回值模型保存起来，第 6 阶段实现 ViewResolver 后再真正渲染页面。</p>
 */
public class ModelAndView {
    /**
     * request 中保存完整 ModelAndView 的属性名。
     */
    public static final String REQUEST_ATTRIBUTE = ModelAndView.class.getName() + ".request";

    /**
     * request 中保存视图名的属性名。
     */
    public static final String VIEW_NAME_ATTRIBUTE = ModelAndView.class.getName() + ".viewName";

    /**
     * request 中保存模型 Map 的属性名。
     */
    public static final String MODEL_ATTRIBUTE = ModelAndView.class.getName() + ".model";

    private final String viewName;
    private final Map<String, Object> model = new LinkedHashMap<>();

    /**
     * 创建 ModelAndView。
     *
     * @param viewName 视图名
     */
    public ModelAndView(String viewName) {
        this.viewName = viewName;
    }

    /**
     * 创建带初始模型的 ModelAndView。
     *
     * @param viewName 视图名
     * @param model 模型数据
     */
    public ModelAndView(String viewName, Map<String, Object> model) {
        this.viewName = viewName;
        this.model.putAll(model);
    }

    /**
     * 获取视图名。
     *
     * @return 视图名
     */
    public String getViewName() {
        return viewName;
    }

    /**
     * 添加模型数据。
     *
     * @param name 模型名称
     * @param value 模型值
     * @return 当前对象，便于链式调用
     */
    public ModelAndView addObject(String name, Object value) {
        model.put(name, value);
        return this;
    }

    /**
     * 获取只读模型数据。
     *
     * @return 模型数据
     */
    public Map<String, Object> getModel() {
        return Collections.unmodifiableMap(model);
    }
}
