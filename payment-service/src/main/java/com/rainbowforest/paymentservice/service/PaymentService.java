package com.rainbowforest.paymentservice.service;

import com.rainbowforest.paymentservice.config.VNPayConfig;
import com.rainbowforest.paymentservice.entity.Order;
import com.rainbowforest.paymentservice.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class PaymentService {

    @Value("${vnpay.tmnCode}")
    private String tmnCode;

    @Value("${vnpay.hashSecret}")
    private String hashSecret;

    @Value("${vnpay.payUrl}")
    private String payUrl;

    @Value("${vnpay.returnUrl}")
    private String returnUrl;

    private final OrderRepository orderRepository;

    public PaymentService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    /**
     * Tạo URL thanh toán VNPay từ thông tin đơn hàng.
     * orderId từ frontend (ID của order trong order-service) được dùng làm vnp_TxnRef.
     */
    public String createPayment(Order orderRequest, HttpServletRequest request) {
        // Đảm bảo orderId được set đúng (từ frontend) – không để UUID random ghi đè
        if (orderRequest.getOrderId() == null || orderRequest.getOrderId().isBlank()) {
            orderRequest.setOrderId(String.valueOf(System.currentTimeMillis()));
        }

        // Lưu đơn hàng với trạng thái Pending
        orderRequest.setStatus(0);
        orderRepository.save(orderRequest);

        // Thông tin VNPay
        String vnp_Version  = "2.1.0";
        String vnp_Command  = "pay";
        String vnp_TxnRef   = orderRequest.getOrderId();
        String vnp_IpAddr   = VNPayConfig.getIpAddress(request);
        String vnp_TmnCode  = tmnCode;

        // Sanitize orderInfo: VNPay chỉ chấp nhận ký tự ASCII, không dấu
        String rawOrderInfo = orderRequest.getOrderInfo();
        String vnp_OrderInfo = (rawOrderInfo != null && !rawOrderInfo.isBlank())
                ? rawOrderInfo.replaceAll("[^a-zA-Z0-9 ]", "")
                : "Thanh toan don hang " + vnp_TxnRef;

        // VNPay yêu cầu amount = số tiền × 100 (đơn vị: đồng × 100)
        BigDecimal amount = orderRequest.getAmount().multiply(new BigDecimal(100));
        String vnp_Amount = String.valueOf(amount.toBigInteger());

        Map<String, String> vnp_Params = new TreeMap<>(); // TreeMap tự sort để đảm bảo thứ tự
        vnp_Params.put("vnp_Version",   vnp_Version);
        vnp_Params.put("vnp_Command",   vnp_Command);
        vnp_Params.put("vnp_TmnCode",   vnp_TmnCode);
        vnp_Params.put("vnp_Amount",    vnp_Amount);
        vnp_Params.put("vnp_CurrCode",  "VND");
        vnp_Params.put("vnp_TxnRef",    vnp_TxnRef);
        vnp_Params.put("vnp_OrderInfo", vnp_OrderInfo);
        vnp_Params.put("vnp_OrderType", "other");
        vnp_Params.put("vnp_Locale",    "vn");
        vnp_Params.put("vnp_ReturnUrl", returnUrl);
        vnp_Params.put("vnp_IpAddr",    vnp_IpAddr);

        LocalDateTime now = LocalDateTime.now();
        vnp_Params.put("vnp_CreateDate", VNPayConfig.formatDate(now));
        vnp_Params.put("vnp_ExpireDate", VNPayConfig.formatDate(now.plusMinutes(15)));

        // Build hash data và query string (TreeMap đã sort sẵn, không cần sort lại)
        StringBuilder hashData = new StringBuilder();
        StringBuilder query    = new StringBuilder();

        for (Map.Entry<String, String> entry : vnp_Params.entrySet()) {
            String fieldName  = entry.getKey();
            String fieldValue = entry.getValue();
            if (fieldValue != null && !fieldValue.isEmpty()) {
                try {
                    if (hashData.length() > 0) {
                        hashData.append('&');
                        query.append('&');
                    }
                    // Hash data dùng UTF-8 encode value (theo spec VNPay 2.1.0)
                    hashData.append(fieldName).append('=')
                            .append(URLEncoder.encode(fieldValue, StandardCharsets.UTF_8.toString()));
                    // Query string cũng encode
                    query.append(URLEncoder.encode(fieldName, StandardCharsets.US_ASCII.toString()))
                         .append('=')
                         .append(URLEncoder.encode(fieldValue, StandardCharsets.UTF_8.toString()));
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                }
            }
        }

        String vnp_SecureHash = VNPayConfig.hmacSHA512(hashSecret, hashData.toString());
        String queryUrl = query.toString() + "&vnp_SecureHash=" + vnp_SecureHash;
        return payUrl + "?" + queryUrl;
    }

    /**
     * Cập nhật trạng thái đơn hàng thành công (gọi sau khi VNPay callback verify OK).
     */
    public void processPaymentSuccess(String orderId) {
        Order order = orderRepository.findByOrderId(orderId);
        if (order != null) {
            order.setStatus(1); // 1 = Thành công
            orderRepository.save(order);
        }
    }

    /**
     * Cập nhật trạng thái đơn hàng thất bại.
     */
    public void processPaymentFailed(String orderId) {
        Order order = orderRepository.findByOrderId(orderId);
        if (order != null) {
            order.setStatus(-1); // -1 = Thất bại
            orderRepository.save(order);
        }
    }

    /**
     * Xử lý thanh toán nội bộ (dùng cho test hoặc COD).
     */
    public Order processInternalPayment(Order orderRequest) {
        orderRequest.setStatus(1);
        return orderRepository.save(orderRequest);
    }

    /**
     * Verify chữ ký HMAC-SHA512 từ VNPay callback.
     * Quan trọng: fields phải KHÔNG chứa vnp_SecureHash và vnp_SecureHashType.
     */
    public boolean verifyPayment(Map<String, String> fields, String vnp_SecureHash) {
        if (vnp_SecureHash == null || vnp_SecureHash.isEmpty()) {
            return false;
        }

        // Sort theo key để đảm bảo thứ tự giống khi build hash
        List<String> fieldNames = new ArrayList<>(fields.keySet());
        Collections.sort(fieldNames);
        StringBuilder hashData = new StringBuilder();

        for (String fieldName : fieldNames) {
            String fieldValue = fields.get(fieldName);
            if (fieldValue != null && !fieldValue.isEmpty()) {
                try {
                    if (hashData.length() > 0) {
                        hashData.append('&');
                    }
                    hashData.append(fieldName).append('=')
                            .append(URLEncoder.encode(fieldValue, StandardCharsets.UTF_8.toString()));
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                }
            }
        }

        String calculatedHash = VNPayConfig.hmacSHA512(hashSecret, hashData.toString());
        return calculatedHash.equalsIgnoreCase(vnp_SecureHash); // Case-insensitive compare
    }
}
