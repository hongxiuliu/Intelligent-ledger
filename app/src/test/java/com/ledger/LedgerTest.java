package com.ledger;


import org.junit.Before;
import org.junit.Test;
import java.util.Calendar;
import java.util.Date;
import java.util.UUID;

import static org.junit.Assert.*;

import com.ledger.model.Bill;
import com.ledger.model.Ledger;
import com.ledger.utils.BillType;
import com.ledger.utils.Period;

// 🛑 请确保引入了正确的类 (如果报红，请按 Alt+Enter 自动导入)
// import com.example.yourapp.model.Bill;
// import com.example.yourapp.model.BillType;
// import com.example.yourapp.model.Period;
// import com.example.yourapp.model.Ledger;

public class LedgerTest {

    private Ledger ledger;
    private Date fixedDate; // 测试基准时间：2023-06-15

    @Before
    public void setUp() {
        // 设定一个固定的“今天”，确保测试永远稳定
        fixedDate = createDate(2023, 6, 15);

        // 初始化账本
        ledger = new Ledger("L001", "User001", "测试账本", fixedDate);
    }

    // ==========================================
    // 1. 测试增删功能
    // ==========================================

    @Test
    public void testAddBill() {
        Bill bill = createBill(100, BillType.EXPENSE, fixedDate);
        ledger.addBill(bill);

        assertEquals("添加后账单数量应为1", 1, ledger.getBills().size());
        assertEquals("金额应一致", 100.0, ledger.getBills().get(0).getAmount(), 0.001);
    }

    @Test
    public void testRemoveBill_Existing() {
        Bill bill = createBill(100, BillType.EXPENSE, fixedDate);
        ledger.addBill(bill);

        // 删除该账单
        ledger.removeBill(bill.getBillId());

        assertEquals("删除后账单数量应为0", 0, ledger.getBills().size());
    }

    @Test
    public void testRemoveBill_NonExisting() {
        ledger.addBill(createBill(100, BillType.EXPENSE, fixedDate));

        // 删除一个不存在的 ID
        ledger.removeBill("wrong-id-123");

        assertEquals("删除不存在的ID不应影响列表", 1, ledger.getBills().size());
    }

    // ==========================================
    // 2. 测试统计逻辑 (覆盖 matchPeriod 和 getTotalSpending)
    // ==========================================

    @Test
    public void testTotalSpending_Daily_SameDay() {
        // 同一天支出 -> 应统计
        ledger.addBill(createBill(100, BillType.EXPENSE, createDate(2023, 6, 15)));

        double total = ledger.getTotalSpending(Period.DAILY, fixedDate);
        assertEquals(100.0, total, 0.001);
    }

    @Test
    public void testTotalSpending_Daily_DiffDay() {
        // 昨天支出 -> Daily不统计
        ledger.addBill(createBill(100, BillType.EXPENSE, createDate(2023, 6, 14)));

        double total = ledger.getTotalSpending(Period.DAILY, fixedDate);
        assertEquals(0.0, total, 0.001);
    }

    @Test
    public void testTotalSpending_Weekly_SameWeek() {
        // 本周一支出 (假设15号是周四) -> Weekly应统计
        ledger.addBill(createBill(200, BillType.EXPENSE, createDate(2023, 6, 12)));

        double total = ledger.getTotalSpending(Period.WEEKLY, fixedDate);
        assertEquals(200.0, total, 0.001);
    }

    @Test
    public void testTotalSpending_Monthly_DiffMonth() {
        // 上个月支出 -> Monthly不统计
        ledger.addBill(createBill(100, BillType.EXPENSE, createDate(2023, 5, 15)));

        double total = ledger.getTotalSpending(Period.MONTHLY, fixedDate);
        assertEquals(0.0, total, 0.001);
    }

    @Test
    public void testTotalSpending_Yearly_SameYear() {
        // 今年1月支出 -> Yearly应统计
        ledger.addBill(createBill(500, BillType.EXPENSE, createDate(2023, 1, 1)));

        double total = ledger.getTotalSpending(Period.YEARLY, fixedDate);
        assertEquals(500.0, total, 0.001);
    }

    @Test
    public void testTotalSpending_IgnoreIncome() {
        // 混合：一笔支出(100)，一笔收入(5000)
        ledger.addBill(createBill(100, BillType.EXPENSE, fixedDate));
        ledger.addBill(createBill(5000, BillType.INCOME, fixedDate));

        double total = ledger.getTotalSpending(Period.DAILY, fixedDate);
        // 只有支出应该被算进 totalSpending
        assertEquals("收入不应被计入花费", 100.0, total, 0.001);
    }

    @Test
    public void testTotalSpending_EmptyList() {
        assertEquals(0.0, ledger.getTotalSpending(Period.DAILY, fixedDate), 0.001);
    }

    // ==========================================
    // 3. 测试报表文本
    // ==========================================

    @Test
    public void testReport_Format() {
        ledger.addBill(createBill(100, BillType.INCOME, fixedDate));  // +100
        ledger.addBill(createBill(40, BillType.EXPENSE, fixedDate)); // -40

        String report = ledger.getReportAndChart();
        // 预期类似: "总收入: 100.0, 总支出: 40.0, 结余: 60.0"

        assertTrue("应包含收入信息", report.contains("总收入: 100.0"));
        assertTrue("应包含支出信息", report.contains("总支出: 40.0"));
        assertTrue("应包含结余信息", report.contains("结余: 60.0"));
    }

    // ==========================================
    // 辅助工具方法
    // ==========================================

    /**
     * 快速创建一个没有时分秒干扰的日期对象
     */
    private Date createDate(int year, int month, int day) {
        Calendar c = Calendar.getInstance();
        c.set(year, month - 1, day); // 注意：Calendar的月份是0-11
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTime();
    }

    /**
     * 根据你的构造函数快速创建 Bill 对象
     * Bill(billId, ownerId, ledgerId, type, amount, date, event)
     */
    private Bill createBill(double amount, BillType type, Date date) {
        return new Bill(
                UUID.randomUUID().toString(), // billId
                "u1",                         // ownerId
                "l1",                         // ledgerId
                type,                         // type
                amount,                       // amount
                date,                         // date
                "测试账单"                    // event
        );
    }
}