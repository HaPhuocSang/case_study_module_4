package com.example.project_web_real_estate.service.statistical;

import com.example.project_web_real_estate.dto.StatisticalDto;
import com.example.project_web_real_estate.dto.StatisticalRowDto;
import com.example.project_web_real_estate.entity.Transaction;
import com.example.project_web_real_estate.repository.IStatisticalRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

@Service
public class StatisticalService implements IStatisticalService {
    private static final String SUCCESS = "SUCCESS";
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private final IStatisticalRepository statisticalRepository;
    private final int startYear;

    public StatisticalService(IStatisticalRepository statisticalRepository,@Value("${app.statistical.start-year:2025}") Integer startYear) {
        this.statisticalRepository = statisticalRepository;
        this.startYear = startYear;
    }

    @Override
    public StatisticalDto getStatistical(Integer year, Integer month) {
        LocalDate today = LocalDate.now();
        int selectedYear;
        Integer selectedMonth;
        if (year == null) {
            selectedYear = today.getYear();
            selectedMonth = today.getMonthValue();
        } else {
            if (year < firstYear() || year > today.getYear()) {
                throw new IllegalArgumentException("Năm không hợp lệ!");
            }
            if (month != null && (month < 1 || month > 12)) {
                throw new IllegalArgumentException("Tháng không hợp lệ!");
            }
            selectedYear = year;
            selectedMonth = month;
        }
        LocalDateTime start = LocalDate.of(selectedYear, 1, 1).atStartOfDay();
        List<Transaction> yearTransactions = statisticalRepository.findByStatusAndCompletedBetween(SUCCESS, start, start.plusYears(1));
        return calculate(selectedYear, selectedMonth, yearTransactions);
    }

    @Override
    public List<Integer> getYearOptions() {
        int currentYear = LocalDate.now().getYear();
        return IntStream.rangeClosed(startYear, currentYear).boxed().sorted(Comparator.reverseOrder()).toList();
    }

    private int firstYear() {
        return Math.min(startYear, LocalDate.now().getYear());
    }

    public static StatisticalDto calculate(int year, Integer month, List<Transaction> yearTransactions) {
        long[] perMonth = new long[12];
        for (Transaction t : yearTransactions) {
            perMonth[t.getCompletedAt().getMonthValue() - 1]++;
        }
        List<Transaction> selected = yearTransactions.stream().filter(t -> month == null || t.getCompletedAt().getMonthValue() == month).toList();
        BigDecimal totalDeal = BigDecimal.ZERO;
        BigDecimal totalIncome = BigDecimal.ZERO;
        List<StatisticalRowDto> rows = new ArrayList<>();
        for (Transaction t : selected) {
            BigDecimal income = incomeOf(t);
            totalDeal = totalDeal.add(t.getDealValue());
            totalIncome = totalIncome.add(income);
            rows.add(new StatisticalRowDto(t.getCompletedAt().toLocalDate(), t.getRealEstate().getFullAddress(), roundMoney(t.getDealValue()), t.getCommission(), roundMoney(income)));
        }
        List<Long> monthlyCounts = Arrays.stream(perMonth).boxed().toList();
        return new StatisticalDto(year, month, selected.size(), roundMoney(totalDeal), roundMoney(totalIncome), rows, monthlyCounts);
    }

    private static BigDecimal incomeOf(Transaction t) {
        return t.getDealValue().multiply(t.getCommission()).divide(HUNDRED);
    }

    private static BigDecimal roundMoney(BigDecimal money) {
        return money.setScale(2, RoundingMode.HALF_UP);
    }
}
