package app.service;

import model.account.Account;
import model.observer.NotificationService;
import model.transaction.Deposit;
import model.transaction.Transaction;
import model.transaction.Withdraw;
import model.user.Role;
import model.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import service.BankService;
import service.ReportService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class BankServiceTest {

    @Mock
    private NotificationService mockNotificationService;

    @Mock
    private ReportService mockReportService;

    private BankService bankService;

    private User testUser;
    private Account testAccount;

    @BeforeEach
    void setUp() {
        bankService = new BankService(mockNotificationService, mockReportService);

        testUser = new User("test", "123", Role.CUSTOMER);
        testAccount = bankService.createAccount(testUser, "SAVINGS", "ACC123", 1000.0);
    }


    @Test
    @DisplayName("1. Should execute small deposit successfully and notify")
    void testSmallDeposit() {
        Transaction tx = new Deposit(testAccount, 200.0);
        String result = bankService.requestTransaction(tx);

        assertEquals(1200.0, testAccount.getBalance());
        assertTrue(result.contains("Successful"));
        verify(mockNotificationService, times(1)).update(contains("Deposit"));
    }

    @Test
    @DisplayName("2. Should execute small withdrawal successfully")
    void testSmallWithdrawal() {
        Transaction tx = new Withdraw(testAccount, 200.0);
        String result = bankService.requestTransaction(tx);

        assertEquals(800.0, testAccount.getBalance());
        assertTrue(result.contains("Auto-Approved"));
    }

    // --- Chain of Responsibility Tests ---

    @Test
    @DisplayName("3. Should route medium withdrawal to Teller")
    void testMediumWithdrawalForTeller() {
        // Amount > 5000 (Auto), but <= 10000 (Teller)
        Transaction tx = new Withdraw(testAccount, 500);
        String result = bankService.requestTransaction(tx);

        assertEquals(500, testAccount.getBalance()); // 10000 - 7000
    }

    @Test
    @DisplayName("4. Should route high-value withdrawal to Manager (Pending)")
    void testHighValueWithdrawalForManager() {
        Transaction tx = new Withdraw(testAccount, 50000.0);
        String result = bankService.requestTransaction(tx);

        assertEquals(1000.0, testAccount.getBalance()); // Balance should NOT change
        assertTrue(result.contains("Pending Manager Approval"));
        assertEquals(1, bankService.getPendingTransactions().size());
        verify(mockNotificationService, never()).update(anyString());
    }

    // --- Failure and Edge Case Tests ---



    @Test
    @DisplayName("6. Should prevent creating a second account for the same user")
    void testAccountCreationLimit() {
        // The first account was created in setUp()
        Exception exception = assertThrows(IllegalStateException.class, () -> {
            bankService.createAccount(testUser, "CURRENT", "ACC789", 100);
        });

        assertTrue(exception.getMessage().contains("User already has an account"));
    }

    @Test
    @DisplayName("7. Should throw exception for creating a duplicate Account ID")
    void testDuplicateAccountIdCreation() {
        User anotherUser = new User("another", "123", Role.CUSTOMER);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            bankService.createAccount(anotherUser, "SAVINGS", "ACC123", 500.0); // Duplicate ID
        });

        assertTrue(exception.getMessage().contains("Account ID already exists"));
    }

    // --- Undo Functionality Tests ---

    @Test
    @DisplayName("8. Should successfully undo a deposit")
    void testUndoDeposit() {
        Transaction tx = new Deposit(testAccount, 500.0);
        bankService.requestTransaction(tx);
        assertEquals(1500.0, testAccount.getBalance());

        String result = bankService.undoTransaction(tx.getTransactionId());

        assertEquals("✅ Success: Transaction reversed.", result);
        assertEquals(1000.0, testAccount.getBalance());
        assertTrue(tx.isReversed());
    }

    @Test
    @DisplayName("9. Should prevent undoing a transaction twice")
    void testUndoReversedTransaction() {
        Transaction tx = new Withdraw(testAccount, 100.0);
        bankService.requestTransaction(tx); // balance = 900
        bankService.undoTransaction(tx.getTransactionId());

        String result = bankService.undoTransaction(tx.getTransactionId());

        assertEquals("❌ Error: Transaction already reversed!", result);
        assertEquals(1000.0, testAccount.getBalance());
    }

    @Test
    @DisplayName("10. Should return error for non-existent transaction ID on undo")
    void testUndoNonExistentTransaction() {
        String fakeId = "FAKE-ID-123";
        String result = bankService.undoTransaction(fakeId);

        assertEquals("❌ Error: Transaction ID not found.", result);
    }

    // --- Report Generation Test with Mocking ---

    @Test
    @DisplayName("11. Should generate daily report by calling ReportService")
    void testGenerateDailyReport() {
        when(mockReportService.generateDailyReport(anyList())).thenReturn("Mocked Daily Report Content");

        String report = bankService.generateReport("DAILY");

        assertEquals("Mocked Daily Report Content", report);

        verify(mockReportService, times(1)).generateDailyReport(anyList());
        verify(mockReportService, never()).generateMonthlyReport(anyList());
    }
}