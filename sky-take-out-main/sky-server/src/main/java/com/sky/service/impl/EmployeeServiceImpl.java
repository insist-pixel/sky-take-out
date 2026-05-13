package com.sky.service.impl;



import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.PasswordConstant;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Employee;
import com.sky.exception.AccountLockedException;
import com.sky.exception.AccountNotFoundException;
import com.sky.exception.PasswordErrorException;
import com.sky.mapper.EmployeeMapper;
import com.sky.result.PageResult;
import com.sky.service.EmployeeService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private EmployeeMapper employeeMapper;

    /**
     * 员工登录
     *
     * @param employeeLoginDTO
     * @return
     */
    public Employee login(EmployeeLoginDTO employeeLoginDTO) {
        String username = employeeLoginDTO.getUsername();
        String password = employeeLoginDTO.getPassword();

        //1、根据用户名查询数据库中的数据
        Employee employee = employeeMapper.getByUsername(username);

        //2、处理各种异常情况（用户名不存在、密码不对、账号被锁定）
        if (employee == null) {
            //账号不存在
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        //密码比对
        //  后期需要进行md5加密，然后再进行比对
        password = DigestUtils.md5DigestAsHex(password.getBytes());

        if (!password.equals(employee.getPassword())) {
            //密码错误
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        if (employee.getStatus() == StatusConstant.DISABLE) {
            //账号被锁定
            throw new AccountLockedException(MessageConstant.ACCOUNT_LOCKED);
        }

        //3、返回实体对象
        return employee;
    }

    @Override
    public void save(EmployeeDTO employeeDTO) {
        // 1. 创建Employee实体类对象（用于和数据库交互，DTO是前端传的，Entity是数据库映射的）
        Employee employee = new Employee();

        // 2. 属性拷贝：把EmployeeDTO中的属性（如姓名、手机号、身份证号）复制到Employee中
        // 避免手动setName、setPhone等重复代码
        BeanUtils.copyProperties(employeeDTO, employee);

        // 3. 设置账号状态：默认“正常”（1=正常，0=锁定），StatusConstant是常量类，ENABLE=1
        employee.setStatus(StatusConstant.ENABLE);

        // 4. 设置默认密码：默认密码123456（PasswordConstant.DEFAULT_PASSWORD），并MD5加密
        // MD5加密是为了安全，数据库中不存明文密码
        employee.setPassword(DigestUtils.md5DigestAsHex(PasswordConstant.DEFAULT_PASSWORD.getBytes()));

        // 5. 设置创建时间/修改时间：当前系统时间
//        employee.setCreateTime(LocalDateTime.now());
//        employee.setUpdateTime(LocalDateTime.now());

        // 6. 设置创建人/修改人ID：TODO标注“待优化”，目前写死10L，后期要改成“当前登录员工的ID”
//        employee.setCreateUser(BaseContext.getCurrentId());  // 从ThreadLocal中取出当前登录用户ID
//        employee.setUpdateUser(BaseContext.getCurrentId());

        // 7. 调用Mapper层，将处理好的Employee对象插入数据库
        employeeMapper.insert(employee);
    }
    /**
     * 分页查询员工
     * @param employeePageQueryDTO
     * @return
     */
    @Override
    public PageResult pageQuery(EmployeePageQueryDTO employeePageQueryDTO) {
        // 1. 开启分页：PageHelper分页插件，绑定当前线程的分页参数
        PageHelper.startPage(employeePageQueryDTO.getPage(), employeePageQueryDTO.getPageSize());
        // 2. 调用Mapper执行查询，PageHelper会自动拦截SQL，拼接limit分页语句
        com.github.pagehelper.Page<Employee> page = employeeMapper.pageQuery(employeePageQueryDTO);
        // 3. 从分页结果中提取核心数据：总记录数、当前页记录列表
        // 总记录数：page.getTotal()
        // 当前页记录列表：page.getResult()
        long total = page.getTotal();
        List<Employee> records = page.getResult();
        // 4. 封装成项目统一的PageResult对象返回
        return new PageResult(total, records);
    }

    @Override
    public void startOrStop(Integer status, long id) {
        // 1. 创建Employee实体类对象（用于和数据库交互，DTO是前端传的，Entity是数据库映射的）
        //builder模式：链式调用，方便创建对象
        Employee employee = Employee.builder().status(status).id(id).build();
        // 2. 调用Mapper层，更新数据库中的状态
        employeeMapper.update(employee);

    }
    /**
     * 根据id查询员工信息
     * @param id 员工ID
     * @return 员工信息
     */
    @Override
    public Employee getById(Long id) {
        Employee employee = employeeMapper.getById(id);
        employee.setPassword("****");
        return employee;
    }
    /**
     * 编辑员工信息
     * @param employeeDTO 员工信息DTO
     */
    @Override
    public void update(EmployeeDTO employeeDTO) {
        Employee employee = new Employee();
        BeanUtils.copyProperties(employeeDTO,employee);
//        employee.setUpdateTime(LocalDateTime.now());
//        employee.setUpdateUser(BaseContext.getCurrentId());
        employeeMapper.update(employee);
    }

}
