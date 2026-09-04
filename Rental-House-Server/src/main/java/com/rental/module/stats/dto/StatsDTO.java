package com.rental.module.stats.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class StatsDTO {
    private RoomStats roomStats;
    private IncomeStats incomeStats;
    private List<Map<String,Object>> monthlyIncome;
    private List<Map<String,Object>> overdueRanking;
    private List<Map<String,Object>> contractExpiry;
    private List<Map<String,Object>> buildingVacancy;

    public RoomStats getRoomStats() { return roomStats; } public void setRoomStats(RoomStats v) { this.roomStats = v; }
    public IncomeStats getIncomeStats() { return incomeStats; } public void setIncomeStats(IncomeStats v) { this.incomeStats = v; }
    public List<Map<String,Object>> getMonthlyIncome() { return monthlyIncome; } public void setMonthlyIncome(List<Map<String,Object>> v) { this.monthlyIncome = v; }
    public List<Map<String,Object>> getOverdueRanking() { return overdueRanking; } public void setOverdueRanking(List<Map<String,Object>> v) { this.overdueRanking = v; }
    public List<Map<String,Object>> getContractExpiry() { return contractExpiry; } public void setContractExpiry(List<Map<String,Object>> v) { this.contractExpiry = v; }
    public List<Map<String,Object>> getBuildingVacancy() { return buildingVacancy; } public void setBuildingVacancy(List<Map<String,Object>> v) { this.buildingVacancy = v; }

    public static class RoomStats {
        private long total; private long rented; private long vacant; private long cleaning; private long repair;
        private double vacancyRate;
        public long getTotal() { return total; } public void setTotal(long v) { this.total = v; }
        public long getRented() { return rented; } public void setRented(long v) { this.rented = v; }
        public long getVacant() { return vacant; } public void setVacant(long v) { this.vacant = v; }
        public long getCleaning() { return cleaning; } public void setCleaning(long v) { this.cleaning = v; }
        public long getRepair() { return repair; } public void setRepair(long v) { this.repair = v; }
        public double getVacancyRate() { return vacancyRate; } public void setVacancyRate(double v) { this.vacancyRate = v; }
    }
    public static class IncomeStats {
        private BigDecimal totalIncome; private BigDecimal thisMonth; private BigDecimal lastMonth;
        public BigDecimal getTotalIncome() { return totalIncome; } public void setTotalIncome(BigDecimal v) { this.totalIncome = v; }
        public BigDecimal getThisMonth() { return thisMonth; } public void setThisMonth(BigDecimal v) { this.thisMonth = v; }
        public BigDecimal getLastMonth() { return lastMonth; } public void setLastMonth(BigDecimal v) { this.lastMonth = v; }
    }
}