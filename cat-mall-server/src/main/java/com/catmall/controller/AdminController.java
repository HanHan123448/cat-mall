package com.catmall.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catmall.common.BusinessException;
import com.catmall.common.PageResult;
import com.catmall.common.Result;
import com.catmall.common.constant.OrderStatusEnum;
import com.catmall.entity.*;
import com.catmall.mapper.*;
import com.catmall.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserMapper userMapper;
    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;
    private final BrandMapper brandMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final BannerMapper bannerMapper;
    private final AnnouncementMapper announcementMapper;
    private final PointsProductMapper pointsProductMapper;
    private final RechargeMapper rechargeMapper;

    private final OrderService orderService;
    private final RechargeService rechargeService;

    // Hardcoded dev admin credentials
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";

    @PostMapping("/login")
    public Result<Map<String, String>> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        if (ADMIN_USERNAME.equals(username) && ADMIN_PASSWORD.equals(password)) {
            StpUtil.login("admin");
            Map<String, String> result = new HashMap<>();
            result.put("token", StpUtil.getTokenValue());
            return Result.ok(result);
        }
        throw new BusinessException(401, "用户名或密码错误");
    }

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        Map<String, Object> data = new HashMap<>();
        data.put("totalUsers", userMapper.selectCount(null));
        data.put("totalOrders", orderMapper.selectCount(null));
        // Calculate total revenue from completed orders
        QueryWrapper<Order> revenueQuery = new QueryWrapper<>();
        revenueQuery.in("status", OrderStatusEnum.PENDING_DELIVER, OrderStatusEnum.PENDING_RECEIVE,
                OrderStatusEnum.PENDING_COMMENT, OrderStatusEnum.COMPLETED);
        List<Order> completedOrders = orderMapper.selectList(revenueQuery);
        BigDecimal totalRevenue = completedOrders.stream()
                .map(Order::getPayAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        data.put("totalRevenue", totalRevenue);

        QueryWrapper<Order> todayQuery = new QueryWrapper<>();
        todayQuery.ge("create_time", LocalDate.now().toString());
        data.put("todayOrders", orderMapper.selectCount(todayQuery));
        List<Order> todayOrders = orderMapper.selectList(todayQuery);
        BigDecimal todayRevenue = todayOrders.stream()
                .map(Order::getPayAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        data.put("todayRevenue", todayRevenue);

        // Recent orders
        QueryWrapper<Order> recentQuery = new QueryWrapper<>();
        recentQuery.orderByDesc("create_time").last("LIMIT 10");
        List<Order> recentOrders = orderMapper.selectList(recentQuery);
        data.put("recentOrders", recentOrders);

        return Result.ok(data);
    }

    // ========== Product CRUD ==========
    @GetMapping("/products")
    public Result<PageResult<Product>> getProducts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) Integer status) {
        QueryWrapper<Product> qw = new QueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            qw.like("name", keyword);
        }
        if (categoryId != null) {
            qw.eq("category_id", categoryId);
        }
        if (brandId != null) {
            qw.eq("brand_id", brandId);
        }
        if (status != null) {
            qw.eq("is_show", status);
        }
        qw.orderByDesc("create_time");
        Page<Product> p = productMapper.selectPage(new Page<>(page, pageSize), qw);
        return Result.ok(new PageResult<>(p.getRecords(), p.getTotal(), page, pageSize));
    }

    @GetMapping("/products/{id}")
    public Result<Product> getProduct(@PathVariable Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        return Result.ok(product);
    }

    @PostMapping("/products")
    public Result<Product> saveProduct(@RequestBody Product product) {
        if (product.getId() != null) {
            productMapper.updateById(product);
        } else {
            productMapper.insert(product);
        }
        return Result.ok(product);
    }

    @DeleteMapping("/products/{id}")
    public Result<?> deleteProduct(@PathVariable Long id) {
        productMapper.deleteById(id);
        return Result.ok();
    }

    // ========== Category CRUD ==========
    @GetMapping("/categories")
    public Result<List<Category>> getCategories() {
        QueryWrapper<Category> qw = new QueryWrapper<>();
        qw.orderByAsc("sort");
        return Result.ok(categoryMapper.selectList(qw));
    }

    @PostMapping("/categories")
    public Result<Category> saveCategory(@RequestBody Category category) {
        if (category.getId() != null) {
            categoryMapper.updateById(category);
        } else {
            categoryMapper.insert(category);
        }
        return Result.ok(category);
    }

    @DeleteMapping("/categories/{id}")
    public Result<?> deleteCategory(@PathVariable Long id) {
        categoryMapper.deleteById(id);
        return Result.ok();
    }

    // ========== Brand CRUD ==========
    @GetMapping("/brands")
    public Result<List<Brand>> getBrands() {
        QueryWrapper<Brand> qw = new QueryWrapper<>();
        qw.orderByAsc("sort");
        return Result.ok(brandMapper.selectList(qw));
    }

    @PostMapping("/brands")
    public Result<Brand> saveBrand(@RequestBody Brand brand) {
        if (brand.getId() != null) {
            brandMapper.updateById(brand);
        } else {
            brandMapper.insert(brand);
        }
        return Result.ok(brand);
    }

    @DeleteMapping("/brands/{id}")
    public Result<?> deleteBrand(@PathVariable Long id) {
        brandMapper.deleteById(id);
        return Result.ok();
    }

    // ========== Order CRUD ==========
    @GetMapping("/orders")
    public Result<PageResult<Order>> getOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        QueryWrapper<Order> qw = new QueryWrapper<>();
        if (orderNo != null && !orderNo.isEmpty()) {
            qw.eq("order_no", orderNo);
        }
        if (status != null) {
            qw.eq("status", status);
        }
        if (startDate != null && !startDate.isEmpty()) {
            qw.ge("create_time", startDate + " 00:00:00");
        }
        if (endDate != null && !endDate.isEmpty()) {
            qw.le("create_time", endDate + " 23:59:59");
        }
        qw.orderByDesc("create_time");
        Page<Order> p = orderMapper.selectPage(new Page<>(page, pageSize), qw);
        return Result.ok(new PageResult<>(p.getRecords(), p.getTotal(), page, pageSize));
    }

    @GetMapping("/orders/{id}")
    public Result<Map<String, Object>> getOrderDetail(@PathVariable Long id) {
        Order order = orderMapper.selectById(id);
        QueryWrapper<OrderItem> itemQw = new QueryWrapper<>();
        itemQw.eq("order_id", id);
        List<OrderItem> items = orderItemMapper.selectList(itemQw);
        Map<String, Object> data = new HashMap<>();
        data.putAll(orderToMap(order));
        data.put("items", items);
        return Result.ok(data);
    }

    @PutMapping("/orders/{id}/status")
    public Result<?> updateOrderStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Order order = orderMapper.selectById(id);
        if (order == null) throw new BusinessException("订单不存在");
        order.setStatus(body.get("status"));
        if (body.get("status") == OrderStatusEnum.PENDING_DELIVER) {
            order.setPayTime(LocalDateTime.now());
        } else if (body.get("status") == OrderStatusEnum.PENDING_RECEIVE) {
            order.setDeliverTime(LocalDateTime.now());
        }
        orderMapper.updateById(order);
        return Result.ok();
    }

    // ========== User CRUD ==========
    @GetMapping("/users")
    public Result<PageResult<User>> getUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        QueryWrapper<User> qw = new QueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            qw.and(w -> w.like("nickname", keyword).or().like("phone", keyword));
        }
        qw.orderByDesc("create_time");
        Page<User> p = userMapper.selectPage(new Page<>(page, pageSize), qw);
        return Result.ok(new PageResult<>(p.getRecords(), p.getTotal(), page, pageSize));
    }

    @PostMapping("/users/{id}/recharge")
    public Result<?> rechargeUser(@PathVariable Long id, @RequestBody Map<String, BigDecimal> body) {
        BigDecimal amount = body.get("amount");
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("充值金额必须大于0");
        }
        User user = userMapper.selectById(id);
        if (user == null) throw new BusinessException("用户不存在");
        user.setBalance(user.getBalance().add(amount));

        // Bonus points: 1 point per yuan for recharge
        int bonusPoints = amount.intValue();
        user.setPoints(user.getPoints() + bonusPoints);
        user.setTotalPointsEarned(user.getTotalPointsEarned() + bonusPoints);
        userMapper.updateById(user);

        // Create recharge record
        Recharge recharge = new Recharge();
        recharge.setUserId(id);
        recharge.setAmount(amount);
        recharge.setBonusPoints(bonusPoints);
        recharge.setStatus(1); // completed
        recharge.setRechargeNo("R" + System.currentTimeMillis());
        rechargeMapper.insert(recharge);

        return Result.ok();
    }

    // ========== Banner CRUD ==========
    @GetMapping("/banners")
    public Result<List<Banner>> getBanners() {
        QueryWrapper<Banner> qw = new QueryWrapper<>();
        qw.orderByAsc("sort");
        return Result.ok(bannerMapper.selectList(qw));
    }

    @PostMapping("/banners")
    public Result<Banner> saveBanner(@RequestBody Banner banner) {
        if (banner.getId() != null) {
            bannerMapper.updateById(banner);
        } else {
            bannerMapper.insert(banner);
        }
        return Result.ok(banner);
    }

    @DeleteMapping("/banners/{id}")
    public Result<?> deleteBanner(@PathVariable Long id) {
        bannerMapper.deleteById(id);
        return Result.ok();
    }

    // ========== Announcement CRUD ==========
    @GetMapping("/announcements")
    public Result<List<Announcement>> getAnnouncements() {
        QueryWrapper<Announcement> qw = new QueryWrapper<>();
        qw.orderByAsc("sort");
        return Result.ok(announcementMapper.selectList(qw));
    }

    @PostMapping("/announcements")
    public Result<Announcement> saveAnnouncement(@RequestBody Announcement announcement) {
        if (announcement.getId() != null) {
            announcementMapper.updateById(announcement);
        } else {
            announcementMapper.insert(announcement);
        }
        return Result.ok(announcement);
    }

    @DeleteMapping("/announcements/{id}")
    public Result<?> deleteAnnouncement(@PathVariable Long id) {
        announcementMapper.deleteById(id);
        return Result.ok();
    }

    // ========== Points Product CRUD ==========
    @GetMapping("/points-products")
    public Result<PageResult<PointsProduct>> getPointsProducts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        QueryWrapper<PointsProduct> qw = new QueryWrapper<>();
        qw.orderByDesc("create_time");
        Page<PointsProduct> p = pointsProductMapper.selectPage(new Page<>(page, pageSize), qw);
        return Result.ok(new PageResult<>(p.getRecords(), p.getTotal(), page, pageSize));
    }

    @PostMapping("/points-products")
    public Result<PointsProduct> savePointsProduct(@RequestBody PointsProduct pp) {
        if (pp.getId() != null) {
            pointsProductMapper.updateById(pp);
        } else {
            pointsProductMapper.insert(pp);
        }
        return Result.ok(pp);
    }

    @DeleteMapping("/points-products/{id}")
    public Result<?> deletePointsProduct(@PathVariable Long id) {
        pointsProductMapper.deleteById(id);
        return Result.ok();
    }

    /**
     * Convert Order entity to a flat map so frontend receives fields directly.
     */
    private Map<String, Object> orderToMap(Order order) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", order.getId());
        map.put("orderNo", order.getOrderNo());
        map.put("userId", order.getUserId());
        map.put("status", order.getStatus());
        map.put("totalAmount", order.getTotalAmount());
        map.put("goodsAmount", order.getTotalAmount());
        map.put("freight", order.getFreight());
        map.put("discount", order.getDiscountAmount());
        map.put("payAmount", order.getPayAmount());
        map.put("payTime", order.getPayTime());
        map.put("deliverTime", order.getDeliverTime());
        map.put("createTime", order.getCreateTime());
        map.put("addressSnapshot", order.getAddressSnapshot());
        map.put("remark", order.getRemark());
        return map;
    }
}
