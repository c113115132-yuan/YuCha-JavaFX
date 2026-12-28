package tw.yucha;

import java.util.List;
import java.util.Objects;

/** 不需要另裝測試套件。測試失敗時會指出哪一個案例的結果不同。 */
public final class OrderChecks {
    private static int passed;

    private static void expect(String test, Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(test + "，預期 " + expected + "，實際 " + actual);
        }
        passed++;
    }

    private static void rejects(String test, Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException ex) {
            if (ex.getMessage().isBlank()) throw new AssertionError(test + " 缺少錯誤提示");
            passed++;
            return;
        }
        throw new AssertionError(test + " 應拒絕這筆操作");
    }

    public static void main(String[] args) {
        Order order = new Order();
        expect("空單", 0, order.total());
        rejects("空單結帳", () -> order.change("0"));
        OrderItem latte = new OrderItem(Drink.MENU[4], true, "半糖", "去冰", "茶凍", 2);
        OrderItem peach = new OrderItem(Drink.MENU[1], false, "無糖", "微冰", "不加料", 1);
        expect("加大加料", 95, latte.unitPrice());
        expect("兩杯", 190, latte.amount());
        expect("原價", 55, peach.unitPrice());
        order.save(null, latte);
        order.save(null, peach);
        expect("總杯數", 3, order.cups());
        expect("三杯小計", 245, order.subtotal());
        order.setMember(true);
        expect("半元進位", 221, order.total());
        expect("找零", 279, order.change("500"));
        expect("剛好", 0, order.change(" 221 "));
        expect("六位數", 999778, order.change("999999"));
        for (String bad : List.of("", "  ", "abc", "10.5", "-5", "1000000", "220", "0")) {
            rejects("無效付款 [" + bad + "]", () -> order.change(bad));
        }
        expect("錯誤仍保留訂單", List.of(latte, peach), order.items());
        order.setMember(false);
        expect("取消優惠", 245, order.total());
        order.remove(peach);
        expect("移除單列", 190, order.total());
        order.save(null, latte.withQuantity(1));
        expect("同配方合併", List.of(latte.withQuantity(3)), order.items());
        OrderItem less = new OrderItem(Drink.MENU[4], true, "微糖", "去冰", "茶凍", 1);
        order.save(null, less);
        expect("甜度不同分列", 2, order.items().size());
        order.save(less, latte.withQuantity(1));
        expect("編輯後合併", List.of(latte.withQuantity(4)), order.items());
        rejects("找不到舊項目", () -> order.save(less, latte));
        order.save(order.items().get(0), latte.withQuantity(99));
        order.save(null, less);
        List<OrderItem> original = order.items();
        rejects("新增合併超量", () -> order.save(null, latte));
        rejects("編輯合併超量", () -> order.save(less, latte));
        expect("超量前後資料相同", original, order.items());
        rejects("零杯", () -> latte.withQuantity(0));
        rejects("一百杯", () -> latte.withQuantity(100));
        order.setMember(true);
        order.reset();
        expect("清空數量", 0, order.cups());
        expect("清空優惠", false, order.isMember());
        expect("菜單款數", 6, Drink.MENU.length);
        for (int i = 0; i < Drink.MENU.length; i++) expect("圖片編號", i, Drink.MENU[i].picture());
        System.out.println("PASS " + passed);
    }
}
