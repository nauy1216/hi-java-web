package com.example.minimybatis.builder;

import com.example.minimybatis.mapping.Configuration;
import com.example.minimybatis.session.DefaultSqlSessionFactory;
import com.example.minimybatis.session.SqlSessionFactory;
import com.example.minimybatis.io.Resources;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.io.InputStream;
import java.util.Properties;

/**
 * SqlSessionFactory 构建器。
 */
public class SqlSessionFactoryBuilder {
    /**
     * 根据 XML 输入流构建 SqlSessionFactory。
     *
     * @param inputStream mini-mybatis 配置文件输入流
     * @return SqlSessionFactory
     */
    public SqlSessionFactory build(InputStream inputStream) {
        // 先把 XML 配置文件解析成内存里的 Configuration 对象。
        Configuration configuration = parseConfiguration(inputStream);
        // 再把 Configuration 交给默认 SqlSessionFactory，后续 openSession 会依赖这份配置。
        return new DefaultSqlSessionFactory(configuration);
    }

    /**
     * 解析 mini-mybatis 全局配置文件。
     *
     * @param inputStream 配置文件输入流
     * @return 全局配置
     */
    private Configuration parseConfiguration(InputStream inputStream) {
        // 使用 DOM 解析器读取 XML 文档。
        Document document = XmlDocumentParser.parse(inputStream);
        // 获取 XML 根节点，也就是 <configuration>。
        Element root = document.getDocumentElement();
        // 创建 mini-mybatis 的全局配置对象。
        Configuration configuration = new Configuration();
        // 解析 <properties>，得到 jdbc.url、jdbc.username、jdbc.password 等外部属性。
        Properties properties = parseProperties(root);
        // 解析 <environments>，找到默认环境，并把数据源信息写入 Configuration。
        parseEnvironment(root, configuration, properties);
        // 解析 <mappers>，加载每一个 Mapper XML。
        parseMappers(root, configuration);
        // 返回完整的全局配置。
        return configuration;
    }

    /**
     * 解析 properties 节点。
     *
     * @param root XML 根节点
     * @return 属性集合
     */
    private Properties parseProperties(Element root) {
        // 创建 Java 标准 Properties 容器，用来保存配置属性。
        Properties properties = new Properties();
        // 尝试读取 <configuration> 的直接子节点 <properties>。
        Element propertiesElement = optionalDirectChild(root, "properties");
        // 如果没有配置 <properties>，就返回空属性集合。
        if (propertiesElement == null) {
            // 空 Properties 仍然可用，只是后续不能解析 ${xxx}。
            return properties;
        }
        // 读取 <properties resource="..."> 中的 resource 属性。
        String resource = propertiesElement.getAttribute("resource");
        // 如果 resource 不为空，就从 classpath 加载外部 properties 文件。
        if (resource != null && !resource.isBlank()) {
            // 使用 Resources 工具读取 classpath 资源，写法模仿 MyBatis 官方 API。
            try (InputStream inputStream = Resources.getResourceAsStream(resource)) {
                // 把 properties 文件内容加载到 Properties 对象中。
                properties.load(inputStream);
            } catch (java.io.IOException ex) {
                // 如果资源关闭或读取失败，包装成运行时异常，方便测试直接暴露问题。
                throw new IllegalStateException("Failed to load properties resource: " + resource, ex);
            }
        }
        // 支持 <properties> 内部继续写 <property name="" value=""/>。
        NodeList propertyNodes = propertiesElement.getElementsByTagName("property");
        // 遍历所有内联 property 节点。
        for (int i = 0; i < propertyNodes.getLength(); i++) {
            // 当前节点转成 DOM Element，方便读取属性。
            Element property = (Element) propertyNodes.item(i);
            // 内联 property 会覆盖或补充 resource 文件中的同名属性。
            properties.setProperty(property.getAttribute("name"), property.getAttribute("value"));
        }
        // 返回最终合并好的属性集合。
        return properties;
    }

    /**
     * 解析 environments 节点。
     *
     * @param root XML 根节点
     * @param configuration 全局配置
     * @param properties 属性集合
     */
    private void parseEnvironment(Element root, Configuration configuration, Properties properties) {
        // 获取 <environments> 直接子节点。
        Element environments = firstDirectChild(root, "environments");
        // 读取 default 属性，例如 default="development"。
        String defaultEnvironmentId = environments.getAttribute("default");
        // 在所有 <environment> 中找到 id 等于 default 的那个环境。
        Element environment = findEnvironment(environments, defaultEnvironmentId);
        // 在默认环境中读取 <dataSource> 节点。
        Element dataSource = firstDirectChild(environment, "dataSource");
        // 读取 driver 属性值，并解析其中的 ${jdbc.driver} 占位符。
        configuration.setJdbcDriver(resolvePlaceholders(property(dataSource, "driver"), properties));
        // 读取 url 属性值，并解析其中的 ${jdbc.url} 占位符。
        configuration.setJdbcUrl(resolvePlaceholders(property(dataSource, "url"), properties));
        // 读取 username 属性值，并解析其中的 ${jdbc.username} 占位符。
        configuration.setJdbcUsername(resolvePlaceholders(property(dataSource, "username"), properties));
        // 读取 password 属性值，并解析其中的 ${jdbc.password} 占位符。
        configuration.setJdbcPassword(resolvePlaceholders(property(dataSource, "password"), properties));
    }

