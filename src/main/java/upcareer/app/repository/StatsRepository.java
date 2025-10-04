package upcareer.app.repository;

import org.springframework.data.jpa.repository.Query;

import upcareer.app.model.Stats;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface StatsRepository extends JpaRepository<Stats, UUID> {

    @Query("SELECT s FROM Stats s")
    Stats getSingletonStats();
    @Query("SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END FROM Stats s")
    boolean existsSingletonStats();
}