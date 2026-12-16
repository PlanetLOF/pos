package org.knnk.pos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.knnk.pos.accounting.repo.JournalEntryRepository;
import org.knnk.pos.catalog.dto.CatalogDtos.CreateProductRequest;
import org.knnk.pos.catalog.dto.CatalogDtos.CreateVariantRequest;
import org.knnk.pos.catalog.service.CatalogService;
import org.knnk.pos.common.events.DomainEventDispatcher;
import org.knnk.pos.inventory.dto.InventoryDtos.AdjustStockRequest;
import org.knnk.pos.inventory.repo.StockLevelRepository;
import org.knnk.pos.inventory.service.InventoryService;
import org.knnk.pos.loyalty.dto.LoyaltyDtos.CreateCustomerRequest;
import org.knnk.pos.loyalty.repo.LoyaltyAccountRepository;
import org.knnk.pos.loyalty.service.LoyaltyService;
import org.knnk.pos.sales.dto.SalesDtos.AddLineRequest;
import org.knnk.pos.sales.dto.SalesDtos.CompleteSaleRequest;
import org.knnk.pos.sales.dto.SalesDtos.CreateSaleRequest;
import org.knnk.pos.sales.dto.SalesDtos.PaymentRequest;
import org.knnk.pos.sales.service.SalesService;
import org.knnk.pos.store.dto.EmployeeDtos.CreateEmployeeRequest;
import org.knnk.pos.store.dto.RegisterDtos.CreateRegisterRequest;
import org.knnk.pos.store.dto.ShiftDtos.CloseShiftRequest;
import org.knnk.pos.store.dto.ShiftDtos.OpenShiftRequest;
import org.knnk.pos.store.dto.StoreDtos.CreateStoreRequest;
import org.knnk.pos.store.service.ShiftService;
import org.knnk.pos.store.service.StoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * End-to-end test over real Postgres: sale completion must decrement stock,
 * post to the ledger and award loyalty points through the outbox, and the
 * shift must reconcile the cash drawer. Skipped automatically without Docker.
 */
@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
class PosIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16");

    @Autowired
    StoreService storeService;
    @Autowired
    ShiftService shiftService;
    @Autowired
    CatalogService catalogService;
    @Autowired
    InventoryService inventoryService;
    @Autowired
    LoyaltyService loyaltyService;
    @Autowired
    SalesService salesService;
    @Autowired
    DomainEventDispatcher dispatcher;
    @Autowired
    StockLevelRepository stockLevelRepository;
    @Autowired
    JournalEntryRepository journalEntryRepository;
    @Autowired
    LoyaltyAccountRepository loyaltyAccountRepository;

    @Test
    void saleCompletionUpdatesStockLedgerLoyaltyAndDrawer() {
        var store = storeService.createStore(new CreateStoreRequest("S1", "Main Store", null, "UTC"));
        var register = storeService.createRegister(new CreateRegisterRequest(store.id(), "R1", "Front register"));
        var employee = storeService
                .createEmployee(new CreateEmployeeRequest(store.id(), "Sam", "Cashier", "sam@example.com", "CASHIER"));
        var shift = shiftService
                .openShift(new OpenShiftRequest(store.id(), register.id(), employee.id(), new BigDecimal("100.00")));

        var product = catalogService.createProduct(new CreateProductRequest("SKU-1", "Widget", null));
        var variant = catalogService.createVariant(new CreateVariantRequest(product.id(), "Default",
                new BigDecimal("25.00"), "USD", null, new BigDecimal("15.00")));
        inventoryService.adjust(new AdjustStockRequest(store.id(), variant.id(), 10, "RECEIPT"));
        var customer = loyaltyService
                .createCustomer(new CreateCustomerRequest("Jane", "Doe", "jane@example.com", null));

        var sale = salesService.createSale(
                new CreateSaleRequest(store.id(), register.id(), employee.id(), customer.id(), shift.id(), "USD"),
                "create-1");
        var replay = salesService.createSale(
                new CreateSaleRequest(store.id(), register.id(), employee.id(), customer.id(), shift.id(), "USD"),
                "create-1");
        assertEquals(sale.id(), replay.id());

        salesService.addLine(sale.id(), new AddLineRequest(variant.id(), 2, new BigDecimal("25.00")));
        salesService.completeSale(sale.id(),
                new CompleteSaleRequest(List.of(new PaymentRequest("CASH", new BigDecimal("50.00"), "USD", null))),
                "complete-1");
        var replayComplete = salesService.completeSale(sale.id(), new CompleteSaleRequest(List.of()), "complete-1");
        assertEquals("COMPLETED", replayComplete.status());

        var level = stockLevelRepository.findByStoreIdAndVariantId(store.id(), variant.id()).orElseThrow();
        assertEquals(8, level.getOnHand());

        dispatcher.dispatchPending();

        assertFalse(journalEntryRepository.findByStoreId(store.id(), PageRequest.of(0, 10)).getContent().isEmpty());
        var account = loyaltyAccountRepository.findByCustomerId(customer.id()).orElseThrow();
        assertEquals(50, account.getPoints());

        var closed = shiftService.closeShift(shift.id(), new CloseShiftRequest(new BigDecimal("150.00")));
        assertEquals(new BigDecimal("150.00"), closed.expectedCash());
        assertEquals(0, closed.variance().compareTo(BigDecimal.ZERO));
        assertEquals(new BigDecimal("50.00"), closed.cashSales());
        assertEquals(1, closed.saleCount());
    }

    @Test
    void cardPaymentIsCapturedThroughGateway() {
        var store = storeService.createStore(new CreateStoreRequest("S2", "Second Store", null, "UTC"));
        var product = catalogService.createProduct(new CreateProductRequest("SKU-2", "Card Widget", null));
        var variant = catalogService.createVariant(new CreateVariantRequest(product.id(), "Default",
                new BigDecimal("10.00"), "USD", null, new BigDecimal("4.00")));
        inventoryService.adjust(new AdjustStockRequest(store.id(), variant.id(), 3, "RECEIPT"));

        var sale = salesService.createSale(new CreateSaleRequest(store.id(), null, null, null, null, "USD"),
                "create-card-1");
        salesService.addLine(sale.id(), new AddLineRequest(variant.id(), 1, new BigDecimal("10.00")));
        var completed = salesService.completeSale(sale.id(),
                new CompleteSaleRequest(List.of(new PaymentRequest("CARD", new BigDecimal("10.00"), "USD", null))),
                "complete-card-1");

        assertEquals("CAPTURED", completed.payments().get(0).status());
        assertTrue(completed.payments().get(0).providerReference().startsWith("MOCK-"));
    }
}