    /**
     * 解析 mappers 节点。
     *
     * @param root XML 根节点
     * @param configuration 全局配置
     */
    private void parseMappers(Element root, Configuration configuration) {
        // 获取 <mappers> 直接子节点。
        Element mappers = firstDirectChild(root, "mappers");
        // 获取 <mappers> 下所有 <mapper> 节点。
        NodeList mapperNodes = mappers.getElementsByTagName("mapper");
        // 创建 Mapper XML 解析器，把解析结果注册到同一个 Configuration 中。
        MapperXmlParser mapperXmlParser = new MapperXmlParser(configuration);
        // 遍历每一个 <mapper resource="..."/>。
        for (int i = 0; i < mapperNodes.getLength(); i++) {
            // 当前 mapper 节点。
            Element mapper = (Element) mapperNodes.item(i);
            // 读取 resource 属性，并解析对应 Mapper XML。
            mapperXmlParser.parse(mapper.getAttribute("resource"));
        }
    }

    /**
     * 获取指定名称的第一个子元素。
     *
     * @param parent 父元素
     * @param tagName 子元素名称
     * @return 子元素
     */
    private Element firstDirectChild(Element parent, String tagName) {
        // 先尝试查找可选直接子节点。
        Element child = optionalDirectChild(parent, tagName);
        // 如果找不到，说明配置缺少必需节点。
        if (child == null) {
            // 抛出明确异常，告诉学习者缺少哪个 XML 节点。
            throw new IllegalArgumentException("Missing <" + tagName + "> in mini-mybatis config");
        }
        // 返回找到的子节点。
        return child;
    }

    /**
     * 获取指定名称的可选直接子元素。
     *
     * @param parent 父元素
     * @param tagName 子元素名称
     * @return 子元素，找不到返回 null
     */
    private Element optionalDirectChild(Element parent, String tagName) {
        // 读取父节点的所有直接子节点，里面可能包含文本、换行和元素。
        NodeList children = parent.getChildNodes();
        // 遍历所有直接子节点。
        for (int i = 0; i < children.getLength(); i++) {
            // 只处理 Element 类型节点，并比较标签名。
            if (children.item(i) instanceof Element child && tagName.equals(child.getTagName())) {
                // 找到后立即返回。
                return child;
            }
        }
        // 找不到时返回 null，让调用方决定是否报错。
        return null;
    }

    /**
     * 查找默认 environment。
     *
     * @param environments environments 元素
     * @param defaultEnvironmentId 默认环境 ID
     * @return environment 元素
     */
    private Element findEnvironment(Element environments, String defaultEnvironmentId) {
        // 获取 <environments> 下所有 <environment> 节点。
        NodeList environmentNodes = environments.getElementsByTagName("environment");
        // 遍历每一个 environment。
        for (int i = 0; i < environmentNodes.getLength(); i++) {
            // 当前 environment 节点。
            Element environment = (Element) environmentNodes.item(i);
            // 判断当前 environment.id 是否等于 environments.default。
            if (defaultEnvironmentId.equals(environment.getAttribute("id"))) {
                // 找到默认环境后返回。
                return environment;
            }
        }
        // 如果 default 指向的 environment 不存在，说明配置错误。
        throw new IllegalArgumentException("Default environment not found: " + defaultEnvironmentId);
    }

    /**
     * 获取 dataSource 中的 property 值。
     *
     * @param dataSource dataSource 元素
     * @param name property 名称
     * @return property 值
     */
    private String property(Element dataSource, String name) {
        // 获取 dataSource 下所有 property 节点。
        NodeList propertyNodes = dataSource.getElementsByTagName("property");
        // 遍历 property 节点。
        for (int i = 0; i < propertyNodes.getLength(); i++) {
            // 当前 property 节点。
            Element property = (Element) propertyNodes.item(i);
            // 比较 property.name 是否等于目标名称。
            if (name.equals(property.getAttribute("name"))) {
                // 找到后返回 property.value。
                return property.getAttribute("value");
            }
        }
        // 找不到必需的数据源属性时抛出异常。
        throw new IllegalArgumentException("Missing dataSource property: " + name);
    }

    /**
     * 解析 ${name} 占位符。
     *
     * @param value 原始值
     * @param properties 属性集合
     * @return 替换后的值
     */
    private String resolvePlaceholders(String value, Properties properties) {
        // resolved 保存不断替换后的结果。
        String resolved = value;
        // 查找第一个 ${ 的位置。
        int start = resolved.indexOf("${");
        // 只要还能找到 ${，就继续替换。
        while (start != -1) {
            // 查找和 ${ 对应的 }。
            int end = resolved.indexOf("}", start);
            // 如果没有右花括号，说明占位符写错了。
            if (end == -1) {
                // 抛出明确异常，指出原始配置值。
                throw new IllegalArgumentException("Missing } in placeholder: " + value);
            }
            // 截取占位符中的属性名，例如 ${jdbc.url} 得到 jdbc.url。
            String key = resolved.substring(start + 2, end);
            // 从 Properties 中读取属性值。
            String replacement = properties.getProperty(key);
            // 如果属性不存在，说明 properties 文件或 key 写错了。
            if (replacement == null) {
                // 抛出明确异常，指出缺少哪个属性。
                throw new IllegalArgumentException("Property not found: " + key);
            }
            // 用属性值替换 ${key}。
            resolved = resolved.substring(0, start) + replacement + resolved.substring(end + 1);
            // 继续查找下一个 ${。
            start = resolved.indexOf("${");
        }
        // 返回完全替换后的字符串。
        return resolved;
    }
}
