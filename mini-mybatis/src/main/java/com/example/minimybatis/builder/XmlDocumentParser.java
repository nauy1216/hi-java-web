package com.example.minimybatis.builder;

import org.w3c.dom.Document;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.io.InputStream;

/**
 * XML 文档解析工具。
 */
final class XmlDocumentParser {
    /**
     * 工具类不需要创建实例。
     */
    private XmlDocumentParser() {
    }

    /**
     * 把输入流解析成 DOM 文档。
     *
     * @param inputStream XML 输入流
     * @return DOM 文档
     */
    static Document parse(InputStream inputStream) {
        // XML 解析过程可能抛出多种受检异常，这里统一包装成运行时异常。
        try {
            // 创建 DOM 解析器工厂。
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            // 支持 MyBatis 风格 DOCTYPE，但禁止加载外部 DTD，避免测试时访问网络。
            factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
            // 禁止外部通用实体，减少 XML 外部实体风险。
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            // 禁止外部参数实体，继续减少 XML 外部实体风险。
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            // 不展开实体引用。
            factory.setExpandEntityReferences(false);
            // 创建真正的 DOM DocumentBuilder。
            DocumentBuilder builder = factory.newDocumentBuilder();
            // 遇到 DOCTYPE 的外部 DTD 时返回空内容，避免联网读取 mybatis.org 的 DTD。
            builder.setEntityResolver((publicId, systemId) -> new InputSource(new StringReader("")));
            // 把输入流解析成 DOM Document。
            return builder.parse(new InputSource(inputStream));
        } catch (Exception ex) {
            // 解析失败时抛出运行时异常，保留原始异常作为 cause。
            throw new IllegalStateException("Failed to parse XML", ex);
        }
    }
}
