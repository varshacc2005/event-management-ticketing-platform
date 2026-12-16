package com.varsha.eventmanagementticketingplatform.learning;

import com.varsha.eventmanagementticketingplatform.learning.corejava.CoreJavaDemo;
import com.varsha.eventmanagementticketingplatform.learning.corejava.CoreJavaDemo.*;
import com.varsha.eventmanagementticketingplatform.learning.modernjava.ModernJavaDemo;
import com.varsha.eventmanagementticketingplatform.learning.modernjava.ModernJavaDemo.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class HclModulesJavaTests {

    @Test
    void module1CoreJavaConceptsWorkCorrectly() throws Exception {
        PricingPolicy standard = new StandardPricingPolicy();
        PricingPolicy earlyBird = new EarlyBirdPricingPolicy(new BigDecimal("0.10"));

        assertEquals(new BigDecimal("200.00"), standard.calculatePrice(new BigDecimal("100.00"), 2));
        assertEquals(new BigDecimal("180.0000"), earlyBird.calculatePrice(new BigDecimal("100.00"), 2));
        assertThrows(InvalidTicketOperationException.class,
                () -> standard.calculatePrice(new BigDecimal("-1.00"), 1));

        String exported = CoreJavaDemo.exportTicketCodes(List.of("TKT-1", "TKT-2"));
        assertTrue(exported.contains("TKT-1"));

        List<TicketRankItem> items = new ArrayList<>(List.of(
                new TicketRankItem("VIP", new BigDecimal("200")),
                new TicketRankItem("General", new BigDecimal("50"))
        ));
        Collections.sort(items);
        assertEquals("General", items.get(0).getCategoryName());
        items.sort(CoreJavaDemo.BY_NAME_ASC.reversed());
        assertEquals("VIP", items.get(0).getCategoryName());

        Map<String, Object> coll = CoreJavaDemo.demonstrateCollections();
        assertEquals("EARLY_BIRD", coll.get("linkedListFirst"));
        assertEquals(2, coll.get("uniqueTagCount"));
        assertEquals("GENERAL", coll.get("treeMapFirstKey"));
        assertEquals("TKT-101", coll.get("polledTicket"));

        NumericBox<Integer> box = new NumericBox<>(42);
        assertEquals(42.0, box.asDouble());
        assertEquals(15.5, CoreJavaDemo.sumNumbers(List.of(10, 5.5)));

        List<Number> target = new ArrayList<>();
        CoreJavaDemo.addDefaultIds(target);
        assertEquals(List.of(101, 102), target);

        assertEquals(8500, CoreJavaDemo.calculateDiscountedCents(100.0, 15));
        assertEquals("LIMITED", CoreJavaDemo.classifyCapacity(5));
    }

    @Test
    void module2ModernJavaConceptsWorkCorrectly() throws Exception {
        TicketFormatter formatter = (code, price) -> code + ":$" + price;
        assertEquals("TKT-9:$50", formatter.format("TKT-9", BigDecimal.valueOf(50)));

        PaymentOutcome ok = new ApprovedOutcome("TXN-1", new BigDecimal("99.00"));
        PaymentOutcome fail = new DeclinedOutcome("Insufficient funds");
        assertEquals("Approved TXN-1 for $99.00", ModernJavaDemo.describeOutcome(ok));
        assertEquals("Declined: Insufficient funds", ModernJavaDemo.describeOutcome(fail));

        assertEquals("READY", ModernJavaDemo.statusBadge("CONFIRMED"));
        assertEquals("CLOSED", ModernJavaDemo.statusBadge("CANCELLED"));

        var partitioned = ModernJavaDemo.partitionHighValueCategories(
                Map.of(" vip ", new BigDecimal("150"), "std", new BigDecimal("40")),
                new BigDecimal("100"));
        assertEquals(List.of("VIP"), partitioned.get(true));
        assertEquals(List.of("STD"), partitioned.get(false));

        List<String> collected = new ArrayList<>();
        ModernJavaDemo.applyToEach(List.of("A", "B"), collected::add, () -> "ID-");
        assertEquals(List.of("ID-A", "ID-B"), collected);

        assertEquals(15L, ModernJavaDemo.parallelSumOfSoldTickets(List.of(4, 5, 6)));
        assertTrue(ModernJavaDemo.normalizeVenue("  Main Hall ").isPresent());
        assertTrue(ModernJavaDemo.normalizeVenue("   ").isEmpty());

        String textBlock = """
                Line 1
                
                Line 2
                """;
        assertEquals(List.of("Line 1", "Line 2"), ModernJavaDemo.parseMultilineNotes(textBlock));

        assertEquals(3, ModernJavaDemo.hoursBetween(
                LocalDateTime.of(2027, 1, 1, 10, 0),
                LocalDateTime.of(2027, 1, 1, 13, 0)));
        assertEquals(5, ModernJavaDemo.daysBetween(
                LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 6)));

        assertEquals("Events=3, Revenue=500.00",
                ModernJavaDemo.fetchCombinedReportWithFutures(3, new BigDecimal("500.00")));
    }
}
