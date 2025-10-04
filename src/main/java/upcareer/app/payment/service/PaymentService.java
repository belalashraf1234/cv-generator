package upcareer.app.payment.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import upcareer.app.payment.model.Payment;
import upcareer.app.payment.model.Product;
import upcareer.app.model.User;
import upcareer.app.payment.repository.PaymentRepository;
import upcareer.app.payment.repository.ProductRepository;
import upcareer.app.payment.request.PaymentRequest.Item;
import upcareer.app.payment.request.PaymentRequest.PaymentRequest;
import upcareer.app.repository.UserRepository;

@Service
@Transactional
public class PaymentService {
    private static final String PAYMENT_URL = "https://accept.paymob.com/v1/intention/";

    @Value("${paymob.secret-key}")
    private String SECRET_KEY;

    @Value("${paymob.public-key}")
    private String PUBLIC_KEY;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    public ResponseEntity<?> sendPaymentRequest(String userId, PaymentRequest paymentRequest) {
        Payment payment = createPayment(userId, paymentRequest);

        if (paymentRequest.getPromotionCode() != null && paymentRequest.getPromotionCode().equals("FREEPASSCV000")) {
            payment.setPaymentStatus("SUCCESS");
            payment.setTransactionId(UUID.randomUUID().toString());
            payment.setPaymentKey(UUID.randomUUID().toString());
            paymentRepository.save(payment);
            return ResponseEntity.ok("Payment successful with free pass");
        }

        if (paymentRequest.getAmount() <= 0) {
            return ResponseEntity.badRequest().body("Payment amount must be greater than zero");
        }

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Token " + SECRET_KEY);
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);

