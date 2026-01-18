package com.jhra.library.dtos.statistics;

public record AdminStatisticsDto(
    long totalBooks,
    long totalUsers,
    long totalBorrowRecords,
    long overdueBorrowRecords) {
}
