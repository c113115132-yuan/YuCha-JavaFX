package tw.yucha;

import java.util.ArrayList;
import java.util.List;

/** 管理一筆訂單。金額一律用整數新臺幣，折扣在整筆加總後才四捨五入。 */
public final class Order {
    private final List<OrderItem> items = new ArrayList<>();
    private boolean member;

    public List<OrderItem> items() { return List.copyOf(items); }
    public boolean isMember() { return member; }
    public void setMember(boolean value) { member = value; }
    public void remove(OrderItem item) { items.remove(item); }
    public void reset() { items.clear(); member = false; }

    // 編輯時先排除原本那列，再找是否能合併。先驗證，失敗時保留原訂單。
    public void save(OrderItem original, OrderItem next) {
        int index = original == null ? -1 : items.indexOf(original);
        if (original != null && index < 0) {
            throw new IllegalArgumentException("找不到此項目，請重新選取。");
        }
        for (int i = 0; i < items.size(); i++) {
            OrderItem existing = items.get(i);
            if (i != index && existing.sameRecipe(next)) {
                OrderItem merged = next.withQuantity(existing.quantity() + next.quantity());
                items.set(i, merged);
                if (index >= 0) items.remove(index);
                return;
            }
        }
        if (index >= 0) items.set(index, next);
        else items.add(next);
    }

    public int cups() {
        int count = 0;
        for (OrderItem item : items) count += item.quantity();
        return count;
    }

    public int subtotal() {
        int sum = 0;
        for (OrderItem item : items) sum += item.amount();
        return sum;
    }

    public int total() {
        int sum = subtotal();
        return member ? (sum * 9 + 5) / 10 : sum;
    }

    public int change(String input) {
        if (items.isEmpty()) throw new IllegalArgumentException("請先加入飲品。");
        String value = input.trim();
        if (value.isEmpty()) throw new IllegalArgumentException("請輸入實收金額。");
        if (!value.matches("[0-9]{1,6}")) {
            throw new IllegalArgumentException("請輸入 1 到 6 位數的整數金額。");
        }
        int change = Integer.parseInt(value) - total();
        if (change < 0) throw new IllegalArgumentException("金額不足，還差 NT$ " + (-change) + "。");
        return change;
    }
}
