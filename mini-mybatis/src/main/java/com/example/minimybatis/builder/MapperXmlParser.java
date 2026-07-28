package com.example.minimybatis.builder;

import com.example.minimybatis.mapping.Configuration;
import com.example.minimybatis.mapping.MappedStatement;
import com.example.minimybatis.io.Resources;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.io.InputStream;

/**
 * Mapper XML 解析器。
 */
public class MapperXmlParser {
    /**
     * 全局配置。
     */
    private final Configuration configuration;

    /**
     * 创建 Mapper XML 解析器。
     *
     * @param configuration 全局配置
     */
    public MapperXmlParser(Configuration configuration) {
        this.configuration = configuration;
    }

    /**
     * 解析指定 classpath 资源下的 Mapper XML。
     *
     * @param resource Mapper XML 路径
     */
    public void parse(String resource) {
        try (InputStream inputStream = Resources.getResourceAsStream(resource)) {
            parseDocument(XmlDocumentParser.parse(inputStream));
        } catch (java.io.IOException ex) {
            throw new IllegalStateException("Failed to close mapper XML stream: " + resource, ex);
        }
    }

    /**
     * 解析 Mapper XML 文档。
     *
     * @param document XML 文档
     */
    private void parseDocument(Document document) {
        Element mapper = document.getDocumentElement();
        String namespace = mapper.getAttribute("namespace");
        NodeList selectNodes = mapper.getElementsByTagName("select");
        for (int i = 0; i < selectNodes.getLength(); i++) {
            parseSelect(namespace, (Element) selectNodes.item(i));
        }
    }

    /**
     * 解析 select 节点。
     *
     * @param namespace Mapper 命名空间
     * @param select select 元素
     */
    private void parseSelect(String namespace, Element select) {
        String id = select.getAttribute("id");
        String resultTypeName = select.getAttribute("resultType");
        String statementId = namespace + "." + id;
        String sql = select.getTextContent();
        Class<?> resultType = resolveClass(resultTypeName);
        configuration.addMappedStatement(new MappedStatement(statementId, sql, resultType));
    }

    /**
     * 根据类名加载 Class。
     *
     * @param className 类名
     * @return Class 对象
     */
    private Class<?> resolveClass(String className) {
        try {
            return Class.forName(className);
        } catch (ClassNotFoundException ex) {
            throw new IllegalArgumentException("Cannot resolve resultType: " + className, ex);
        }
    }

}
