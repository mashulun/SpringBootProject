package com.study.myshop.service.impl;

import com.study.myshop.po.AdminPO;
import com.study.myshop.repository.AdminMapper;
import com.study.myshop.repository.RoleMapper;
import com.study.myshop.service.IAdminService;
import com.study.myshop.util.PageUtil;
import com.study.myshop.vo.AddAdminVo;
import com.study.myshop.vo.AdminVo;
import com.study.myshop.vo.PageResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author msl
 * @version 1.0
 * @create 2023-09-27 10:27
 */
@Service
public class AdminServiceImpl implements IAdminService {

    @Resource
    private AdminMapper adminMapper;

    @Resource
    private RoleMapper roleMapper;

    /**
     * 每页条数，来自配置 myshop.page.size，默认 20
     */
    @Value("${myshop.page.size:20}")
    private int pageSize;

    /***
     * 获取员工的数据数量-支持keyWords
     */
    @Override
    public Integer getAdminCount(String keyWords) {
        return adminMapper.selectAdminCount(keyWords);
    }

    /***
     * 获取员工列表。SQL已排除密码列，无需再在内存中清空密码
     */
    @Override
    public List<AdminPO> getAdminList(String keyWords, Integer offset, Integer rows) {
        return adminMapper.selectAllAdmin(keyWords, offset, rows);
    }

    /**
     * 软删除员工并清理其角色关联
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean removeAdminByAdminId(Integer id) {
        boolean deleted = adminMapper.deleteByAdminId(id);
        if (deleted) {
            deleted = roleMapper.deleteRoleByAdminId(id);
        }
        return deleted;
    }

    /***
     * 新增员工及角色关联
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addAdminInfo(AddAdminVo adminVo) {
        adminMapper.insertAdminByAddAdminVo(adminVo);
        if (adminVo.getRoles() != null && adminVo.getRoles().length > 0) {
            adminMapper.insertAdminRoleAddByAddAdmin(adminVo);
        }
    }

    /****
     * 获取员工信息
     */
    @Override
    public AdminVo getAdmin(Integer adminId) {
        return adminMapper.selectAdminVo(adminId);
    }

    /***
     * 修改员工信息和角色信息。
     * 注意：无论是否勾选角色，都要先删除旧关联，否则"取消全部角色"不会生效。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void putAdminByAdminVo(AddAdminVo adminVo) {
        boolean updated = adminMapper.updateAdminByAddAdminVo(adminVo);
        if (updated) {
            adminMapper.deleteAdminRoleByAdminId(adminVo.getAdminId());
            if (adminVo.getRoles() != null && adminVo.getRoles().length > 0) {
                adminMapper.insertAdminRoleAddByAddAdmin(adminVo);
            }
        }
    }

    /***
     * 获取员工分页数据
     */
    @Override
    public PageResult<AdminPO> getAdminPageData(String keyWords, Integer page) {
        int count = adminMapper.selectAdminCount(keyWords);
        int allPage = PageUtil.getAllPage(count, pageSize);
        int current = PageUtil.normalizePage(page, allPage);
        int offset = PageUtil.getOffset(current, pageSize);

        List<AdminPO> adminList = adminMapper.selectAllAdmin(keyWords, offset, pageSize);
        return new PageResult<>(adminList, current, allPage, pageSize, keyWords);
    }
}
