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
    // 使用类名作为前缀，降低和业务 request attribute 名称冲突的概率。
    public static final String REQUEST_ATTRIBUTE = ModelAndView.class.getName() + ".request";

    /**
     * request 中保存视图名的属性名。
     */
    // 保存视图名，例如 users/list，后续 ViewResolver 会用它寻找模板。
    public static final String VIEW_NAME_ATTRIBUTE = ModelAndView.class.getName() + ".viewName";

    /**
     * request 中保存模型 Map 的属性名。
     */
    // 保存模型数据 Map，后续页面渲染时可以从这里读取变量。
    public static final String MODEL_ATTRIBUTE = ModelAndView.class.getName() + ".model";

    // 保存视图名称。
    private final String viewName;
    // 保存页面渲染需要的数据，使用 LinkedHashMap 让调试输出顺序更稳定。
    private final Map<String, Object> model = new LinkedHashMap<>();

    /**
     * 创建 ModelAndView。
     *
     * @param viewName 视图名
     */
    public ModelAndView(String viewName) {
        // 记录要渲染的视图名称。
        this.viewName = viewName;
    }

    /**
     * 创建带初始模型的 ModelAndView。
     *
     * @param viewName 视图名
     * @param model 模型数据
     */
    public ModelAndView(String viewName, Map<String, Object> model) {
        // 记录要渲染的视图名称。
        this.viewName = viewName;
        // 把调用方传入的初始模型数据复制到内部 Map。
        this.model.putAll(model);
    }

    /**
     * 获取视图名。
     *
     * @return 视图名
     */
    public String getViewName() {
        // 返回当前对象保存的视图名称。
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
        // 添加一项模型数据，页面渲染时可以通过 name 读取 value。
        model.put(name, value);
        // 返回 this，让调用方可以链式添加多个模型属性。
        return this;
    }

    /**
     * 获取只读模型数据。
     *
     * @return 模型数据
     */
    public Map<String, Object> getModel() {
        // 返回只读模型，避免外部代码绕过 addObject 随意修改内部状态。
        return Collections.unmodifiableMap(model);
    }
}
