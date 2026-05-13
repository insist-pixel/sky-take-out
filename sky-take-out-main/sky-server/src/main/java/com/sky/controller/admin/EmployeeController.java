package com.sky.controller.admin;

import com.sky.constant.JwtClaimsConstant;
import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Employee;
import com.sky.properties.JwtProperties;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.EmployeeService;
import com.sky.utils.JwtUtil;
import com.sky.vo.EmployeeLoginVO;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 员工管理
 */
@RestController
@RequestMapping("/admin/employee")
@Slf4j
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private JwtProperties jwtProperties;

    /**
     * 登录
     *
     * @param employeeLoginDTO
     * @return
     */
    @PostMapping("/login")
    public Result<EmployeeLoginVO> login(@RequestBody EmployeeLoginDTO employeeLoginDTO) {
        log.info("员工登录：{}", employeeLoginDTO);

        Employee employee = employeeService.login(employeeLoginDTO);

        //登录成功后，生成jwt令牌
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.EMP_ID, employee.getId()); // 将员工ID添加到令牌中
        String token = JwtUtil.createJWT(
                jwtProperties.getAdminSecretKey(), // 管理端员工生成jwt令牌的密钥
                jwtProperties.getAdminTtl(), // 管理端员工生成jwt令牌的过期时间（毫秒）
                claims ); // 令牌中包含的员工信息

        EmployeeLoginVO employeeLoginVO = EmployeeLoginVO.builder() // 构建员工登录VO对象
                .id(employee.getId()) // 设置员工ID
                .userName(employee.getUsername()) // 设置用户名
                .name(employee.getName()) // 设置姓名
                .token(token) // 设置jwt令牌
                .build();

        return Result.success(employeeLoginVO);
    }

    // 新增员工核心接口
    @PostMapping // 接收POST请求（前端提交新增员工数据用POST）
    @ApiOperation("新增员工") // Swagger注解，用于生成接口文档，说明接口功能
    public Result save(@RequestBody EmployeeDTO employeeDTO) {
        log.info("新增员工：{}", employeeDTO); // 日志记录，打印新增的员工数据，方便排查问题
        employeeService.save(employeeDTO); // 调用服务层的save方法处理业务逻辑
        return Result.success(); // 最后一张图修正了返回值，返回“成功”响应给前端（而非null）
    }
    /**
     * 分页查询员工
     *
     * @param employeePageQueryDTO
     * @return
     */
    @GetMapping("page")
    @ApiOperation("分页查询员工")
    public Result<PageResult> page(EmployeePageQueryDTO employeePageQueryDTO) {
        log.info("分页查询员工：{}", employeePageQueryDTO);
        // 调用业务层执行分页查询
        PageResult pageResult = employeeService.pageQuery(employeePageQueryDTO);
        // 封装统一成功响应，返回分页结果
        return Result.success(pageResult);
    }
    @PostMapping("status/{status}")
    @ApiOperation("启用/禁用员工状态")
    //PathVariable：从URL路径中提取动态参数，绑定到方法参数上
    public Result startOrStop(@PathVariable Integer status,long id) {
        employeeService.startOrStop(status,id);
        return Result.success();
    }
    @GetMapping("/{id}")
    @ApiOperation("根据id查询员工信息")
    public Result<Employee> getById(@PathVariable Long id){
        Employee employee =employeeService.getById(id);
        return Result.success(employee);
    }
    @PutMapping
    @ApiOperation("编辑员工信息")
    public Result update(@RequestBody EmployeeDTO employeeDTO){
        log.info("编辑员工信息：{}", employeeDTO);
        employeeService.update(employeeDTO);
        return Result.success();
    }

    /**
     * 退出
     *
     * @return
     */
    @PostMapping("/logout")
    public Result<String> logout() {
        return Result.success();
    }

}
