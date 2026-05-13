package com.sky.controller.admin;

import com.sky.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

@RestController("adminShopController")
@RequestMapping("/admin/shop")
@Api(tags = "店铺相关接口")
@Slf4j
public class ShopController {

    public static final String KEY = "SHOP_STATUS";

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;  // 泛型修复

    /**
     * 设置店铺的营业状态
     * @param status 1=营业中，0=打烊中
     * @return 统一响应
     */
    @PutMapping("/{status}")
    @ApiOperation("设置店铺的营业状态")
    public Result setStatus(@PathVariable Integer status){
        log.info("设置店铺的营业状态为：{}", status == 1 ? "营业中" : "打烊中");
        // 将状态存入Redis
        redisTemplate.opsForValue().set(KEY, String.valueOf(status));
        return Result.success();
    }

    /**
     * 获取店铺的营业状态
     * @return
     */
    @GetMapping("/status")
    @ApiOperation("获取店铺营业状态")
    public Result<Integer> getStatus() {
        // 1. 从 Redis 获取值
        Object statusObj = redisTemplate.opsForValue().get(KEY);

        Integer status = 0; // 默认值：打烊

        if (statusObj != null) {
            // 2. 【安全处理】兼容各种情况
            if (statusObj instanceof Integer) {
                status = (Integer) statusObj;
            } else if (statusObj instanceof String) {
                // 兼容旧数据（如果还有残留的字符串）
                status = Integer.parseInt((String) statusObj);
            }
        } else {
            // 3. 【可选】Redis 里没有时，设置默认值并写回
            redisTemplate.opsForValue().set(KEY, status);
        }

        log.info("获取到店铺的营业状态为：{}", status == 1 ? "营业中" : "打烊中");
        return Result.success(status);
    }
}