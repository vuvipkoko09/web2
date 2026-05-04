package com.rainbowforest.paymentservice.controller;

import com.rainbowforest.paymentservice.entity.Order;
import com.rainbowforest.paymentservice.repository.OrderRepository;
import com.rainbowforest.paymentservice.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/payment")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class PaymentController {

    private final PaymentService paymentService;
    private final OrderRepository orderRepository;

    public PaymentController(PaymentService paymentService, OrderRepository orderRepository) {
        this.paymentService = paymentService;
        this.orderRepository = orderRepository;
    }

    /**
     * Tạo URL thanh toán VNPay và trả về cho frontend.
     * Frontend nhận URL → redirect browser sang VNPay sandbox.
     */
    @PostMapping("/create")
    public ResponseEntity<?> createPaymentUrl(@RequestBody Order orderRequest, HttpServletRequest request) {
        try {
            String paymentUrl = paymentService.createPayment(orderRequest, request);
            Map<String, String> response = new HashMap<>();
            response.put("paymentUrl", paymentUrl);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Không thể tạo URL thanh toán: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    /**
     * VNPay callback sau khi user thanh toán xong.
     * VNPay sẽ GET đến returnUrl đã cấu hình (http://localhost:8900/api/payment/vnpay-return)
     * → Gateway forward → đây
     * → Verify chữ ký → update DB → redirect về frontend với kết quả
     */
    @GetMapping("/vnpay-return")
    public void paymentReturn(HttpServletRequest request, HttpServletResponse response) throws IOException {

        Map<String, String> fields = new HashMap<>();
        for (Map.Entry<String, String[]> entry : request.getParameterMap().entrySet()) {
            if (entry.getValue() != null && entry.getValue().length > 0) {
                fields.put(entry.getKey(), entry.getValue()[0]);
            }
        }

        // Lấy và tách secure hash ra khỏi fields trước khi verify
        String vnp_SecureHash = request.getParameter("vnp_SecureHash");
        fields.remove("vnp_SecureHash");
        fields.remove("vnp_SecureHashType");

        // Xác minh chữ ký từ VNPay
        boolean isVerified = paymentService.verifyPayment(fields, vnp_SecureHash);

        // Lấy thông tin giao dịch từ callback params
        String orderId       = request.getParameter("vnp_TxnRef");       // mã đơn hàng ta gửi
        String responseCode  = request.getParameter("vnp_ResponseCode"); // "00" = thành công
        String transactionNo = request.getParameter("vnp_TransactionNo"); // mã GD của VNPay
        String bankCode      = request.getParameter("vnp_BankCode");      // ngân hàng
        String amount        = request.getParameter("vnp_Amount");        // số tiền * 100

        // URL redirect về frontend
        String frontendBase = "http://localhost:5173/payment/result";
        String redirectUrl;

        if (isVerified && "00".equals(responseCode)) {
            // Thanh toán thành công → update trạng thái trong DB
            paymentService.processPaymentSuccess(orderId);

            // Tính lại số tiền thực (VNPay gửi amount*100)
            String realAmount = amount != null ? String.valueOf(Long.parseLong(amount) / 100) : "0";

            redirectUrl = frontendBase
                    + "?orderId=" + orderId
                    + "&success=true"
                    + "&method=vnpay"
                    + "&amount=" + realAmount
                    + "&bankCode=" + (bankCode != null ? bankCode : "")
                    + "&transactionNo=" + (transactionNo != null ? transactionNo : "");
        } else {
            // Thanh toán thất bại hoặc chữ ký không hợp lệ
            redirectUrl = frontendBase
                    + "?orderId=" + (orderId != null ? orderId : "UNKNOWN")
                    + "&success=false"
                    + "&method=vnpay"
                    + "&responseCode=" + (responseCode != null ? responseCode : "99");
        }

        response.sendRedirect(redirectUrl);
    }

    /**
     * (Tùy chọn) Endpoint xử lý thanh toán nội bộ/test không qua VNPay.
     */
    @PostMapping("/process")
    public ResponseEntity<?> processPayment(@RequestBody Order orderRequest) {
        Order savedOrder = paymentService.processInternalPayment(orderRequest);

        Map<String, Object> result = new HashMap<>();
        result.put("message", "Thanh toán thành công!");
        result.put("orderId", savedOrder.getOrderId());
        result.put("amount", savedOrder.getAmount());
        result.put("status", "SUCCESS");

        return ResponseEntity.ok(result);
    }

    /**
     * Kiểm tra trạng thái thanh toán của một đơn hàng.
     */
    @GetMapping("/status/{orderId}")
    public ResponseEntity<?> getPaymentStatus(@PathVariable("orderId") String orderId) {
        Order order = orderRepository.findByOrderId(orderId);
        if (order == null) {
            Map<String, String> err = new HashMap<>();
            err.put("error", "Không tìm thấy đơn hàng: " + orderId);
            return ResponseEntity.status(404).body(err);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("orderId", order.getOrderId());
        result.put("amount", order.getAmount());
        result.put("status", order.getStatus()); // 0=Pending, 1=Success, -1=Failed
        result.put("createdDate", order.getCreatedDate());
        return ResponseEntity.ok(result);
    }
}