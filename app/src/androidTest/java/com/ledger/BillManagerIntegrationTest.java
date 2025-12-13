package com.ledger;

import android.content.Context;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Date;
import java.util.UUID;

import static org.junit.Assert.*;

import com.ledger.db.BillDao;
import com.ledger.model.Bill;
import com.ledger.model.Ledger;
import com.ledger.model.User;
import com.ledger.service.BillManager;
import com.ledger.utils.BillType;

// 🛑 引入你的实体类
// import com.example.yourapp.model.Bill;
// import com.example.yourapp.model.BillType;
// import com.example.yourapp.model.Ledger;
// import com.example.yourapp.model.User;
// import com.example.yourapp.dao.BillDao;
// import com.example.yourapp.manager.BillManager;

@RunWith(AndroidJUnit4.class)
public class BillManagerIntegrationTest {

    private BillDao billDao;
    private BillManager billManager;
    private Context appContext;

    @Before
    public void setUp() {
        appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();

        // 1. 初始化 DAO (连接真实数据库)
        billDao = new BillDao(appContext);

        // 2. 初始化 Manager (管理内存对象)
        billManager = new BillManager(); // 你的 Manager 好像不需要参数

        // 3. 清理测试数据 (可选，防止干扰)
        // appContext.deleteDatabase("你的数据库名.db");
    }

    @Test
    public void testFullAddBillFlow() {
        // === 场景：模拟用户点击“添加账单”按钮后的完整操作 ===

        // 1. 准备数据
        User user = new User("u1", "测试用户", "13800000000","123456"); // 假设User有这个构造
        Ledger ledger = new Ledger("l1", "u1", "我的账本", new Date());

        String billId = UUID.randomUUID().toString();
        Bill bill = new Bill(billId, "u1", "l1", BillType.EXPENSE, 100.0, new Date(), "买菜");

        // 2. 动作 A：持久化到数据库 (模拟 Activity 调用 DAO)
        billDao.insertBill(bill);

        // 3. 动作 B：更新内存视图 (模拟 Activity 调用 Manager)
        billManager.createLedgerBill(user, ledger, bill);

        // === 4. 集成验证 (关键！) ===

        // 验证内存 (Manager 的工作)
        assertEquals("内存账本中应该有1条账单", 1, ledger.getBills().size());
        assertEquals("内存中的金额正确", 100.0, ledger.getBills().get(0).getAmount(), 0.001);

        // 验证硬盘 (Dao 的工作)
        Bill dbBill = billDao.getBillById(billId, "l1");
        assertNotNull("数据库中必须存在该账单", dbBill);

        // 验证一致性 (内存 == 硬盘)
        assertEquals("内存与数据库的金额必须一致",
                ledger.getBills().get(0).getAmount(),
                dbBill.getAmount(),
                0.001);
    }

    @Test
    public void testUpdateFlow() {
        // === 场景：修改账单 ===

        // 1. 准备初始数据
        User user = new User("u1", "name", "13800000000","pwd");
        Ledger ledger = new Ledger("l1", "u1", "book", new Date());
        String billId = UUID.randomUUID().toString();
        Bill oldBill = new Bill(billId, "u1", "l1", BillType.EXPENSE, 50.0, new Date(), "旧");

        // 先加进去
        ledger.addBill(oldBill);
        billDao.insertBill(oldBill);

        // 2. 准备新数据
        Bill newBill = new Bill(billId, "u1", "l1", BillType.EXPENSE, 200.0, new Date(), "新");

        // 3. 执行更新流程
        billDao.updateBill(newBill); // 更新库
        billManager.updateLedgerBill(ledger, billId, newBill); // 更新内存

        // 4. 验证一致性
        Bill dbResult = billDao.getBillById(billId, "l1");
        Bill memResult = ledger.getBills().get(0);

        assertEquals("数据库已更新", 200.0, dbResult.getAmount(), 0.001);
        assertEquals("内存已更新", 200.0, memResult.getAmount(), 0.001);
    }
}