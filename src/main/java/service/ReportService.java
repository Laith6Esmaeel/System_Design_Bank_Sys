package service;

import model.transaction.Transaction;
import model.transaction.Deposit;
import model.transaction.Withdraw;

import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class ReportService {

    public String generateDailyReport(List<Transaction> transactions) {
        return generateReport(transactions, "DAILY");
    }

    public String generateMonthlyReport(List<Transaction> transactions) {
        return generateReport(transactions, "MONTHLY");
    }

    private String generateReport(List<Transaction> transactions, String type) {
        StringBuilder sb = new StringBuilder();
        double totalDeposits = 0;
        double totalWithdrawals = 0;
        int count = 0;

        String dateStr = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        sb.append("=========================================\n");
        sb.append("🏦 BANKING SYSTEM - ").append(type).append(" REPORT\n");
        sb.append("📅 Date Generated: ").append(dateStr).append("\n");
        sb.append("=========================================\n\n");
        sb.append(String.format("%-10s %-15s %-10s %s\n", "TIME", "TYPE", "AMOUNT", "ID"));
        sb.append("-------------------------------------------------------------\n");

        Calendar currentCal = Calendar.getInstance();

        for (Transaction tx : transactions) {
            Calendar txCal = Calendar.getInstance();
            txCal.setTime(tx.getTimestamp());

            boolean include = false;

            if (type.equals("DAILY")) {
                include = (currentCal.get(Calendar.DAY_OF_YEAR) == txCal.get(Calendar.DAY_OF_YEAR)) &&
                        (currentCal.get(Calendar.YEAR) == txCal.get(Calendar.YEAR));
            } else {
                include = (currentCal.get(Calendar.MONTH) == txCal.get(Calendar.MONTH)) &&
                        (currentCal.get(Calendar.YEAR) == txCal.get(Calendar.YEAR));
            }

            if (include) {
                count++;
                String time = new SimpleDateFormat("HH:mm:ss").format(tx.getTimestamp());
                String txType = tx.getClass().getSimpleName();

                sb.append(String.format("%-10s %-15s $%-9.2f %s\n",
                        time, txType, tx.getAmount(), tx.getTransactionId().substring(0, 6)));

                if (tx instanceof Deposit) {
                    totalDeposits += tx.getAmount();
                } else {
                    totalWithdrawals += tx.getAmount();
                }
            }
        }

        sb.append("\n-------------------------------------------------------------\n");
        sb.append("📊 SUMMARY STATISTICS:\n");
        sb.append("   • Total Transactions: ").append(count).append("\n");
        sb.append("   • Total Inflow (Deposits):  $").append(String.format("%.2f", totalDeposits)).append("\n");
        sb.append("   • Total Outflow (Withdraws): $").append(String.format("%.2f", totalWithdrawals)).append("\n");
        sb.append("   • NET FLOW:                  $").append(String.format("%.2f", (totalDeposits - totalWithdrawals))).append("\n");
        sb.append("=========================================\n");

        saveToFile(sb.toString(), type + "_REPORT_" + dateStr + ".txt");

        return sb.toString();
    }

    private void saveToFile(String content, String fileName) {
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write(content);
            System.out.println("✅ Report saved to project folder: " + fileName);
        } catch (IOException e) {
            System.err.println("❌ Error saving report: " + e.getMessage());
        }
    }
}