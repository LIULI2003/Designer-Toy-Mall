package com.toymall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.toymall.common.BusinessException;
import com.toymall.entity.*;
import com.toymall.mapper.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private OrderItemMapper orderItemMapper;

    @Mock
    private CartMapper cartMapper;

    @Mock
    private ProductMapper productMapper;

    @Mock
    private AddressMapper addressMapper;

    @Mock
    private UserMapper userMapper;

    private OrderService orderService;

    private Product testProduct;
    private Cart testCart;
    private Address testAddress;
    private Order testOrder;

    @BeforeEach
    void setUp() throws Exception {
        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setName("测试商品");
        testProduct.setPrice(new BigDecimal("99.99"));
        testProduct.setStock(100);
        testProduct.setStatus(true);
        testProduct.setSalesCount(0);

        testCart = new Cart();
        testCart.setId(1L);
        testCart.setUserId(1L);
        testCart.setProductId(1L);
        testCart.setQuantity(2);
        testCart.setChecked(true);

        testAddress = new Address();
        testAddress.setId(1L);
        testAddress.setUserId(1L);
        testAddress.setConsignee("张三");
        testAddress.setPhone("13800138000");
        testAddress.setProvince("广东省");
        testAddress.setCity("深圳市");
        testAddress.setDistrict("南山区");
        testAddress.setAddress("科技园路1号");

        testOrder = new Order();
        testOrder.setId(1L);
        testOrder.setOrderNo("ORD202401011200000001");
        testOrder.setUserId(1L);
        testOrder.setTotalAmount(new BigDecimal("199.98"));
        testOrder.setPayAmount(new BigDecimal("199.98"));
        testOrder.setOrderStatus("PENDING");
        testOrder.setPayStatus("UNPAID");
        testOrder.setConsignee("张三");
        testOrder.setConsigneePhone("13800138000");
        testOrder.setAddress("广东省深圳市南山区科技园路1号");

        orderService = new OrderService(orderItemMapper, cartMapper, productMapper, addressMapper, userMapper);

        Field baseMapperField = OrderService.class.getSuperclass().getDeclaredField("baseMapper");
        baseMapperField.setAccessible(true);
        baseMapperField.set(orderService, orderMapper);
    }

    @Test
    void createOrder_WhenCartHasItems_ShouldCreateOrderSuccessfully() {
        List<Cart> carts = Arrays.asList(testCart);
        when(cartMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(carts);
        when(productMapper.selectById(1L)).thenReturn(testProduct);
        when(addressMapper.selectById(1L)).thenReturn(testAddress);
        when(orderMapper.insert(any(Order.class))).thenReturn(1);
        when(orderItemMapper.insert(any(OrderItem.class))).thenReturn(1);
        when(cartMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(1);

        Order result = orderService.createOrder(1L, 1L, "尽快发货");

        assertNotNull(result);
        assertEquals("PENDING", result.getOrderStatus());
        assertEquals("UNPAID", result.getPayStatus());
        verify(orderMapper, times(1)).insert(any(Order.class));
        verify(orderItemMapper, times(1)).insert(any(OrderItem.class));
        verify(cartMapper, times(1)).delete(any(LambdaQueryWrapper.class));
    }

    @Test
    void createOrder_WhenCartIsEmpty_ShouldThrowException() {
        when(cartMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        BusinessException exception = assertThrows(BusinessException.class,
            () -> orderService.createOrder(1L, 1L, null));

        assertEquals("购物车为空", exception.getMessage());
    }

    @Test
    void cancelOrder_WhenOrderPending_ShouldCancelSuccessfully() {
        testOrder.setOrderStatus("PENDING");
        when(orderMapper.selectById(1L)).thenReturn(testOrder);
        when(orderMapper.updateById(any(Order.class))).thenReturn(1);

        OrderItem orderItem = new OrderItem();
        orderItem.setProductId(1L);
        orderItem.setQuantity(2);
        when(orderItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(orderItem));
        when(productMapper.selectById(1L)).thenReturn(testProduct);
        when(productMapper.updateById(any(Product.class))).thenReturn(1);

        Order result = orderService.cancelOrder(1L, 1L, "不想要了");

        assertNotNull(result);
        assertEquals("CANCELLED", result.getOrderStatus());
        verify(productMapper, times(1)).updateById(any(Product.class));
    }

    @Test
    void cancelOrder_WhenOrderNotPending_ShouldThrowException() {
        testOrder.setOrderStatus("CONFIRMED");
        when(orderMapper.selectById(1L)).thenReturn(testOrder);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> orderService.cancelOrder(1L, 1L, "原因"));

        assertEquals("订单无法取消", exception.getMessage());
    }

    @Test
    void cancelOrder_WhenOrderNotFound_ShouldThrowException() {
        when(orderMapper.selectById(999L)).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> orderService.cancelOrder(1L, 999L, "原因"));

        assertEquals("订单不存在", exception.getMessage());
    }

    @Test
    void payOrder_WhenOrderUnpaid_ShouldPaySuccessfully() {
        testOrder.setPayStatus("UNPAID");
        when(orderMapper.selectById(1L)).thenReturn(testOrder);
        when(orderMapper.updateById(any(Order.class))).thenReturn(1);

        Order result = orderService.payOrder(1L, 1L, "WECHAT");

        assertNotNull(result);
        assertEquals("PAID", result.getPayStatus());
        assertEquals("CONFIRMED", result.getOrderStatus());
        assertNotNull(result.getPayTime());
    }

    @Test
    void payOrder_WhenOrderAlreadyPaid_ShouldThrowException() {
        testOrder.setPayStatus("PAID");
        when(orderMapper.selectById(1L)).thenReturn(testOrder);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> orderService.payOrder(1L, 1L, "WECHAT"));

        assertEquals("订单已支付", exception.getMessage());
    }

    @Test
    void confirmReceive_WhenOrderDelivered_ShouldConfirmSuccessfully() {
        testOrder.setOrderStatus("DELIVERED");
        when(orderMapper.selectById(1L)).thenReturn(testOrder);
        when(orderMapper.updateById(any(Order.class))).thenReturn(1);

        Order result = orderService.confirmReceive(1L, 1L);

        assertNotNull(result);
        assertEquals("COMPLETED", result.getOrderStatus());
        assertNotNull(result.getReceiveTime());
    }

    @Test
    void confirmReceive_WhenOrderNotDelivered_ShouldThrowException() {
        testOrder.setOrderStatus("CONFIRMED");
        when(orderMapper.selectById(1L)).thenReturn(testOrder);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> orderService.confirmReceive(1L, 1L));

        assertEquals("订单未发货", exception.getMessage());
    }

    @Test
    void deliveryOrder_WhenOrderConfirmed_ShouldDeliverySuccessfully() {
        testOrder.setOrderStatus("CONFIRMED");
        when(orderMapper.selectById(1L)).thenReturn(testOrder);
        when(orderMapper.updateById(any(Order.class))).thenReturn(1);

        Order result = orderService.deliveryOrder(1L, "SF123456789", "顺丰速运");

        assertNotNull(result);
        assertEquals("DELIVERED", result.getOrderStatus());
        assertEquals("SF123456789", result.getTrackingNo());
        assertEquals("顺丰速运", result.getTrackingCompany());
        assertNotNull(result.getDeliveryTime());
    }

    @Test
    void deliveryOrder_WhenOrderStatusIncorrect_ShouldThrowException() {
        testOrder.setOrderStatus("PENDING");
        when(orderMapper.selectById(1L)).thenReturn(testOrder);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> orderService.deliveryOrder(1L, "SF123456789", "顺丰速运"));

        assertEquals("订单状态不正确，无法发货", exception.getMessage());
    }

    @Test
    void getOrderList_ShouldReturnPaginatedOrders() {
        Page<Order> mockPage = new Page<>(1, 10);
        mockPage.setRecords(Arrays.asList(testOrder));
        when(orderMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(mockPage);
        when(orderItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(new ArrayList<>());

        Page<Order> result = orderService.getOrderList(1L, null, 1, 10);

        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
    }

    @Test
    void getOrderDetail_WhenOrderExists_ShouldReturnOrderWithItems() {
        when(orderMapper.selectById(1L)).thenReturn(testOrder);
        OrderItem orderItem = new OrderItem();
        orderItem.setId(1L);
        orderItem.setOrderId(1L);
        orderItem.setProductName("测试商品");
        when(orderItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(orderItem));

        Order result = orderService.getOrderDetail(1L, 1L);

        assertNotNull(result);
        assertNotNull(result.getOrderItems());
        assertEquals(1, result.getOrderItems().size());
    }

    @Test
    void getOrderDetail_WhenOrderNotBelongsToUser_ShouldThrowException() {
        testOrder.setUserId(999L);
        when(orderMapper.selectById(1L)).thenReturn(testOrder);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> orderService.getOrderDetail(1L, 1L));

        assertEquals("订单不存在", exception.getMessage());
    }

    @Test
    void getAdminOrderList_ShouldReturnPaginatedOrders() {
        Page<Order> mockPage = new Page<>(1, 10);
        mockPage.setRecords(Arrays.asList(testOrder));
        when(orderMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(mockPage);
        when(userMapper.selectById(any())).thenReturn(null);
        when(orderItemMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(new ArrayList<>());

        Page<Order> result = orderService.getAdminOrderList(null, 1, 10);

        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
    }

    @Test
    void getTodayOrderCount_ShouldReturnCorrectCount() {
        when(orderMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(10L);

        long result = orderService.getTodayOrderCount();

        assertEquals(10L, result);
    }

    @Test
    void getUserOrderCount_ShouldReturnCorrectCount() {
        when(orderMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(5L);

        long result = orderService.getUserOrderCount(1L);

        assertEquals(5L, result);
    }
}
