package com.sky.task;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import com.sky.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Slf4j
public class OrderTask {

    @Autowired
    private OrderMapper orderMapper;
    /**
     * 处理超时未支付订单
     * 执行规则：每分钟0秒触发一次
     * 业务规则：下单后超过15分钟未支付，自动取消订单
     */
    @Scheduled(cron = "0 * * * * ?")
    @Transactional(rollbackFor = Exception.class) // 加事务，保证批量更新的原子性
    public void processTimeoutOrder(){
        log.info("【定时任务】开始处理超时未支付订单，当前时间：{}", LocalDateTime.now());

        // 计算超时时间：当前时间 - 15分钟，下单时间早于这个时间的就是超时订单
        LocalDateTime timeoutTime = LocalDateTime.now().minusMinutes(-15);

        // 查询待付款状态+超时的订单
        List<Orders> timeoutOrderList = orderMapper.getByStatusAndOrderTimeLT(Orders.PENDING_PAYMENT, timeoutTime);

        if(timeoutOrderList != null && !timeoutOrderList.isEmpty()){
            log.info("【定时任务】查询到{}条超时未支付订单，开始处理", timeoutOrderList.size());
            // 批量更新订单状态
            for (Orders orders : timeoutOrderList) {
                orders.setStatus(Orders.CANCELLED);
                orders.setCancelReason("订单超时，自动取消");
                orders.setCancelTime(LocalDateTime.now());
                orderMapper.update(orders);
                log.info("【定时任务】订单{}已自动取消", orders.getNumber());
            }
        }
        log.info("【定时任务】超时未支付订单处理完成");
    }

    @Scheduled(cron = "0 0 1 * * ?")     //每天凌晨1点执行一次
    public void processDeliveryOrder() {
        log.info("定时处理派送中超时订单，当前时间：{}", LocalDateTime.now());
        LocalDateTime time = LocalDateTime.now().plusMinutes(-60);
        List<Orders> orders = orderMapper.getByStatusAndOrderTimeLT(Orders.DELIVERY_IN_PROGRESS,time);
        if(orders.size()>0&&orders!=null){
            for (Orders order : orders) {
                order.setStatus(Orders.COMPLETED);
                orderMapper.update(order);
            }
        }
    }
}
