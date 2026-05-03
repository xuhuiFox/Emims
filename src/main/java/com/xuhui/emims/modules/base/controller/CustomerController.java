package com.xuhui.emims.modules.base.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuhui.emims.common.page.PageQuery;
import com.xuhui.emims.common.page.PageResult;
import com.xuhui.emims.common.result.Result;
import com.xuhui.emims.modules.base.entity.Customer;
import com.xuhui.emims.modules.base.mapper.CustomerMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/base/customer")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerMapper customerMapper;

    @GetMapping("/page")
    public Result<PageResult<Customer>> page(PageQuery pageQuery, String keyword) {
        LambdaQueryWrapper<Customer> wrapper = new LambdaQueryWrapper<Customer>()
                .and(StringUtils.isNotBlank(keyword),
                        w -> w.like(Customer::getCustomerName, keyword).or().like(Customer::getCustomerCode, keyword))
                .orderByDesc(Customer::getCreateTime);
        Page<Customer> page = customerMapper.selectPage(new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize()), wrapper);
        return Result.success(PageResult.of(page.getTotal(), pageQuery.getPageNum(), pageQuery.getPageSize(), page.getRecords()));
    }

    @GetMapping("/all")
    public Result<List<Customer>> all() {
        return Result.success(customerMapper.selectList(
                new LambdaQueryWrapper<Customer>().orderByDesc(Customer::getCreateTime)));
    }

    @GetMapping("/{id}")
    public Result<Customer> getById(@PathVariable Long id) {
        return Result.success(customerMapper.selectById(id));
    }

    @PostMapping
    public Result<Void> create(@Valid @RequestBody CustomerForm form) {
        Customer c = new Customer();
        c.setCustomerName(form.getCustomerName());
        c.setCustomerCode(form.getCustomerCode());
        c.setContactPerson(form.getContactPerson());
        c.setContactPhone(form.getContactPhone());
        c.setAddress(form.getAddress());
        c.setRemark(form.getRemark());
        customerMapper.insert(c);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody CustomerUpdateForm form) {
        Customer c = customerMapper.selectById(form.getId());
        if (c != null) {
            c.setCustomerName(form.getCustomerName());
            c.setContactPerson(form.getContactPerson());
            c.setContactPhone(form.getContactPhone());
            c.setAddress(form.getAddress());
            c.setRemark(form.getRemark());
            customerMapper.updateById(c);
        }
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        customerMapper.deleteById(id);
        return Result.success();
    }
}

@Data
class CustomerForm {
    @NotBlank(message = "客户名称不能为空")
    private String customerName;
    private String customerCode;
    private String contactPerson;
    private String contactPhone;
    private String address;
    private String remark;
}

@Data
class CustomerUpdateForm {
    private Long id;
    @NotBlank(message = "客户名称不能为空")
    private String customerName;
    private String contactPerson;
    private String contactPhone;
    private String address;
    private String remark;
}
