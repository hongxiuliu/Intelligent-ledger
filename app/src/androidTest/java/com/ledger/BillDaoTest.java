package com.ledger;


import android.content.Context;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.*;

import com.ledger.db.BillDao;
import com.ledger.model.Bill;
import com.ledger.utils.BillType;

// 🛑 引入你的实体类
// import com.example.yourapp.model.Bill;
// import com.example.yourapp.model.BillType;
// import com.example.yourapp.dao.BillDao;

@RunWith(AndroidJUnit4.class) // 表示这是一个运行在安卓设备上的集成测试
public class BillDaoTest {

    private BillDao billDao;
    private Context appContext;

    @Before
    public void setUp() {
        // 1. 获取真实的安卓 Context
        appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();

        // 2. 初始化 DAO
        billDao = new BillDao(appContext);

        // 3. 清库：为了保证测试纯净，每次开始前先清空数据库对应的表
        // 注意：这里可能会把你的测试机上的数据删掉，建议用模拟器测试
        appContext.deleteDatabase("你的数据库名.db"); // 如果不知道名字，可以查看 LedgerDatabaseHelper 里的 DATABASE_NAME
        // 或者简单点，我们只负责插入，不做硬性清空，通过唯一ID来区分
    }

    @After
    public void tearDown() {
        // 测试结束后清理资源
        // appContext.deleteDatabase("...");
    }

    @Test
    public void testInsertAndQueryBill() {
        // --- 1. 准备数据 ---
        String billId = UUID.randomUUID().toString();
        Bill newBill = new Bill(
                billId, "user1", "ledger1",
                BillType.EXPENSE, 99.9, new Date(), "集成测试账单"
        );

        // --- 2. 执行插入 (Integration Action) ---
        billDao.insertBill(newBill);

        // --- 3. 执行查询验证 ---
        List<Bill> bills = billDao.getAllBills();

        // 验证数据库里是否真的有数据了
        assertTrue("数据库不应为空", bills.size() > 0);

        // 验证刚才插进去的那条在不在
        boolean found = false;
        for (Bill b : bills) {
            if (b.getBillId().equals(billId)) {
                assertEquals("金额存取应一致", 99.9, b.getAmount(), 0.001);
                assertEquals("事件名存取应一致", "集成测试账单", b.getEvent());
                found = true;
                break;
            }
        }
        assertTrue("应该能找到刚才插入的账单", found);
    }

    @Test
    public void testUpdateBill() {
        // 1. 先插入
        String billId = UUID.randomUUID().toString();
        Bill bill = new Bill(billId, "u1", "l1", BillType.EXPENSE, 10.0, new Date(), "原标题");
        billDao.insertBill(bill);

        // 2. 修改对象
        // 注意：你的Bill类可能是immutable的，或者没有setter。
        // 这里假设我们创建一个ID一样的新对象来代表更新
        Bill updatedBill = new Bill(billId, "u1", "l1", BillType.EXPENSE, 200.0, new Date(), "新标题");

        // 3. 执行更新
        billDao.updateBill(updatedBill);

        // 4. 查出来验证
        // 这里测试 getBillById 功能 (如果你的 Dao 有这个方法的话，我看你代码里有)
        Bill result = billDao.getBillById(billId, "l1");

        assertNotNull("应该能查到账单", result);
        assertEquals("金额应更新为200", 200.0, result.getAmount(), 0.001);
        assertEquals("标题应更新", "新标题", result.getEvent());
    }

    @Test
    public void testDeleteBill() {
        // 1. 插入
        String billId = UUID.randomUUID().toString();
        Bill bill = new Bill(billId, "u1", "l1", BillType.INCOME, 50.0, new Date(), "待删");
        billDao.insertBill(bill);

        // 2. 删除
        billDao.deleteBill(billId);

        // 3. 验证查不到
        Bill result = billDao.getBillById(billId, "l1");
        assertNull("删除后应查不到该账单", result);
    }

    @Test
    public void testGetBillsByLedgerId() {
        String ledgerA = "ledger_A";
        String ledgerB = "ledger_B";

        // 插入属于 A 的账单
        billDao.insertBill(new Bill(UUID.randomUUID().toString(), "u1", ledgerA, BillType.EXPENSE, 10.0, new Date(), "A1"));

        // 插入属于 B 的账单
        billDao.insertBill(new Bill(UUID.randomUUID().toString(), "u1", ledgerB, BillType.EXPENSE, 20.0, new Date(), "B1"));

        // 查询 A
        List<Bill> listA = billDao.getBillsByLedgerId(ledgerA);

        // 验证
        assertFalse(listA.isEmpty());
        for (Bill b : listA) {
            assertEquals("只应查出ledgerA的账单", ledgerA, b.getLedgerId());
        }
    }
}