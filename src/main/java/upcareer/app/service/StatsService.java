package upcareer.app.service;

import java.util.function.Function;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import upcareer.app.model.Stats;
import upcareer.app.repository.StatsRepository;

@Service
public class StatsService {
    @Autowired
    private StatsRepository statsRepository;
    @PostConstruct
    public void initializeStats() {
        if (!statsRepository.existsSingletonStats()) {
            Stats stats = new Stats();
            statsRepository.save(stats);
            System.out.println("Initialized Stats table with default zero UUID row.");
        }
    }
    private int updateStat(Function<Stats, Integer> updater) {
        Stats stats = statsRepository.getSingletonStats();
        int result = updater.apply(stats);
        statsRepository.save(stats);
        return result;
    }

    private int getStatValue(Function<Stats, Integer> getter) {
        Stats stats = statsRepository.getSingletonStats();
        return getter.apply(stats);
    }

    public int incrementTotalCvCreated() {
        return updateStat(stats -> {
            stats.incrementTotalCvCreated();
            return stats.getTotalCvCreated();
        });
    }

    public int incrementTotalCvEvaluation() {
        return updateStat(stats -> {
            stats.incrementTotalCvEvaluation();
            return stats.getTotalCvEvaluation();
        });
    }

    public int incrementTotalLinkedinCreated() {
        return updateStat(stats -> {
            stats.incrementTotalLinkedinCreated();
            return stats.getTotalLinkedinCreated();
        });
    }

    public int incrementTotalLinkedinEvaluation() {
        return updateStat(stats -> {
            stats.incrementTotalLinkedinEvaluation();
            return stats.getTotalLinkedinEvaluation();
        });
    }

    public int getTotalCvCreated() {
        return getStatValue(Stats::getTotalCvCreated);
    }

    public int getTotalCvEvaluation() {
        return getStatValue(Stats::getTotalCvEvaluation);
    }

    public int getTotalLinkedinCreated() {
        return getStatValue(Stats::getTotalLinkedinCreated);
    }

    public int getTotalLinkedinEvaluation() {
        return getStatValue(Stats::getTotalLinkedinEvaluation);
    }
    public Stats getAllStats(){
        return statsRepository.getSingletonStats();
    }
}
