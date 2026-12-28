package tw.yucha;

/** 一杯飲品的固定資料。picture 是商品圖集的格子編號。 */
public record Drink(int picture, String name, String category, int price) {
    public static final Drink[] MENU = {
        new Drink(0, "桂花烏龍",     "原葉茶", 40),
        new Drink(1, "白桃青茶",     "果茶",   55),
        new Drink(2, "黑糖珍珠鮮奶", "鮮奶系", 70),
        new Drink(3, "焙茶鮮奶",     "鮮奶系", 65),
        new Drink(4, "抹茶歐蕾",     "鮮奶系", 75),
        new Drink(5, "香橙百香果茶", "果茶",   60)
    };
}
