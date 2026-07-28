package com.example.minimybatis.builder;

import com.example.minimybatis.mapping.Configuration;
import com.example.minimybatis.mapping.MappedStatement;
import com.example.minimybatis.mapping.ResultMap;
import com.example.minimybatis.mapping.ResultMapping;
import com.example.minimybatis.mapping.SqlCommandType;
import com.example.minimybatis.io.Resources;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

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
        parseResultMaps(namespace, mapper);
        parseStatements(namespace, mapper);
    }

    /**
     * 先解析 resultMap，因为后面的 select 节点可能会通过 resultMap 属性引用它。
     *
     * @param namespace Mapper 命名空间
     * @param mapper mapper 根元素
     */
    private void parseResultMaps(String namespace, Element mapper) {
        NodeList children = mapper.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node node = children.item(i);
            if (isElement(node, "resultMap")) {
                parseResultMap(namespace, (Element) node);
            }
        }
    }

    /**
     * 解析一个 resultMap 节点。
     *
     * @param namespace Mapper 命名空间
     * @param resultMapElement resultMap 元素
     */
    private void parseResultMap(String namespace, Element resultMapElement) {
        String id = resultMapElement.getAttribute("id");
        String fullId = namespace + "." + id;
        Class<?> type = resolveClass(resultMapElement.getAttribute("type"), "resultMap type");
        List<ResultMapping> resultMappings = new ArrayList<>();
        NodeList children = resultMapElement.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node node = children.item(i);
            if (isElement(node, "id") || isElement(node, "result")) {
                Element mappingElement = (Element) node;
                String column = mappingElement.getAttribute("column");
                String property = mappingElement.getAttribute("property");
                boolean idMapping = isElement(node, "id");
                resultMappings.add(new ResultMapping(column, property, idMapping));
            }
        }
        configuration.addResultMap(new ResultMap(fullId, type, resultMappings));
    }

    /**
     * 解析 mapper 下的 select、insert、update、delete 节点。
     *
     * @param namespace Mapper 命名空间
     * @param mapper mapper 根元素
     */
    private void parseStatements(String namespace, Element mapper) {
        NodeList children = mapper.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node node = children.item(i);
            if (isElement(node, "select")) {
                parseStatement(namespace, (Element) node, SqlCommandType.SELECT);
            } else if (isElement(node, "insert")) {
                parseStatement(namespace, (Element) node, SqlCommandType.INSERT);
            } else if (isElement(node, "update")) {
                parseStatement(namespace, (Element) node, SqlCommandType.UPDATE);
            } else if (isElement(node, "delete")) {
                parseStatement(namespace, (Element) node, SqlCommandType.DELETE);
            }
        }
    }

    /**
     * 解析一条 SQL 语句节点。
     *
     * @param namespace Mapper 命名空间
     * @param statementElement SQL 语句元素
     * @param sqlCommandType SQL 命令类型
     */
    private void parseStatement(String namespace, Element statementElement, SqlCommandType sqlCommandType) {
        String id = statementElement.getAttribute("id");
        String statementId = namespace + "." + id;
        String sql = statementElement.getTextContent();
        Class<?> parameterType = resolveClassIfPresent(statementElement.getAttribute("parameterType"), "parameterType");
        ResultMap resultMap = resolveResultMapIfPresent(namespace, statementElement.getAttribute("resultMap"));
        Class<?> resultType = resolveResultType(statementElement, resultMap, sqlCommandType);
        boolean useGeneratedKeys = Boolean.parseBoolean(statementElement.getAttribute("useGeneratedKeys"));
        String keyProperty = blankToNull(statementElement.getAttribute("keyProperty"));
        String keyColumn = blankToNull(statementElement.getAttribute("keyColumn"));
        configuration.addMappedStatement(new MappedStatement(
                namespace,
                id,
                statementId,
                sqlCommandType,
                sql,
                parameterType,
                resultType,
                resultMap,
                useGeneratedKeys,
                keyProperty,
                keyColumn
        ));
    }

    /**
     * 解析 resultType。
     *
     * @param statementElement SQL 语句元素
     * @param resultMap 已解析到的 resultMap
     * @param sqlCommandType SQL 命令类型
     * @return 返回值类型
     */
    private Class<?> resolveResultType(Element statementElement, ResultMap resultMap, SqlCommandType sqlCommandType) {
        String resultTypeName = statementElement.getAttribute("resultType");
        if (!resultTypeName.isBlank()) {
            return resolveClass(resultTypeName, "resultType");
        }
        if (resultMap != null) {
            return resultMap.getType();
        }
        if (SqlCommandType.SELECT.equals(sqlCommandType)) {
            throw new IllegalArgumentException("SELECT statement must declare resultType or resultMap: "
                    + statementElement.getAttribute("id"));
        }
        return null;
    }

    /**
     * 按 MyBatis 常见写法解析 resultMap 引用。
     *
     * @param namespace Mapper 命名空间
     * @param resultMapId resultMap 属性值
     * @return resultMap 映射，不存在时返回 null
     */
    private ResultMap resolveResultMapIfPresent(String namespace, String resultMapId) {
        if (resultMapId == null || resultMapId.isBlank()) {
            return null;
        }
        if (resultMapId.contains(".")) {
            return configuration.getResultMap(resultMapId);
        }
        return configuration.getResultMap(namespace + "." + resultMapId);
    }

    /**
     * 判断当前 DOM 节点是否为指定名称的元素节点。
     *
     * @param node DOM 节点
     * @param tagName 标签名
     * @return 是指定元素返回 true
     */
    private boolean isElement(Node node, String tagName) {
        return node.getNodeType() == Node.ELEMENT_NODE && tagName.equals(node.getNodeName());
    }

    /**
     * 如果类名不为空，则解析成 Class。
     *
     * @param className 类名
     * @param attributeName 属性名，用于异常提示
     * @return Class 对象，类名为空时返回 null
     */
    private Class<?> resolveClassIfPresent(String className, String attributeName) {
        if (className == null || className.isBlank()) {
            return null;
        }
        return resolveClass(className, attributeName);
    }

    /**
     * 根据类名加载 Class。
     *
     * @param className 类名
     * @param attributeName 属性名，用于异常提示
     * @return Class 对象
     */
    private Class<?> resolveClass(String className, String attributeName) {
        try {
            return Class.forName(className);
        } catch (ClassNotFoundException ex) {
            throw new IllegalArgumentException("Cannot resolve " + attributeName + ": " + className, ex);
        }
    }

    /**
     * 把空字符串统一转换为 null。
     *
     * @param value 原始字符串
     * @return 非空字符串或 null
     */
    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value;
    }
}
