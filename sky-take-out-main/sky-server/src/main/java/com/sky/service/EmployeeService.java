package com.sky.service;

import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Employee;
import com.sky.result.PageResult;

public interface EmployeeService {

    /**
     * 员工登录
     * @param employeeLoginDTO
     * @return
     */
    Employee login(EmployeeLoginDTO employeeLoginDTO);
    // 新增员工方法定义：入参是EmployeeDTO，无返回值
    void save(EmployeeDTO employeeDTO);

    /**
     * 分页查询
     * @param employeePageQueryDTO 分页查询参数
     * @return 分页结果
     */
    PageResult pageQuery(EmployeePageQueryDTO employeePageQueryDTO);
    /**
     * 启用/禁用员工状态
     * @param status 状态值
     * @param id 员工ID
     */
    void startOrStop(Integer status, long id);
    /**
     * 根据id查询员工信息
     * @param id 员工ID
     * @return 员工信息
     */
    Employee getById(Long id);
    /**
     * 编辑员工信息
     * @param employeeDTO 员工信息DTO
     */
    void update(EmployeeDTO employeeDTO);
}
