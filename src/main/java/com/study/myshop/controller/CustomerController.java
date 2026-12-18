package com.study.myshop.controller;

import com.study.myshop.po.CustomerPO;
import com.study.myshop.service.ICustomerService;
import com.study.myshop.service.OperateLogService;
import com.study.myshop.vo.AddCustomerVo;
import com.study.myshop.vo.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;

/**
 * 客户管理 Web 层控制器（客户信息 / 客户形象）。
 *
 * <p>URL 前缀为 /user，与数据库 menu 中“客户信息”菜单一致。
 * 所有 URL 都需要在 operate/permission_operate 注册，否则会被默认拒绝。</p>
 *
 * @author msl
 * @version 1.0
 */
@Controller
@RequestMapping("/user")
public class CustomerController {

    @Autowired
    private ICustomerService customerService;

    @Autowired
    private OperateLogService operateLogService;

    /**
     * 客户列表页：支持姓名/电话检索和分页。
     *
     * @param keyWords 客户姓名或电话关键字
     * @param page     当前页码
     * @param model    页面模型
     * @return 客户列表模板
     */
    @RequestMapping("/admin")
    public String admin(String keyWords, Integer page, Model model) {
        PageResult<CustomerPO> pageData = customerService.getCustomerPageData(keyWords, page);
        model.addAttribute("pageData", pageData);
        return "user/admin";
    }

    /**
     * 添加客户页面
     */
    @RequestMapping("/add")
    public String add() {
        return "user/add";
    }

    /**
     * 新增客户执行：姓名必填，其余字段可为空。
     *
     * @param customerVo         客户表单数据，含 customer_avatar 图片地址
     * @param redirectAttributes 一次性提示
     * @return 重定向到客户列表或表单页
     */
    @PostMapping("/save")
    public String save(@Valid AddCustomerVo customerVo, BindingResult bindingResult,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("message", "客户姓名不能为空");
            return "redirect:/user/add";
        }
        if (StringUtils.isEmpty(customerVo.getCustomerName())) {
            redirectAttributes.addFlashAttribute("message", "客户姓名不能为空");
            return "redirect:/user/add";
        }
        customerService.addCustomerInfo(customerVo);
        operateLogService.record("客户管理", "新增客户", "客户姓名=" + customerVo.getCustomerName());
        redirectAttributes.addFlashAttribute("message", "添加成功");
        return "redirect:/user/admin";
    }

    /**
     * 删除客户：业务层执行软删除（customer_status=0）。
     *
     * @param id                  客户编号
     * @param redirectAttributes  一次性提示
     * @return 重定向到客户列表
     */
    @PostMapping("/delete")
    public String delete(@RequestParam("id") Integer id, RedirectAttributes redirectAttributes) {
        Boolean removed = customerService.removeCustomerById(id);
        redirectAttributes.addFlashAttribute("message", removed ? "删除成功!" : "删除失败!");
        if (removed != null && removed) {
            operateLogService.record("客户管理", "删除客户", "客户编号=" + id);
        }
        return "redirect:/user/admin";
    }

    /**
     * 修改客户页面
     */
    @RequestMapping("/update")
    public String update(Integer id, Model model) {
        CustomerPO customer = customerService.getCustomer(id);
        if (customer == null) {
            model.addAttribute("message", "客户不存在或已被删除");
            return "redirect:/user/admin";
        }
        model.addAttribute("customer", customer);
        return "user/update";
    }

    /**
     * 修改客户执行：包含客户形象地址的更新。
     *
     * @param customerVo         客户表单数据
     * @param redirectAttributes 一次性提示
     * @return 重定向到客户列表
     */
    @PostMapping("/alter")
    public String alter(@Valid AddCustomerVo customerVo, BindingResult bindingResult,
                        RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("message", "客户姓名不能为空");
            return "redirect:/user/admin";
        }
        if (customerVo.getCustomerId() == null || StringUtils.isEmpty(customerVo.getCustomerName())) {
            redirectAttributes.addFlashAttribute("message", "客户编号和姓名不能为空");
            return "redirect:/user/admin";
        }
        customerService.putCustomerByCustomerVo(customerVo);
        operateLogService.record("客户管理", "修改客户",
                "客户编号=" + customerVo.getCustomerId() + ",姓名=" + customerVo.getCustomerName());
        redirectAttributes.addFlashAttribute("message", "修改成功");
        return "redirect:/user/admin";
    }
}
