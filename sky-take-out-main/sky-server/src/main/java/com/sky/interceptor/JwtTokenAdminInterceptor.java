package com.sky.interceptor;

import com.sky.constant.JwtClaimsConstant;
import com.sky.context.BaseContext;
import com.sky.properties.JwtProperties;
import com.sky.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * jwt令牌校验的拦截器
 */
@Component
@Slf4j
public class JwtTokenAdminInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtProperties jwtProperties;

    /**
     * 校验jwt
     *
     * @param request
     * @param response
     * @param handler
     * @return
     * @throws Exception
     */
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //判断当前拦截到的是Controller的方法还是其他资源
        if (!(handler instanceof HandlerMethod)) {
            //当前拦截到的不是动态方法，直接放行
            return true;
        }

        //1、从请求头中获取令牌
// 前端登录后会把JWT令牌放在请求头中，这里从配置类中拿到请求头的key，取出令牌
        String token = request.getHeader(jwtProperties.getAdminTokenName());

//2、校验令牌
        try {
            log.info("jwt校验:{}", token);
            // 用管理员端的密钥解析JWT，校验签名、有效期，非法/过期会直接抛异常
            Claims claims = JwtUtil.parseJWT(jwtProperties.getAdminSecretKey(), token);
            // 从JWT的载荷中，取出当前登录的员工ID
            Long empId = Long.valueOf(claims.get(JwtClaimsConstant.EMP_ID).toString());
            log.info("当前员工id: ", empId);
            // 核心：把当前登录员工ID，存入BaseContext（线程本地变量）
            BaseContext.setCurrentId(empId);
            //3、令牌校验通过，放行请求，进入Controller
            return true;
        } catch (Exception ex) {
            //4、令牌校验不通过，设置401未授权状态码，拦截请求
            response.setStatus(401);
            return false;
        }
    }
}
