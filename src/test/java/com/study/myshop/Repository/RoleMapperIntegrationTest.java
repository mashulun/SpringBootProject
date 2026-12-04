package com.study.myshop.Repository;

import com.study.myshop.po.RolePO;
import com.study.myshop.repository.RoleMapper;
import com.study.myshop.vo.AddRoleVo;
import com.study.myshop.vo.PermissionVo;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import javax.sql.DataSource;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.Statement;
import java.util.List;

import static org.junit.Assert.*;

/**
 * RoleMapper SQL 集成测试：使用 H2 内存库验证真实 SQL，不依赖远程 MySQL
 *
 * @author msl
 */
public class RoleMapperIntegrationTest {

    private static SqlSessionFactory sqlSessionFactory;
    private static SqlSession session;
    private static RoleMapper roleMapper;

    @BeforeClass
    public static void init() throws Exception {
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:myshop;MODE=MySQL;DB_CLOSE_DELAY=-1");
        dataSource.setUser("sa");
        dataSource.setPassword("");

        runSchema(dataSource);

        Environment environment = new Environment("test", new JdbcTransactionFactory(), dataSource);
        Configuration configuration = new Configuration(environment);
        configuration.setMapUnderscoreToCamelCase(false);
        configuration.setCallSettersOnNulls(true);

        InputStream in = Resources.getResourceAsStream("mapper/RoleMapper.xml");
        new XMLMapperBuilder(in, configuration, "mapper/RoleMapper.xml", configuration.getSqlFragments()).parse();

        sqlSessionFactory = new SqlSessionFactoryBuilder().build(configuration);
        session = sqlSessionFactory.openSession(true);
        roleMapper = session.getMapper(RoleMapper.class);
    }

    @AfterClass
    public static void close() {
        if (session != null) {
            session.close();
        }
    }

    private static void runSchema(DataSource dataSource) throws Exception {
        InputStream in = Resources.getResourceAsStream("h2-schema.sql");
        byte[] bytes = new byte[in.available()];
        int read = in.read(bytes);
        assertEquals(bytes.length, read);
        in.close();
        String sql = new String(bytes, "UTF-8");

        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            for (String part : sql.split(";")) {
                if (!part.trim().isEmpty()) {
                    statement.execute(part.trim());
                }
            }
        }
    }

    @Test
    public void selectRoleListByPage_shouldSupportKeywordAndLimit() {
        List<RolePO> firstPage = roleMapper.selectRoleListByPage(null, 0, 2);
        assertEquals(2, firstPage.size());

        List<RolePO> secondPage = roleMapper.selectRoleListByPage(null, 2, 2);
        assertEquals(2, secondPage.size());

        List<RolePO> filtered = roleMapper.selectRoleListByPage("IT", 0, 3);
        assertEquals(1, filtered.size());
        assertEquals("IT管理员", filtered.get(0).getRoleName());
    }

    @Test
    public void selectPermissionVoList_shouldMarkOwnedPermissions() {
        List<PermissionVo> all = roleMapper.selectPermissionVoList(null);
        assertEquals(3, all.size());
        for (PermissionVo permission : all) {
            assertNull(permission.getHas());
        }

        List<PermissionVo> forRoleOne = roleMapper.selectPermissionVoList(1);
        PermissionVo employeeManage = forRoleOne.stream()
                .filter(p -> Integer.valueOf(7).equals(p.getPermissionId()))
                .findFirst()
                .orElseThrow(AssertionError::new);
        assertEquals(Integer.valueOf(1), employeeManage.getHas());
    }

    @Test
    public void insertRoleAndPermissions_shouldUseGeneratedKey() {
        AddRoleVo roleVo = new AddRoleVo(null, "新角色", new Integer[]{1, 7});

        roleMapper.insertRole(roleVo);
        assertNotNull(roleVo.getRoleId());

        roleMapper.insertRolePermission(roleVo);

        RolePO inserted = roleMapper.selectRoleById(roleVo.getRoleId());
        assertEquals("新角色", inserted.getRoleName());

        List<PermissionVo> permissions = roleMapper.selectPermissionVoList(roleVo.getRoleId());
        assertEquals(2, permissions.stream().filter(p -> p.getHas() != null).count());

        roleMapper.deleteRolePermissionByRoleId(roleVo.getRoleId());
        assertEquals(0, roleMapper.selectPermissionVoList(roleVo.getRoleId())
                .stream().filter(p -> p.getHas() != null).count());
    }

    @Test
    public void selectAdminCountByRoleId_shouldReturnLinkedAdminCount() {
        assertEquals(Integer.valueOf(1), roleMapper.selectAdminCountByRoleId(2));
        assertEquals(Integer.valueOf(0), roleMapper.selectAdminCountByRoleId(3));
    }

    @Test
    public void selectRoleListByOperateUrl_shouldFindGrantedRoles() {
        List<RolePO> roles = roleMapper.selectRoleListByOperateUrl("/role/admin");
        assertEquals(1, roles.size());
        assertEquals("系统管理员", roles.get(0).getRoleName());

        assertTrue(roleMapper.selectRoleListByOperateUrl("/not/registered").isEmpty());
    }
}
