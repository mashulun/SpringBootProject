package com.study.myshop.Repository;

import com.study.myshop.repository.AdminMapper;
import com.study.myshop.repository.MenuMapper;
import com.study.myshop.repository.OperateLogMapper;
import com.study.myshop.repository.RoleMapper;
import org.apache.ibatis.io.Resources;
import org.junit.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertTrue;

/**
 * 校验所有 MyBatis XML 格式正确，且每个 Mapper 方法都有对应 SQL 语句
 *
 * @author msl
 */
public class MapperXmlValidationTest {

    private static final Class<?>[] MAPPERS = {
            AdminMapper.class,
            RoleMapper.class,
            MenuMapper.class,
            OperateLogMapper.class
    };

    @Test
    public void allMapperStatementsShouldMatchInterfaces() throws Exception {
        for (Class<?> mapper : MAPPERS) {
            String simpleName = mapper.getSimpleName();
            String resource = "mapper/" + simpleName + ".xml";

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            // 离线解析：不加载 mybatis-3-mapper.dtd，避免网络请求
            factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
            factory.setFeature("http://xml.org/sax/features/validation", false);

            InputStream in = Resources.getResourceAsStream(resource);
            Document document = factory.newDocumentBuilder().parse(in);
            in.close();

            Element root = document.getDocumentElement();
            assertTrue(resource + " 命名空间错误",
                    mapper.getName().equals(root.getAttribute("namespace")));

            Set<String> statementIds = new HashSet<>();
            NodeList statements = root.getElementsByTagName("*");
            for (int i = 0; i < statements.getLength(); i++) {
                Element element = (Element) statements.item(i);
                String tag = element.getTagName();
                if ("select".equals(tag) || "insert".equals(tag) || "update".equals(tag) || "delete".equals(tag)) {
                    statementIds.add(element.getAttribute("id"));
                }
            }

            for (Method method : mapper.getDeclaredMethods()) {
                assertTrue(simpleName + "." + method.getName() + " 缺少对应SQL语句",
                        statementIds.contains(method.getName()));
            }
        }
    }
}
