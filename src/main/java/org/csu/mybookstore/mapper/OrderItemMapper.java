package org.csu.mybookstore.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.csu.mybookstore.entity.OrderItem;

/**
 * 订单明细 Mapper：纯 CRUD，继承 BaseMapper&lt;OrderItem&gt;；
 * 明细的增删改查都由 MyBatis-Plus 提供，不需要自定义 SQL。
 */
@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {
}