        try {
            String jsonRequest = mapper.writeValueAsString(paymentRequest);
            System.out.println("Request Payload: " + jsonRequest);

            HttpEntity<String> entity = new HttpEntity<>(jsonRequest, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    PAYMENT_URL,
                    HttpMethod.POST,
                    entity,
                    String.class);

            if ((response.getStatusCode() == HttpStatus.OK || response.getStatusCode() == HttpStatus.CREATED)) {
                System.out.println("Response: " + response.getBody());
                JsonNode responseJson = mapper.readTree(response.getBody());
                payment.setTransactionId(responseJson.get("intention_order_id").asText());
                payment.setPaymentKey(responseJson.get("client_secret").asText());
                payment.setPaymentStatus(responseJson.get("status").asText());
                paymentRepository.save(payment);

                String paymentChechoutUrl = "https://accept.paymob.com/unifiedcheckout/?publicKey=" + PUBLIC_KEY
                        + "&clientSecret=" + responseJson.get("client_secret").asText();
                return ResponseEntity.ok(paymentChechoutUrl);
            } else {
                throw new RuntimeException("Request failed with status: " + response.getStatusCode() +
                        " and response: " + response.getBody());
            }

        } catch (Exception e) {
            throw new RuntimeException("Error while processing the payment request: " + e.getMessage(), e);
        }
    }


    public ResponseEntity<List<Payment>> getPayments() {
        return ResponseEntity.ok(paymentRepository.findAll());
    }

    public void processPaymentCallback(Map<String, Object> payload) {
        System.out.println("Processing payment callback: " + payload);
    
        try {
            if (payload == null || payload.isEmpty()) {
                throw new IllegalArgumentException("Payload cannot be null or empty");
            }

            if (!"TRANSACTION".equals(payload.get("type"))) {
                throw new IllegalArgumentException("Invalid payload type");
            }
    
            Object transactionObj = payload.get("obj");
            if (!(transactionObj instanceof Map)) {
                throw new IllegalArgumentException("Transaction object is missing or is not a valid map");
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> transaction = (Map<String, Object>) transactionObj;
            if (transaction.isEmpty()) {
                throw new IllegalArgumentException("Transaction object cannot be empty");
            }
    
            @SuppressWarnings("unchecked")
            Map<String, Object> order = (Map<String, Object>) transaction.get("order");
            if (order == null || order.isEmpty()) {
                throw new IllegalArgumentException("Order data is missing or invalid");
            }
    
            Object orderIdObj = order.get("id");
            if (orderIdObj == null) {
                throw new IllegalArgumentException("Order ID is missing");
            }
            String transactionId = String.valueOf(orderIdObj);

            if (transactionId == null || transactionId.isEmpty()) {
                throw new IllegalArgumentException("Transaction id is missing");
            }
            
            Boolean success = (Boolean) transaction.get("success");
            if (success == null) {
                throw new IllegalArgumentException("Transaction success status is missing");
            }
    
            Integer amountCents = (Integer) transaction.get("amount_cents");
            if (amountCents == null) {
                throw new IllegalArgumentException("Transaction amount is missing");
            }
    
            String currency = (String) transaction.get("currency");
            if (currency == null || currency.isEmpty()) {
                throw new IllegalArgumentException("Transaction currency is missing");
            }
    
            @SuppressWarnings("unchecked")
            Map<String, Object> sourceData = (Map<String, Object>) transaction.get("source_data");
            if (sourceData == null || sourceData.isEmpty()) {
                throw new IllegalArgumentException("Source data is missing");
            }
    
            String paymentMethod = (String) sourceData.get("type");
            if (paymentMethod == null || paymentMethod.isEmpty()) {
                throw new IllegalArgumentException("Payment method type is missing");
            }
    
            boolean errorOccurred = transaction.containsKey("error_occured") && Boolean.TRUE.equals(transaction.get("error_occured"));
    
            // Process and save payment
            Optional<Payment> existingPaymentOpt = paymentRepository.findByTransactionId(transactionId);
            Payment payment = existingPaymentOpt.orElse(new Payment());
    
            payment.setTransactionId(transactionId);
            payment.setPaymentStatus(success ? "SUCCESS" : "FAILED");
            payment.setPaymentMethod(paymentMethod);
            payment.setPaymentAmount(amountCents);
            payment.setPaymentCurrency(currency);
            payment.setPaymentUpdatedAt(LocalDateTime.now());
            payment.setPaymentError(errorOccurred ? "Error occurred during transaction" : null);
    
            paymentRepository.save(payment);
    
            System.out.println("Payment processed successfully: " + transactionId);
    
        } catch (IllegalArgumentException e) {
            System.err.println("Validation error: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            System.err.println("Unexpected error while processing payment callback: " + e.getMessage());
            throw new RuntimeException("Failed to handle payment callback", e);
        }
    }    

    public ResponseEntity<List<Product>> setProducts(Iterable<Product> products) {
        productRepository.deleteAll();
        List<Product> existingProducts = StreamSupport.stream(products.spliterator(), false)
                .map(product -> productRepository.findByName(product.getName()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());

        if (!existingProducts.isEmpty()) {
            return ResponseEntity.badRequest().body(existingProducts);
        } else {
            return ResponseEntity.ok(productRepository.saveAll(products));
        }  
    }

    public ResponseEntity<Product> getProduct(String productKey) {
        Optional<Product> productOpt = productRepository.findAllByName(productKey).stream().findFirst();
        if (productOpt.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(productOpt.get());
    }

    public ResponseEntity<Boolean> checkProductStatus(String userId, String productKey) {
        List<Product> products = productRepository.findAllByName(productKey);
        if (products.isEmpty()) {
            return ResponseEntity.ok().body(false);
        }

        User user = userRepository.findById(UUID.fromString(userId))
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
            
        return ResponseEntity.ok(user.getPaymentUser().getPayments().stream()
                .anyMatch(payment -> payment.getPaymentItems().stream()
                        .anyMatch(product -> productKey.equals(product.getName()) && "SUCCESS".equals(payment.getPaymentStatus()))));
    }
    
    public ResponseEntity<Iterable<Product>> getProducts() {
        return ResponseEntity.ok(productRepository.findProductsNotLinkedToPayment());
    }

    public ResponseEntity<String> getTransactionStatus(String transactionId, String userId) {
        Optional<Payment> paymentOpt = paymentRepository.findByTransactionId(transactionId);
        if (paymentOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Payment not found with transaction id: " + transactionId);
        }

        Optional<User> userOpt = userRepository.findById(UUID.fromString(userId));
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("User not found with id: " + userId);
        }

        User user = userOpt.get();
        if (user.getPaymentUser().getPayments().stream().noneMatch(p -> transactionId.equals(p.getTransactionId()))) {
            return ResponseEntity.badRequest().body("Payment not found for the user");
        }

        Payment payment = paymentOpt.get();
        return ResponseEntity.ok(payment.getPaymentStatus());
    }

    private Payment createPayment(String userId, PaymentRequest paymentRequest) {
        User user = userRepository.findById(UUID.fromString(userId))
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        Payment payment = new Payment();
        payment.setUserId(userId);
        payment.setPaymentAmount(paymentRequest.getAmount());
        payment.setPaymentCurrency(paymentRequest.getCurrency());
        payment.setPaymentStatus("CREATED");
        payment.setPromotionUsed(paymentRequest.getPromotionCode());
        payment.setPaymentMethod(paymentRequest.getPaymentMethods().toString());
        payment.setPaymentItems(getPaymentItems(paymentRequest.getItems()));

        user.getPaymentUser().getPayments().add(payment);
        return paymentRepository.save(payment);
    }

    private List<Product> getPaymentItems(List<Item> items) {
        return items.stream()
                .map(item -> {
                    Product product = new Product();
                    product.setName(item.getName());
                    product.setAmount(item.getAmount());
                    product.setDescription(item.getDescription());
                    return productRepository.save(product);
                })
                .collect(Collectors.toList());
    }
}
