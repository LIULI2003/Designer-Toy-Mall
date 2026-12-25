package com.toymall.service;

import com.toymall.entity.Order;
import com.toymall.entity.OrderTracking;
import com.toymall.entity.WarehouseAddress;
import com.toymall.mapper.OrderTrackingMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 物流轨迹生成服务
 * 根据发货地和收货地自动生成合理的物流轨迹
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TrackingGeneratorService {

    private final OrderTrackingMapper orderTrackingMapper;

    // 主要城市的经纬度数据
    private static final Map<String, double[]> CITY_COORDINATES = new HashMap<>();

    // 物流状态
    private static final String STATUS_SHIPPED = "已发货";
    private static final String STATUS_TRANSIT = "运输中";
    private static final String STATUS_DELIVERING = "派送中";
    private static final String STATUS_DELIVERED = "已签收";

    static {
        // 华北地区
        CITY_COORDINATES.put("北京", new double[]{116.4074, 39.9042});
        CITY_COORDINATES.put("天津", new double[]{117.2008, 39.0842});
        CITY_COORDINATES.put("石家庄", new double[]{114.5149, 38.0423});
        CITY_COORDINATES.put("太原", new double[]{112.5489, 37.8570});
        CITY_COORDINATES.put("呼和浩特", new double[]{111.6708, 40.8183});

        // 东北地区
        CITY_COORDINATES.put("沈阳", new double[]{123.4328, 41.8057});
        CITY_COORDINATES.put("长春", new double[]{125.3245, 43.8868});
        CITY_COORDINATES.put("哈尔滨", new double[]{126.5356, 45.8038});

        // 华东地区
        CITY_COORDINATES.put("上海", new double[]{121.4737, 31.2304});
        CITY_COORDINATES.put("南京", new double[]{118.7969, 32.0603});
        CITY_COORDINATES.put("杭州", new double[]{120.1536, 30.2875});
        CITY_COORDINATES.put("合肥", new double[]{117.2830, 31.8612});
        CITY_COORDINATES.put("福州", new double[]{119.3062, 26.0753});
        CITY_COORDINATES.put("南昌", new double[]{115.9102, 28.6765});
        CITY_COORDINATES.put("济南", new double[]{117.0009, 36.6758});

        // 华中地区
        CITY_COORDINATES.put("郑州", new double[]{113.6254, 34.7579});
        CITY_COORDINATES.put("武汉", new double[]{114.3055, 30.5931});
        CITY_COORDINATES.put("长沙", new double[]{112.9823, 28.1941});

        // 华南地区
        CITY_COORDINATES.put("广州", new double[]{113.2644, 23.1291});
        CITY_COORDINATES.put("深圳", new double[]{114.0579, 22.5431});
        CITY_COORDINATES.put("南宁", new double[]{108.3200, 22.8152});
        CITY_COORDINATES.put("海口", new double[]{110.1999, 20.0442});

        // 西南地区
        CITY_COORDINATES.put("重庆", new double[]{106.5516, 29.5630});
        CITY_COORDINATES.put("成都", new double[]{104.0668, 30.5728});
        CITY_COORDINATES.put("贵阳", new double[]{106.6302, 26.6476});
        CITY_COORDINATES.put("昆明", new double[]{102.7103, 25.0455});

        // 西北地区
        CITY_COORDINATES.put("西安", new double[]{108.9398, 34.3416});
        CITY_COORDINATES.put("兰州", new double[]{103.8342, 36.0611});
        CITY_COORDINATES.put("西宁", new double[]{101.7778, 36.6171});
        CITY_COORDINATES.put("银川", new double[]{106.2588, 38.4682});
        CITY_COORDINATES.put("乌鲁木齐", new double[]{87.6177, 43.8256});
    }

    // 途经城市（区域中心城市）
    private static final List<String> TRANSIT_CITIES = Arrays.asList(
            "北京", "上海", "广州", "深圳", "武汉", "成都", "西安", "郑州", "南京", "杭州"
    );

    /**
     * 为订单生成物流轨迹
     */
    public List<OrderTracking> generateTracking(Order order, WarehouseAddress warehouse) {
        List<OrderTracking> trackingList = new ArrayList<>();

        // 获取发货地和收货地
        String originCity = extractCity(warehouse.getAddress());
        String destCity = extractCity(order.getAddress());

        log.info("生成物流轨迹: 从 {} 到 {}", originCity, destCity);

        // 获取起点和终点坐标
        double[] originCoords = getCityCoordinates(originCity);
        double[] destCoords = getCityCoordinates(destCity);

        // 生成途经城市
        List<String> routeCities = generateRoute(originCity, destCity);

        LocalDateTime baseTime = LocalDateTime.now();

        // 1. 发货节点
        OrderTracking shippedNode = createTrackingNode(
                order, 1, STATUS_SHIPPED,
                warehouse.getCity() + "市" + (warehouse.getProvince() != null ? warehouse.getProvince() : ""),
                originCoords[0], originCoords[1],
                "商品已从【" + warehouse.getName() + "】发出",
                "由" + (order.getTrackingCompany() != null ? order.getTrackingCompany() : "快递") + "揽收",
                baseTime.minusHours(2)
        );
        trackingList.add(shippedNode);

        // 2. 途经节点
        int sortOrder = 2;
        for (int i = 0; i < routeCities.size(); i++) {
            String city = routeCities.get(i);
            double[] coords = getCityCoordinates(city);
            long hoursOffset = 12 + i * 8;

            String description;
            String remark;
            if (i == 0) {
                description = "快件已到达【" + city + "】分拨中心";
                remark = "正在发往下一站";
            } else {
                description = "快件已从【" + routeCities.get(i - 1) + "】发出，正在运往【" + city + "】";
                remark = "预计" + (i + 1) + "天后到达";
            }

            OrderTracking transitNode = createTrackingNode(
                    order, sortOrder++, STATUS_TRANSIT,
                    city + "市",
                    coords[0], coords[1],
                    description,
                    remark,
                    baseTime.minusHours(hoursOffset)
            );
            trackingList.add(transitNode);
        }

        // 3. 派送节点
        OrderTracking deliveringNode = createTrackingNode(
                order, sortOrder++, STATUS_DELIVERING,
                destCity + "市",
                destCoords[0], destCoords[1],
                "快递员正在为您派送",
                "请保持电话畅通",
                baseTime.minusHours(6)
        );
        trackingList.add(deliveringNode);

        // 4. 签收节点（模拟）
        OrderTracking deliveredNode = createTrackingNode(
                order, sortOrder, STATUS_DELIVERED,
                destCity + "市",
                destCoords[0], destCoords[1],
                "快件已签收，签收人：" + order.getConsignee(),
                "感谢使用我们的服务",
                baseTime.plusHours(2)
        );
        trackingList.add(deliveredNode);

        // 保存到数据库
        for (OrderTracking tracking : trackingList) {
            orderTrackingMapper.insert(tracking);
        }

        log.info("成功生成 {} 条物流轨迹", trackingList.size());
        return trackingList;
    }

    /**
     * 生成路线 - 根据起点和终点选择合理的途经城市
     */
    private List<String> generateRoute(String origin, String dest) {
        List<String> route = new ArrayList<>();

        double[] originCoords = getCityCoordinates(origin);
        double[] destCoords = getCityCoordinates(dest);

        // 计算方向
        double dx = destCoords[0] - originCoords[0];
        double dy = destCoords[1] - originCoords[1];
        double distance = Math.sqrt(dx * dx + dy * dy);

        // 根据距离决定途经城市数量
        int numTransit = 0;
        if (distance > 15) { // 远距离（跨省）
            numTransit = 2;
        } else if (distance > 5) { // 中距离
            numTransit = 1;
        }

        // 选择合适的途经城市
        List<String> candidates = new ArrayList<>(TRANSIT_CITIES);
        candidates.remove(origin);
        candidates.remove(dest);

        // 根据地理位置排序
        candidates.sort((a, b) -> {
            double[] aCoords = getCityCoordinates(a);
            double[] bCoords = getCityCoordinates(b);
            double aDist = calculateRouteScore(originCoords, aCoords, destCoords);
            double bDist = calculateRouteScore(originCoords, bCoords, destCoords);
            return Double.compare(aDist, bDist);
        });

        // 取前N个
        for (int i = 0; i < numTransit && i < candidates.size(); i++) {
            route.add(candidates.get(i));
        }

        return route;
    }

    /**
     * 计算路线得分 - 点越接近直线得分越低
     */
    private double calculateRouteScore(double[] origin, double[] point, double[] dest) {
        // 计算点到直线的距离
        double A = dest[1] - origin[1];
        double B = origin[0] - dest[0];
        double C = dest[0] * origin[1] - origin[0] * dest[1];

        double distanceToLine = Math.abs(A * point[0] + B * point[1] + C) / Math.sqrt(A * A + B * B);

        // 计算点到起点的距离
        double distToOrigin = Math.sqrt(
                Math.pow(point[0] - origin[0], 2) + Math.pow(point[1] - origin[1], 2)
        );

        return distanceToLine * 10 + distToOrigin;
    }

    /**
     * 从地址中提取城市名
     */
    private String extractCity(String address) {
        if (address == null || address.isEmpty()) {
            return "北京";
        }

        // 简单匹配
        for (String city : CITY_COORDINATES.keySet()) {
            if (address.contains(city)) {
                return city;
            }
        }

        // 尝试匹配省名对应的省会
        for (Map.Entry<String, double[]> entry : CITY_COORDINATES.entrySet()) {
            String city = entry.getKey();
            if (address.contains(city.replace("市", "").replace("省", ""))) {
                return city;
            }
        }

        return "北京";
    }

    /**
     * 获取城市坐标
     */
    private double[] getCityCoordinates(String city) {
        return CITY_COORDINATES.getOrDefault(city, CITY_COORDINATES.get("北京"));
    }

    /**
     * 创建物流节点
     */
    private OrderTracking createTrackingNode(
            Order order, int sortOrder, String status,
            String location, double longitude, double latitude,
            String description, String remark, LocalDateTime time
    ) {
        OrderTracking tracking = new OrderTracking();
        tracking.setOrderId(order.getId());
        tracking.setOrderNo(order.getOrderNo());
        tracking.setTrackingNo(order.getTrackingNo());
        tracking.setStatus(status);
        tracking.setLocation(location);
        tracking.setLongitude(longitude);
        tracking.setLatitude(latitude);
        tracking.setDescription(description);
        tracking.setRemark(remark);
        tracking.setSortOrder(sortOrder);
        tracking.setCreatedAt(time);
        tracking.setUpdatedAt(time);
        return tracking;
    }
}
