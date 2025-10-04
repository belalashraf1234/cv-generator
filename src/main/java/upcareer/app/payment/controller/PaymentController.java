package upcareer.app.payment.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import upcareer.app.payment.model.Payment;
import upcareer.app.payment.model.Product;
import upcareer.app.payment.request.PaymentRequest.PaymentRequest;
import upcareer.app.payment.service.PaymentService;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {
    @Autowired
    private PaymentService paymentService;

    @PostMapping("/{userId}/sendPaymentRequest")
    public ResponseEntity<?> sendPaymentRequest(@PathVariable("userId") String userId,
            @RequestBody PaymentRequest paymentRequest) {
        try {
            return paymentService.sendPaymentRequest(userId, paymentRequest);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/callback")
    public void callback(@RequestBody Map<String, Object> payload) {
        try {
            paymentService.processPaymentCallback(payload);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @GetMapping("/{userId}/getTransactionStatus/{transactionId}")
    public ResponseEntity<String> getTransactionStatus(@PathVariable("transactionId") String transactionId,
            @PathVariable("userId") String userId) {
        try {
            return paymentService.getTransactionStatus(transactionId, userId);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/{userId}/checkProductStatus")
    public ResponseEntity<Boolean> checkProductStatus(@PathVariable("userId") String userId, @RequestBody String productName) {
        try {
            return paymentService.checkProductStatus(userId, productName);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/setProducts")
    public ResponseEntity<List<Product>> setProducts(@RequestBody Iterable<Product> products) {
        try {
            return paymentService.setProducts(products);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/getProduct/{productKey}")
    public ResponseEntity<Product> getProduct(@PathVariable("productKey") String productKey) {
        try {
            return paymentService.getProduct(productKey);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/getPayments")
    public ResponseEntity<List<Payment>> getPayments() {
        try {
            return paymentService.getPayments();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    
    @GetMapping("/getProducts")
    public ResponseEntity<Iterable<Product>> getProducts() {
        try {
            return paymentService.getProducts();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
