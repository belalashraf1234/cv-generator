package upcareer.app.payment.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import upcareer.app.payment.model.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {
    Optional<Product> findByName(String name);

    List<Product> findAllByName(String name);

    Product findByAmount(int amount);
    
    List<Product> findAllByAmount(int amount);

    @Query("SELECT p FROM Product p WHERE p.id NOT IN (SELECT pi.id FROM Payment pay JOIN pay.paymentItems pi)")
    List<Product> findProductsNotLinkedToPayment();
}
