package tw.yucha;

/** 每一種配方都有自己的數量。同品名但客製選項不同，要分開記錄。 */
public record OrderItem(Drink drink, boolean large, String sugar, String ice,
                        String topping, int quantity) {
    public OrderItem {
        if (quantity < 1 || quantity > 99) {
            throw new IllegalArgumentException("每種配方可點 1 到 99 杯。");
        }
    }

    public int unitPrice() {
        return drink.price() + (large ? 10 : 0) + (topping.equals("不加料") ? 0 : 10);
    }

    public int amount() {
        return unitPrice() * quantity;
    }

    public String detail() {
        return (large ? "大杯" : "中杯") + " · " + sugar + " · " + ice
                + (topping.equals("不加料") ? "" : " · " + topping);
    }

    public OrderItem withQuantity(int count) {
        return new OrderItem(drink, large, sugar, ice, topping, count);
    }

    public boolean sameRecipe(OrderItem other) {
        return drink.equals(other.drink) && large == other.large
                && sugar.equals(other.sugar) && ice.equals(other.ice)
                && topping.equals(other.topping);
    }
}
